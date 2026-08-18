// Package main is the process entry point for the Memento Med clinical speech asset worker.
//
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
package main

import (
	"context"
	"fmt"
	"log/slog"
	"os"
	"os/signal"
	"syscall"

	"github.com/sherwinzeng/mementomed/services/speech-go/internal/application/generate"
	"github.com/sherwinzeng/mementomed/services/speech-go/internal/application/lifecycle"
	"github.com/sherwinzeng/mementomed/services/speech-go/internal/config"
	"github.com/sherwinzeng/mementomed/services/speech-go/internal/infrastructure/discovery"
	"github.com/sherwinzeng/mementomed/services/speech-go/internal/infrastructure/discovery/nacos"
	"github.com/sherwinzeng/mementomed/services/speech-go/internal/infrastructure/health"
	"github.com/sherwinzeng/mementomed/services/speech-go/internal/infrastructure/messaging/rabbitmq"
	"github.com/sherwinzeng/mementomed/services/speech-go/internal/infrastructure/observability"
	ossadapter "github.com/sherwinzeng/mementomed/services/speech-go/internal/infrastructure/storage/oss"
	aliyuntts "github.com/sherwinzeng/mementomed/services/speech-go/internal/infrastructure/tts/aliyun"
	registryport "github.com/sherwinzeng/mementomed/services/speech-go/internal/ports/registry"
	sharedlog "github.com/sherwinzeng/mementomed/services/speech-go/internal/shared/logging"
)

func main() {
	// Keep process-level error reporting separate from dependency assembly and lifecycle control.
	if err := run(); err != nil {
		slog.New(slog.NewTextHandler(os.Stderr, nil)).Error(
			sharedlog.Event("speech_service_stopped_with_error"),
			"error", err,
		)
		os.Exit(1)
	}
}

// run starts the worker through configuration loading, infrastructure assembly, and lifecycle activation.
func run() error {
	cfg, err := config.Load()
	if err != nil {
		return fmt.Errorf("load service configuration: %w", err)
	}

	logger, err := observability.NewLogger(cfg.Log.Level, cfg.Log.Format)
	if err != nil {
		return fmt.Errorf("configure logger: %w", err)
	}

	serviceRegistry, err := buildRegistry(cfg, logger)
	if err != nil {
		return fmt.Errorf("configure service registry: %w", err)
	}
	workerRuntime, err := buildWorkerRuntime(cfg, logger)
	if err != nil {
		return fmt.Errorf("configure Alibaba Cloud speech worker: %w", err)
	}

	// Register a language-neutral clinical speech capability. Implementation details remain metadata
	// so Java workflow services discover the capability without coupling to the Go runtime.
	instance := registryport.ServiceInstance{
		ServiceName: cfg.Application.Name,
		IP:          cfg.Nacos.RegisterIP,
		Port:        uint64(cfg.HTTP.Port),
		Group:       cfg.Nacos.Group,
		Cluster:     cfg.Nacos.Cluster,
		Metadata: map[string]string{
			"language":                  "go",
			"runtime":                   "go" + config.GoVersion(),
			"service.type":              "speech-worker",
			"health.path":               "/healthz",
			"readiness.path":            "/readyz",
			"preserved.register.source": "NACOS_GO_SDK",
		},
	}
	if err := instance.Validate(); err != nil {
		return fmt.Errorf("validate service instance: %w", err)
	}

	healthServer := health.NewServer(cfg.HTTP.ListenAddress(), cfg.HTTP.ReadHeaderTimeout)
	service := lifecycle.NewService(
		logger,
		serviceRegistry,
		healthServer,
		workerRuntime,
		instance,
		cfg.HTTP.ShutdownTimeout,
		func(registered registryport.ServiceInstance) {
			observability.PrintStartupBanner(os.Stdout, observability.StartupBanner{
				ApplicationName:   cfg.Application.Name,
				Environment:       cfg.Application.Environment,
				Port:              cfg.HTTP.Port,
				RegisterIP:        registered.IP,
				HealthURL:         "http://localhost:" + cfg.HTTP.PortText() + "/healthz",
				ReadinessURL:      "http://localhost:" + cfg.HTTP.PortText() + "/readyz",
				NacosConsoleURL:   cfg.Nacos.ConsoleURL,
				NacosGroup:        registered.Group,
				NacosCluster:      registered.Cluster,
				WorkerEnabled:     cfg.Worker.Enabled,
				WorkerConcurrency: cfg.Worker.Concurrency,
				ProviderQPS:       cfg.CosyVoice.RequestsPerSecond,
				RequestQueue:      cfg.RabbitMQ.RequestQueue,
				OSSBucket:         cfg.OSS.Bucket,
			})
		},
	)

	// Route local interrupts and container termination through the same graceful deregistration path.
	ctx, stop := signal.NotifyContext(context.Background(), syscall.SIGINT, syscall.SIGTERM)
	defer stop()

	return service.Run(ctx)
}

