// Package rabbitmq implements reliable medical speech command consumption and result publication.
//
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
package rabbitmq

import (
	"context"
	"errors"
	"fmt"
	"log/slog"
	"strconv"
	"strings"
	"sync"
	"time"

	amqp "github.com/rabbitmq/amqp091-go"
	"github.com/sherwinzeng/mementomed/services/speech-go/contracts/events"
	"github.com/sherwinzeng/mementomed/services/speech-go/internal/domain/speech"
	sharedlog "github.com/sherwinzeng/mementomed/services/speech-go/internal/shared/logging"
)

const (
	defaultDomainExchange = "memento.domain.events"
	requestRoute          = events.GenerationRequestedV1
	retryRoute            = "speech-generation-retry"
	deadRoute             = "speech-generation-dead"
	attemptHeader         = "memento-worker-attempt"
)

// Generator is the application capability executed by each bounded RabbitMQ worker.
type Generator interface {
	Generate(ctx context.Context, task speech.GenerationTask, attempt int) (speech.GenerationResult, error)
	Close(ctx context.Context) error
}

// Options configures reliable RabbitMQ topology and bounded consumer concurrency.
type Options struct {
	URL            string
	DomainExchange string
	RequestQueue   string
	RetryExchange  string
	RetryQueue     string
	DeadExchange   string
	DeadQueue      string
	RetryDelay     time.Duration
	MaxAttempts    int
	Concurrency    int
	Prefetch       int
	PublishTimeout time.Duration
	ConsumerTag    string
}

// Runtime owns the RabbitMQ connection, worker pool, and graceful drain sequence.
type Runtime struct {
	logger    *slog.Logger
	options   Options
	generator Generator

	connection *amqp.Connection
	consumer   *amqp.Channel
	publisher  *confirmedPublisher
	deliveries <-chan amqp.Delivery
	errors     chan error
	done       chan struct{}
	waitGroup  sync.WaitGroup
	mutex      sync.Mutex
}

// NewRuntime applies stable topology defaults without opening a network connection.
func NewRuntime(options Options, generator Generator, logger *slog.Logger) (*Runtime, error) {
	if strings.TrimSpace(options.URL) == "" || generator == nil {
		return nil, errors.New("RabbitMQ URL and generator must be configured")
	}
	if options.DomainExchange == "" {
		options.DomainExchange = defaultDomainExchange
	}
	if options.RequestQueue == "" {
		options.RequestQueue = "memento.speech.generation-request"
	}
	if options.RetryExchange == "" {
		options.RetryExchange = "memento.speech.retry"
	}
	if options.RetryQueue == "" {
		options.RetryQueue = options.RequestQueue + ".retry"
	}
	if options.DeadExchange == "" {
		options.DeadExchange = "memento.speech.dead-letter"
	}
	if options.DeadQueue == "" {
		options.DeadQueue = options.RequestQueue + ".dead"
	}
	if options.ConsumerTag == "" {
		options.ConsumerTag = "memento-speech-go"
	}
	if options.Concurrency <= 0 || options.Prefetch < options.Concurrency || options.MaxAttempts <= 0 || options.RetryDelay <= 0 || options.PublishTimeout <= 0 {
		return nil, errors.New("RabbitMQ concurrency, prefetch, attempts, retry delay, and publish timeout are invalid")
	}
	return &Runtime{logger: logger, options: options, generator: generator, errors: make(chan error, 1), done: make(chan struct{})}, nil
}

