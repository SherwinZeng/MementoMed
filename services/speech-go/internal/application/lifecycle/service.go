// Package lifecycle coordinates discovery readiness and graceful shutdown for a clinical speech worker.
//
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
package lifecycle

import (
	"context"
	"errors"
	"fmt"
	"log/slog"
	"time"

	registryport "github.com/sherwinzeng/mementomed/services/speech-go/internal/ports/registry"
	sharedlog "github.com/sherwinzeng/mementomed/services/speech-go/internal/shared/logging"
)

// HealthServer exposes process health independently of future clinical speech business interfaces.
type HealthServer interface {
	Start() (<-chan error, error)
	Shutdown(ctx context.Context) error
	SetReady(ready bool)
}

// Runtime controls RabbitMQ intake and graceful in-flight task drainage.
type Runtime interface {
	Start(ctx context.Context) (<-chan error, error)
	Shutdown(ctx context.Context) error
}

// Service controls the ordered startup and shutdown of one clinical speech worker instance.
type Service struct {
	logger          *slog.Logger
	registry        registryport.Registry
	healthServer    HealthServer
	runtime         Runtime
	instance        registryport.ServiceInstance
	shutdownTimeout time.Duration
	onReady         func(registryport.ServiceInstance)
}

// NewService constructs a lifecycle coordinator from application ports and validated instance identity.
func NewService(
	logger *slog.Logger,
	registry registryport.Registry,
	healthServer HealthServer,
	runtime Runtime,
	instance registryport.ServiceInstance,
	shutdownTimeout time.Duration,
	onReady func(registryport.ServiceInstance),
) *Service {
	return &Service{
		logger:          logger,
		registry:        registry,
		healthServer:    healthServer,
		runtime:         runtime,
		instance:        instance,
		shutdownTimeout: shutdownTimeout,
		onReady:         onReady,
	}
}

// Run starts health reporting, registers the speech capability, and waits for process termination.
//
// Startup order is intentionally strict: bind the health listener, register with Nacos, and then
// report readiness. Shutdown removes readiness first so workflow services cannot dispatch new
// speech-generation tasks to a terminating instance.
func (service *Service) Run(ctx context.Context) error {
	healthErrors, err := service.healthServer.Start()
	if err != nil {
		return fmt.Errorf("start health server: %w", err)
	}
	service.logger.Info(
		sharedlog.Event("health_server_started"),
		"ip", service.instance.IP,
		"port", service.instance.Port,
	)
	var workerErrors <-chan error
	if service.runtime != nil {
		workerErrors, err = service.runtime.Start(ctx)
		if err != nil {
			shutdownErr := service.shutdownHealthServer()
			return errors.Join(fmt.Errorf("start speech worker runtime: %w", err), shutdownErr)
		}
	}

	// Never report readiness when the clinical speech capability is absent from discovery.
	if err := service.registry.Register(ctx, service.instance); err != nil {
		shutdownCtx, cancel := context.WithTimeout(context.Background(), service.shutdownTimeout)
		defer cancel()
		var workerShutdownErr error
		if service.runtime != nil {
			workerShutdownErr = service.runtime.Shutdown(shutdownCtx)
		}
		shutdownErr := service.shutdownHealthServer()
		return errors.Join(fmt.Errorf("register service instance: %w", err), workerShutdownErr, shutdownErr)
	}
	service.healthServer.SetReady(true)
	service.logger.Info(
		sharedlog.Event("speech_service_ready"),
		"serviceName", service.instance.ServiceName,
		"group", service.instance.Group,
		"cluster", service.instance.Cluster,
	)
	if service.onReady != nil {
		service.onReady(service.instance)
	}

	var runtimeErr error
	select {
	case <-ctx.Done():
		service.logger.Info(
			sharedlog.Event("speech_service_shutdown_requested"),
			"reason", ctx.Err(),
		)
	case serverErr := <-healthErrors:
		if serverErr != nil {
			runtimeErr = fmt.Errorf("health server stopped unexpectedly: %w", serverErr)
		}
	case workerErr := <-workerErrors:
		if workerErr != nil {
			runtimeErr = fmt.Errorf("speech worker stopped unexpectedly: %w", workerErr)
		}
	}

	// Remove readiness before deregistration to stop new workflow dispatches during shutdown.
	service.healthServer.SetReady(false)
	shutdownCtx, cancel := context.WithTimeout(context.Background(), service.shutdownTimeout)
	defer cancel()
	deregisterErr := service.registry.Deregister(shutdownCtx, service.instance)
	if deregisterErr != nil {
		service.logger.Error(
			sharedlog.Event("nacos_service_deregistration_failed"),
			"serviceName", service.instance.ServiceName,
			"error", deregisterErr,
		)
	}
	var workerShutdownErr error
	if service.runtime != nil {
		workerShutdownErr = service.runtime.Shutdown(shutdownCtx)
		if workerShutdownErr != nil {
			service.logger.Error(sharedlog.Event("speech_worker_shutdown_failed"), "error", workerShutdownErr)
		}
	}
	healthShutdownErr := service.healthServer.Shutdown(shutdownCtx)
	if healthShutdownErr != nil {
		service.logger.Error(
			sharedlog.Event("health_server_shutdown_failed"),
			"error", healthShutdownErr,
		)
	}
	service.logger.Info(
		sharedlog.Event("speech_service_stopped"),
		"serviceName", service.instance.ServiceName,
	)

	return errors.Join(runtimeErr, deregisterErr, workerShutdownErr, healthShutdownErr)
}

// shutdownHealthServer releases the listener when discovery registration fails during startup.
func (service *Service) shutdownHealthServer() error {
	shutdownCtx, cancel := context.WithTimeout(context.Background(), service.shutdownTimeout)
	defer cancel()
	if err := service.healthServer.Shutdown(shutdownCtx); err != nil {
		return fmt.Errorf("shutdown health server after registration failure: %w", err)
	}
	return nil
}
