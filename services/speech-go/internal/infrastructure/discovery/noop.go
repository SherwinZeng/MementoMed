// Package discovery contains service-discovery adapters shared by speech worker bootstrapping.
//
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
package discovery

import (
	"context"
	"log/slog"

	registryport "github.com/sherwinzeng/mementomed/services/speech-go/internal/ports/registry"
	sharedlog "github.com/sherwinzeng/mementomed/services/speech-go/internal/shared/logging"
)

// NoopRegistry preserves lifecycle behavior when Nacos registration is intentionally disabled.
// It is intended for isolated diagnostics and must not be used for production speech dispatch.
type NoopRegistry struct {
	logger *slog.Logger
}

// NewNoopRegistry creates a registry adapter that records, but does not publish, instance changes.
func NewNoopRegistry(logger *slog.Logger) *NoopRegistry {
	return &NoopRegistry{logger: logger}
}

// Register records that discovery publication was intentionally skipped.
func (registry *NoopRegistry) Register(_ context.Context, instance registryport.ServiceInstance) error {
	registry.logger.Warn(
		sharedlog.Event("nacos_registration_disabled"),
		"serviceName", instance.ServiceName,
		"ip", instance.IP,
		"port", instance.Port,
	)
	return nil
}

// Deregister records that no discovery instance exists to remove.
func (registry *NoopRegistry) Deregister(_ context.Context, instance registryport.ServiceInstance) error {
	registry.logger.Info(
		sharedlog.Event("nacos_deregistration_skipped"),
		"serviceName", instance.ServiceName,
	)
	return nil
}