// Start declares quorum queues, enables publisher confirms, and starts the worker pool.
func (runtime *Runtime) Start(ctx context.Context) (<-chan error, error) {
	runtime.mutex.Lock()
	defer runtime.mutex.Unlock()
	if runtime.connection != nil {
		return nil, errors.New("RabbitMQ runtime is already started")
	}
	connection, err := amqp.DialConfig(runtime.options.URL, amqp.Config{Properties: amqp.Table{"connection_name": "memento-speech-go"}})
	if err != nil {
		return nil, fmt.Errorf("connect RabbitMQ: %w", err)
	}
	consumer, err := connection.Channel()
	if err != nil {
		_ = connection.Close()
		return nil, fmt.Errorf("open RabbitMQ consumer channel: %w", err)
	}
	publisher, err := newConfirmedPublisher(connection, runtime.options.PublishTimeout)
	if err != nil {
		_ = consumer.Close()
		_ = connection.Close()
		return nil, err
	}
	if err := runtime.declareTopology(consumer); err != nil {
		_ = publisher.close()
		_ = consumer.Close()
		_ = connection.Close()
		return nil, err
	}
	if err := consumer.Qos(runtime.options.Prefetch, 0, false); err != nil {
		_ = publisher.close()
		_ = consumer.Close()
		_ = connection.Close()
		return nil, fmt.Errorf("configure RabbitMQ prefetch: %w", err)
	}
	deliveries, err := consumer.Consume(runtime.options.RequestQueue, runtime.options.ConsumerTag, false, false, false, false, nil)
	if err != nil {
		_ = publisher.close()
		_ = consumer.Close()
		_ = connection.Close()
		return nil, fmt.Errorf("consume speech generation queue: %w", err)
	}
	runtime.connection, runtime.consumer, runtime.publisher, runtime.deliveries = connection, consumer, publisher, deliveries
	for workerID := 1; workerID <= runtime.options.Concurrency; workerID++ {
		runtime.waitGroup.Add(1)
		go runtime.runWorker(ctx, workerID)
	}
	go runtime.monitorConnection(connection)
	runtime.logger.Info(sharedlog.Event("rabbitmq_speech_workers_started"), "queue", runtime.options.RequestQueue, "concurrency", runtime.options.Concurrency, "prefetch", runtime.options.Prefetch)
	return runtime.errors, nil
}

func (runtime *Runtime) declareTopology(channel *amqp.Channel) error {
	for _, declaration := range []struct{ name, kind string }{
		{runtime.options.DomainExchange, "topic"}, {runtime.options.RetryExchange, "direct"}, {runtime.options.DeadExchange, "direct"},
	} {
		if err := channel.ExchangeDeclare(declaration.name, declaration.kind, true, false, false, false, nil); err != nil {
			return fmt.Errorf("declare RabbitMQ exchange %s: %w", declaration.name, err)
		}
	}
	quorum := amqp.Table{"x-queue-type": "quorum"}
	if _, err := channel.QueueDeclare(runtime.options.RequestQueue, true, false, false, false, quorum); err != nil {
		return fmt.Errorf("declare speech request queue: %w", err)
	}
	if err := channel.QueueBind(runtime.options.RequestQueue, requestRoute, runtime.options.DomainExchange, false, nil); err != nil {
		return fmt.Errorf("bind speech request queue: %w", err)
	}
	retryArguments := amqp.Table{
		"x-queue-type": "quorum", "x-message-ttl": runtime.options.RetryDelay.Milliseconds(),
		"x-dead-letter-exchange": runtime.options.DomainExchange, "x-dead-letter-routing-key": requestRoute,
	}
	if _, err := channel.QueueDeclare(runtime.options.RetryQueue, true, false, false, false, retryArguments); err != nil {
		return fmt.Errorf("declare speech retry queue: %w", err)
	}
	if err := channel.QueueBind(runtime.options.RetryQueue, retryRoute, runtime.options.RetryExchange, false, nil); err != nil {
		return fmt.Errorf("bind speech retry queue: %w", err)
	}
	if _, err := channel.QueueDeclare(runtime.options.DeadQueue, true, false, false, false, quorum); err != nil {
		return fmt.Errorf("declare speech dead-letter queue: %w", err)
	}
	if err := channel.QueueBind(runtime.options.DeadQueue, deadRoute, runtime.options.DeadExchange, false, nil); err != nil {
		return fmt.Errorf("bind speech dead-letter queue: %w", err)
	}
	return nil
}

func (runtime *Runtime) runWorker(ctx context.Context, workerID int) {
	defer runtime.waitGroup.Done()
	for delivery := range runtime.deliveries {
		if ctx.Err() != nil {
			return
		}
		runtime.process(ctx, workerID, delivery)
	}
}

