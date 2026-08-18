// Package aliyun implements streaming CosyVoice synthesis for medical terminology.
//
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
package aliyun

import (
	"bytes"
	"context"
	"crypto/rand"
	"encoding/hex"
	"encoding/json"
	"errors"
	"log/slog"
	"net/http"
	"strings"
	"sync"
	"time"

	"github.com/coder/websocket"
	"github.com/sherwinzeng/mementomed/services/speech-go/internal/domain/speech"
	sharedlog "github.com/sherwinzeng/mementomed/services/speech-go/internal/shared/logging"
	"golang.org/x/time/rate"
)

const defaultMaximumAudioBytes = 16 * 1024 * 1024

// Options configures Alibaba Cloud access and bounded worker resource usage.
type Options struct {
	Endpoint          string
	APIKey            string
	WorkspaceID       string
	PoolSize          int
	RequestsPerSecond float64
	Burst             int
	TaskTimeout       time.Duration
	MaximumAudioBytes int64
	Volume            int
	Rate              float64
	Pitch             float64
	Language          string
}

// Synthesizer owns a bounded pool of reusable sequential CosyVoice WebSocket sessions.
type Synthesizer struct {
	logger   *slog.Logger
	options  Options
	limiter  *rate.Limiter
	pool     chan *session
	closed   chan struct{}
	once     sync.Once
	closeErr error
}

type session struct {
	connection *websocket.Conn
}

type serverEvent struct {
	Header struct {
		Event        string `json:"event"`
		TaskID       string `json:"task_id"`
		StatusCode   int    `json:"status_code"`
		ErrorCode    string `json:"error_code"`
		ErrorMessage string `json:"error_message"`
		Attributes   struct {
			RequestUUID string `json:"request_uuid"`
		} `json:"attributes"`
	} `json:"header"`
	Payload json.RawMessage `json:"payload"`
}

// NewSynthesizer validates Alibaba Cloud configuration without opening paid provider sessions.
func NewSynthesizer(options Options, logger *slog.Logger) (*Synthesizer, error) {
	options.Endpoint = strings.TrimSpace(options.Endpoint)
	options.APIKey = strings.TrimSpace(options.APIKey)
	if options.Endpoint == "" || options.APIKey == "" {
		return nil, errors.New("DashScope endpoint and API key must not be blank")
	}
	if options.PoolSize <= 0 || options.RequestsPerSecond <= 0 || options.Burst <= 0 || options.TaskTimeout <= 0 {
		return nil, errors.New("CosyVoice pool, rate limit, burst, and timeout must be positive")
	}
	if options.MaximumAudioBytes <= 0 {
		options.MaximumAudioBytes = defaultMaximumAudioBytes
	}
	if options.Language == "" {
		options.Language = "en"
	}
	provider := &Synthesizer{
		logger:  logger,
		options: options,
		limiter: rate.NewLimiter(rate.Limit(options.RequestsPerSecond), options.Burst),
		pool:    make(chan *session, options.PoolSize),
		closed:  make(chan struct{}),
	}
	for range options.PoolSize {
		provider.pool <- &session{}
	}
	return provider, nil
}

// Synthesize generates one pronunciation while enforcing provider QPS and bounded concurrency.
func (provider *Synthesizer) Synthesize(ctx context.Context, task speech.GenerationTask) (speech.Audio, error) {
	if err := provider.limiter.Wait(ctx); err != nil {
		return speech.Audio{}, err
	}
	var workerSession *session
	select {
	case <-ctx.Done():
		return speech.Audio{}, ctx.Err()
	case <-provider.closed:
		return speech.Audio{}, errors.New("CosyVoice synthesizer is closed")
	case workerSession = <-provider.pool:
	}
	defer func() {
		select {
		case provider.pool <- workerSession:
		case <-provider.closed:
			closeSession(workerSession)
		}
	}()

	taskCtx, cancel := context.WithTimeout(ctx, provider.options.TaskTimeout)
	defer cancel()
	if workerSession.connection == nil {
		connection, err := provider.dial(taskCtx)
		if err != nil {
			return speech.Audio{}, classifyProviderError("COSYVOICE_CONNECTION_FAILED", "cannot connect to Alibaba Cloud CosyVoice", err)
		}
		workerSession.connection = connection
	}
	audio, err := provider.execute(taskCtx, workerSession.connection, task)
	if err != nil {
		closeSession(workerSession)
		if errors.Is(err, context.Canceled) || errors.Is(err, context.DeadlineExceeded) {
			return speech.Audio{}, err
		}
		return speech.Audio{}, err
	}
	return audio, nil
}