// buildWorkerRuntime assembles the Alibaba-only CosyVoice, OSS, and RabbitMQ adapters.
func buildWorkerRuntime(cfg config.Config, logger *slog.Logger) (lifecycle.Runtime, error) {
	if !cfg.Worker.Enabled {
		logger.Warn(sharedlog.Event("speech_worker_disabled"), "configuration", "SPEECH_WORKER_ENABLED=false")
		return nil, nil
	}
	assetStore, err := ossadapter.NewStore(ossadapter.Options{
		Region: cfg.OSS.Region, Endpoint: cfg.OSS.Endpoint, Bucket: cfg.OSS.Bucket,
		AccessKeyID: cfg.OSS.AccessKeyID, AccessKeySecret: cfg.OSS.AccessKeySecret,
		SecurityToken: cfg.OSS.SecurityToken, MaxConnections: cfg.OSS.MaxConnections,
	})
	if err != nil {
		return nil, err
	}
	synthesizer, err := aliyuntts.NewSynthesizer(aliyuntts.Options{
		Endpoint: cfg.CosyVoice.Endpoint, APIKey: cfg.CosyVoice.APIKey, WorkspaceID: cfg.CosyVoice.WorkspaceID,
		PoolSize: cfg.Worker.Concurrency, RequestsPerSecond: cfg.CosyVoice.RequestsPerSecond,
		Burst: cfg.CosyVoice.Burst, TaskTimeout: cfg.CosyVoice.TaskTimeout,
		MaximumAudioBytes: cfg.CosyVoice.MaximumAudioBytes, Volume: cfg.CosyVoice.Volume,
		Rate: cfg.CosyVoice.Rate, Pitch: cfg.CosyVoice.Pitch, Language: cfg.CosyVoice.Language,
	}, logger)
	if err != nil {
		return nil, err
	}
	generationService := generate.NewService(logger, synthesizer, assetStore)
	return rabbitmq.NewRuntime(rabbitmq.Options{
		URL: cfg.RabbitMQ.URL, DomainExchange: cfg.RabbitMQ.DomainExchange,
		RequestQueue: cfg.RabbitMQ.RequestQueue, RetryExchange: cfg.RabbitMQ.RetryExchange,
		RetryQueue: cfg.RabbitMQ.RetryQueue, DeadExchange: cfg.RabbitMQ.DeadExchange,
		DeadQueue: cfg.RabbitMQ.DeadQueue, RetryDelay: cfg.RabbitMQ.RetryDelay,
		MaxAttempts: cfg.Worker.MaxAttempts, Concurrency: cfg.Worker.Concurrency,
		Prefetch: cfg.Worker.Prefetch, PublishTimeout: cfg.RabbitMQ.PublishTimeout,
	}, generationService, logger)
}

// buildRegistry selects Nacos discovery or a diagnostic no-op registry from validated configuration.
func buildRegistry(cfg config.Config, logger *slog.Logger) (registryport.Registry, error) {
	if !cfg.Nacos.Enabled {
		return discovery.NewNoopRegistry(logger), nil
	}

	servers := make([]nacos.ServerAddress, 0, len(cfg.Nacos.Servers))
	for _, server := range cfg.Nacos.Servers {
		servers = append(servers, nacos.ServerAddress{Host: server.Host, Port: server.Port})
	}

	return nacos.NewRegistry(nacos.Options{
		Servers:     servers,
		Namespace:   cfg.Nacos.Namespace,
		Username:    cfg.Nacos.Username,
		Password:    cfg.Nacos.Password,
		Timeout:     cfg.Nacos.Timeout,
		LogDir:      cfg.Nacos.LogDir,
		CacheDir:    cfg.Nacos.CacheDir,
		SDKLogLevel: cfg.Nacos.SDKLogLevel,
	}, logger)
}