func (runtime *Runtime) process(ctx context.Context, workerID int, delivery amqp.Delivery) {
	attempt := deliveryAttempt(delivery.Headers)
	request, task, err := events.DecodeGenerationRequested(delivery.Body)
	if err != nil {
		runtime.logger.Error(sharedlog.Event("speech_command_rejected"), "workerId", workerID, "error", err)
		if publishErr := runtime.publisher.publish(ctx, runtime.options.DeadExchange, deadRoute, delivery.Body, copiedHeaders(delivery.Headers)); publishErr == nil {
			_ = delivery.Ack(false)
		}
		return
	}
	runtime.logger.Info(
		sharedlog.Event("speech_generation_started"),
		"workerId", workerID, "taskId", task.TaskID, "releaseVersion", task.ReleaseVersion,
		"termId", task.TermID, "contentHash", task.ContentHash, "provider", task.Provider,
		"model", task.Model, "voice", task.Voice, "attempt", attempt, "routingKey", delivery.RoutingKey,
	)
	result, generationErr := runtime.generator.Generate(ctx, task, attempt)
	if generationErr == nil {
		event := events.NewAssetGenerated(request, result, time.Now())
		body, marshalErr := events.Marshal(event)
		if marshalErr == nil {
			marshalErr = runtime.publisher.publish(ctx, runtime.options.DomainExchange, events.AssetGeneratedV1, body, nil)
		}
		if marshalErr == nil {
			_ = delivery.Ack(false)
			runtime.logger.Info(
				sharedlog.Event("speech_generation_result_published"),
				"taskId", task.TaskID, "releaseVersion", task.ReleaseVersion, "termId", task.TermID,
				"contentHash", task.ContentHash, "attempt", attempt, "routingKey", events.AssetGeneratedV1,
				"durationMs", result.Asset.DurationMillis, "reused", result.Reused,
			)
		} else {
			runtime.logger.Error(sharedlog.Event("speech_success_publication_failed"), "taskId", task.TaskID, "error", marshalErr)
		}
		return
	}
	if errors.Is(generationErr, context.Canceled) || (errors.Is(generationErr, context.DeadlineExceeded) && ctx.Err() != nil) {
		return
	}
	failure := speech.ClassifyFailure(generationErr)
	if failure.Retryable && attempt < runtime.options.MaxAttempts {
		headers := copiedHeaders(delivery.Headers)
		headers[attemptHeader] = int32(attempt + 1)
		if err := runtime.publisher.publish(ctx, runtime.options.RetryExchange, retryRoute, delivery.Body, headers); err == nil {
			_ = delivery.Ack(false)
			runtime.logger.Warn(
				sharedlog.Event("speech_generation_retry_scheduled"),
				"taskId", task.TaskID, "releaseVersion", task.ReleaseVersion, "termId", task.TermID,
				"contentHash", task.ContentHash, "provider", task.Provider, "model", task.Model,
				"voice", task.Voice, "attempt", attempt, "errorCode", failure.Code, "routingKey", retryRoute,
			)
		}
		return
	}
	failureEvent := events.NewAssetGenerationFailed(request, task, failure, attempt, time.Now())
	failureBody, marshalErr := events.Marshal(failureEvent)
	if marshalErr == nil {
		marshalErr = runtime.publisher.publish(ctx, runtime.options.DomainExchange, events.AssetGenerationFailedV1, failureBody, nil)
	}
	if marshalErr == nil {
		headers := copiedHeaders(delivery.Headers)
		headers["memento-failure-code"] = failure.Code
		marshalErr = runtime.publisher.publish(ctx, runtime.options.DeadExchange, deadRoute, delivery.Body, headers)
	}
	if marshalErr == nil {
		_ = delivery.Ack(false)
		runtime.logger.Error(
			sharedlog.Event("speech_generation_terminal_failure"),
			"taskId", task.TaskID, "releaseVersion", task.ReleaseVersion, "termId", task.TermID,
			"contentHash", task.ContentHash, "provider", task.Provider, "model", task.Model,
			"voice", task.Voice, "attempt", attempt, "errorCode", failure.Code,
			"retryable", failure.Retryable, "routingKey", events.AssetGenerationFailedV1,
		)
	} else {
		runtime.logger.Error(sharedlog.Event("speech_failure_publication_failed"), "taskId", task.TaskID, "error", marshalErr)
	}
}