func (provider *Synthesizer) dial(ctx context.Context) (*websocket.Conn, error) {
	headers := http.Header{"Authorization": []string{"Bearer " + provider.options.APIKey}}
	if provider.options.WorkspaceID != "" {
		headers.Set("X-DashScope-WorkSpace", provider.options.WorkspaceID)
	}
	connection, response, err := websocket.Dial(ctx, provider.options.Endpoint, &websocket.DialOptions{HTTPHeader: headers})
	if err != nil {
		if response != nil {
			return nil, providerFailure("COSYVOICE_HANDSHAKE_FAILED", "Alibaba Cloud rejected the CosyVoice WebSocket handshake", response.StatusCode, "")
		}
		return nil, err
	}
	connection.SetReadLimit(provider.options.MaximumAudioBytes + 1024*1024)
	return connection, nil
}

func (provider *Synthesizer) execute(ctx context.Context, connection *websocket.Conn, task speech.GenerationTask) (speech.Audio, error) {
	taskID, err := randomID()
	if err != nil {
		return speech.Audio{}, classifyProviderError("TASK_ID_GENERATION_FAILED", "cannot create a CosyVoice task identifier", err)
	}
	runTask := map[string]any{
		"header": map[string]any{"action": "run-task", "task_id": taskID, "streaming": "duplex"},
		"payload": map[string]any{
			"task_group": "audio", "task": "tts", "function": "SpeechSynthesizer", "model": task.Model,
			"parameters": map[string]any{
				"text_type": "PlainText", "voice": task.Voice, "format": task.Format,
				"sample_rate": task.SampleRate, "volume": provider.options.Volume,
				"rate": provider.options.Rate, "pitch": provider.options.Pitch,
				"enable_ssml": false, "word_timestamp_enabled": true,
				"language_hints": []string{provider.options.Language},
			},
			"input": map[string]any{},
		},
	}
	if err := writeJSON(ctx, connection, runTask); err != nil {
		return speech.Audio{}, classifyProviderError("COSYVOICE_WRITE_FAILED", "cannot start CosyVoice synthesis", err)
	}
	if _, err := waitForEvent(ctx, connection, "task-started"); err != nil {
		return speech.Audio{}, err
	}
	if err := writeJSON(ctx, connection, map[string]any{
		"header":  map[string]any{"action": "continue-task", "task_id": taskID, "streaming": "duplex"},
		"payload": map[string]any{"input": map[string]any{"text": strings.TrimSpace(task.SpeechText)}},
	}); err != nil {
		return speech.Audio{}, classifyProviderError("COSYVOICE_WRITE_FAILED", "cannot submit medical speech text", err)
	}
	if err := writeJSON(ctx, connection, map[string]any{
		"header":  map[string]any{"action": "finish-task", "task_id": taskID, "streaming": "duplex"},
		"payload": map[string]any{"input": map[string]any{}},
	}); err != nil {
		return speech.Audio{}, classifyProviderError("COSYVOICE_WRITE_FAILED", "cannot finish CosyVoice synthesis", err)
	}

	var output bytes.Buffer
	var durationMillis int64
	providerRequestID := taskID
	for {
		messageType, content, readErr := connection.Read(ctx)
		if readErr != nil {
			return speech.Audio{}, classifyProviderError("COSYVOICE_READ_FAILED", "CosyVoice stream ended before task completion", readErr)
		}
		if messageType == websocket.MessageBinary {
			if int64(output.Len()+len(content)) > provider.options.MaximumAudioBytes {
				return speech.Audio{}, speech.NewFailure("COSYVOICE_AUDIO_TOO_LARGE", "CosyVoice audio exceeded the configured memory limit", false, nil).WithProviderRequestID(providerRequestID)
			}
			_, _ = output.Write(content)
			continue
		}
		var event serverEvent
		if err := json.Unmarshal(content, &event); err != nil {
			return speech.Audio{}, classifyProviderError("COSYVOICE_PROTOCOL_ERROR", "CosyVoice returned malformed JSON", err)
		}
		if event.Header.TaskID != "" {
			providerRequestID = event.Header.TaskID
		}
		if event.Header.Attributes.RequestUUID != "" {
			providerRequestID = event.Header.Attributes.RequestUUID
		}
		if event.Header.ErrorCode != "" || event.Header.StatusCode >= 400 || event.Header.Event == "task-failed" {
			message := strings.TrimSpace(event.Header.ErrorMessage)
			if message == "" {
				message = "Alibaba Cloud CosyVoice rejected the synthesis task"
			}
			return speech.Audio{}, providerFailure(event.Header.ErrorCode, message, event.Header.StatusCode, providerRequestID)
		}
		durationMillis = max(durationMillis, maximumEndTime(event.Payload))
		if event.Header.Event == "task-finished" {
			break
		}
	}
	if output.Len() == 0 {
		return speech.Audio{}, speech.NewFailure("COSYVOICE_EMPTY_AUDIO", "CosyVoice completed without audio data", true, nil).WithProviderRequestID(providerRequestID)
	}
	if durationMillis <= 0 {
		return speech.Audio{}, speech.NewFailure("COSYVOICE_MISSING_DURATION", "CosyVoice completed without word timing metadata", true, nil).WithProviderRequestID(providerRequestID)
	}
	provider.logger.Debug(
		sharedlog.Event("cosyvoice_synthesis_completed"),
		"taskId", task.TaskID, "releaseVersion", task.ReleaseVersion, "termId", task.TermID,
		"contentHash", task.ContentHash, "provider", task.Provider, "model", task.Model,
		"voice", task.Voice, "providerRequestId", providerRequestID,
		"bytes", output.Len(), "durationMs", durationMillis,
	)
	return speech.Audio{Content: output.Bytes(), DurationMillis: durationMillis, ProviderRequestID: providerRequestID}, nil
}