func (runtime *Runtime) monitorConnection(connection *amqp.Connection) {
	err, open := <-connection.NotifyClose(make(chan *amqp.Error, 1))
	if open && err != nil {
		select {
		case runtime.errors <- fmt.Errorf("RabbitMQ connection closed: %w", err):
		default:
		}
	}
	close(runtime.done)
}

// Shutdown stops intake, drains in-flight messages until the deadline, and closes provider sessions.
func (runtime *Runtime) Shutdown(ctx context.Context) error {
	runtime.mutex.Lock()
	consumer, publisher, connection := runtime.consumer, runtime.publisher, runtime.connection
	runtime.mutex.Unlock()
	if consumer == nil {
		return nil
	}
	var shutdownErrors []error
	if err := consumer.Cancel(runtime.options.ConsumerTag, false); err != nil && !errors.Is(err, amqp.ErrClosed) {
		shutdownErrors = append(shutdownErrors, fmt.Errorf("cancel RabbitMQ consumer: %w", err))
	}
	drained := make(chan struct{})
	go func() { runtime.waitGroup.Wait(); close(drained) }()
	select {
	case <-drained:
	case <-ctx.Done():
		shutdownErrors = append(shutdownErrors, ctx.Err())
	}
	if err := runtime.generator.Close(ctx); err != nil {
		shutdownErrors = append(shutdownErrors, err)
	}
	if err := publisher.close(); err != nil && !errors.Is(err, amqp.ErrClosed) {
		shutdownErrors = append(shutdownErrors, err)
	}
	if err := consumer.Close(); err != nil && !errors.Is(err, amqp.ErrClosed) {
		shutdownErrors = append(shutdownErrors, err)
	}
	if err := connection.Close(); err != nil && !errors.Is(err, amqp.ErrClosed) {
		shutdownErrors = append(shutdownErrors, err)
	}
	return errors.Join(shutdownErrors...)
}

type confirmedPublisher struct {
	channel *amqp.Channel
	returns chan amqp.Return
	timeout time.Duration
	mutex   sync.Mutex
}

func newConfirmedPublisher(connection *amqp.Connection, timeout time.Duration) (*confirmedPublisher, error) {
	channel, err := connection.Channel()
	if err != nil {
		return nil, fmt.Errorf("open RabbitMQ publisher channel: %w", err)
	}
	if err := channel.Confirm(false); err != nil {
		_ = channel.Close()
		return nil, fmt.Errorf("enable RabbitMQ publisher confirms: %w", err)
	}
	return &confirmedPublisher{channel: channel, returns: channel.NotifyReturn(make(chan amqp.Return, 1)), timeout: timeout}, nil
}

func (publisher *confirmedPublisher) publish(ctx context.Context, exchange, routingKey string, body []byte, headers amqp.Table) error {
	publisher.mutex.Lock()
	defer publisher.mutex.Unlock()
	publishCtx, cancel := context.WithTimeout(ctx, publisher.timeout)
	defer cancel()
	confirmation, err := publisher.channel.PublishWithDeferredConfirmWithContext(publishCtx, exchange, routingKey, true, false, amqp.Publishing{
		Headers: headers, ContentType: "application/json", DeliveryMode: amqp.Persistent, Timestamp: time.Now().UTC(), Body: body,
	})
	if err != nil {
		return err
	}
	acknowledged, err := confirmation.WaitContext(publishCtx)
	if err != nil {
		return err
	}
	if !acknowledged {
		return errors.New("RabbitMQ broker negatively acknowledged publication")
	}
	select {
	case returned := <-publisher.returns:
		return fmt.Errorf("RabbitMQ returned unroutable message %s: %s", returned.RoutingKey, returned.ReplyText)
	default:
		return nil
	}
}

func (publisher *confirmedPublisher) close() error { return publisher.channel.Close() }

func deliveryAttempt(headers amqp.Table) int {
	value, exists := headers[attemptHeader]
	if !exists {
		return 1
	}
	switch typed := value.(type) {
	case int32:
		return max(1, int(typed))
	case int64:
		return max(1, int(typed))
	case string:
		parsed, _ := strconv.Atoi(typed)
		return max(1, parsed)
	default:
		return 1
	}
}

func copiedHeaders(source amqp.Table) amqp.Table {
	target := amqp.Table{}
	for key, value := range source {
		target[key] = value
	}
	return target
}