func waitForEvent(ctx context.Context, connection *websocket.Conn, expected string) (serverEvent, error) {
	for {
		messageType, content, err := connection.Read(ctx)
		if err != nil {
			return serverEvent{}, classifyProviderError("COSYVOICE_READ_FAILED", "CosyVoice did not acknowledge the task", err)
		}
		if messageType != websocket.MessageText {
			continue
		}
		var event serverEvent
		if err := json.Unmarshal(content, &event); err != nil {
			return event, classifyProviderError("COSYVOICE_PROTOCOL_ERROR", "CosyVoice returned malformed JSON", err)
		}
		if event.Header.ErrorCode != "" || event.Header.StatusCode >= 400 || event.Header.Event == "task-failed" {
			return event, providerFailure(event.Header.ErrorCode, event.Header.ErrorMessage, event.Header.StatusCode, event.Header.TaskID)
		}
		if event.Header.Event == expected {
			return event, nil
		}
	}
}

func writeJSON(ctx context.Context, connection *websocket.Conn, value any) error {
	content, err := json.Marshal(value)
	if err != nil {
		return err
	}
	return connection.Write(ctx, websocket.MessageText, content)
}

func maximumEndTime(payload json.RawMessage) int64 {
	var value any
	if len(payload) == 0 || json.Unmarshal(payload, &value) != nil {
		return 0
	}
	return scanEndTime(value)
}

func scanEndTime(value any) int64 {
	var maximum int64
	switch typed := value.(type) {
	case map[string]any:
		for key, child := range typed {
			if key == "end_time" || key == "endTime" {
				if number, ok := child.(float64); ok {
					maximum = max(maximum, int64(number))
				}
			}
			maximum = max(maximum, scanEndTime(child))
		}
	case []any:
		for _, child := range typed {
			maximum = max(maximum, scanEndTime(child))
		}
	}
	return maximum
}

func providerFailure(code, message string, status int, requestID string) error {
	code = strings.TrimSpace(code)
	if code == "" {
		code = "COSYVOICE_PROVIDER_ERROR"
	}
	normalizedCode := strings.ToLower(code)
	retryable := status == http.StatusRequestTimeout || status == http.StatusTooManyRequests || status >= 500 ||
		strings.Contains(normalizedCode, "rate") || strings.Contains(normalizedCode, "limit") ||
		strings.Contains(normalizedCode, "timeout") || strings.Contains(normalizedCode, "internal") ||
		strings.Contains(normalizedCode, "unavailable")
	return speech.NewFailure(code, strings.TrimSpace(message), retryable, nil).WithProviderRequestID(requestID)
}

func classifyProviderError(code, message string, err error) error {
	var failure *speech.Failure
	if errors.As(err, &failure) {
		return failure
	}
	return speech.NewFailure(code, message, true, err)
}

func randomID() (string, error) {
	content := make([]byte, 16)
	if _, err := rand.Read(content); err != nil {
		return "", err
	}
	content[6] = content[6]&0x0f | 0x40
	content[8] = content[8]&0x3f | 0x80
	encoded := hex.EncodeToString(content)
	return encoded[0:8] + "-" + encoded[8:12] + "-" + encoded[12:16] + "-" + encoded[16:20] + "-" + encoded[20:32], nil
}

func closeSession(workerSession *session) {
	if workerSession.connection != nil {
		workerSession.connection.CloseNow()
		workerSession.connection = nil
	}
}

// Close prevents new synthesis and closes every idle provider session.
func (provider *Synthesizer) Close(ctx context.Context) error {
	provider.once.Do(func() {
		close(provider.closed)
		for range provider.options.PoolSize {
			select {
			case workerSession := <-provider.pool:
				closeSession(workerSession)
			case <-ctx.Done():
				provider.closeErr = ctx.Err()
				return
			}
		}
	})
	return provider.closeErr
}
