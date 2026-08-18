// Package nacos adapts Nacos naming services to the clinical speech discovery port.
//
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
package nacos

import (
	"context"
	"errors"
	"fmt"
	"log/slog"
	"os"
	"time"

	"github.com/nacos-group/nacos-sdk-go/v2/clients"
	"github.com/nacos-group/nacos-sdk-go/v2/common/constant"
	"github.com/nacos-group/nacos-sdk-go/v2/vo"
	registryport "github.com/sherwinzeng/mementomed/services/speech-go/internal/ports/registry"
	sharedlog "github.com/sherwinzeng/mementomed/services/speech-go/internal/shared/logging"
)

// ServerAddress identifies one Nacos server used by the speech worker.
type ServerAddress struct {
	Host string
	Port uint64
}

// Options contains Nacos client settings without leaking SDK-specific types into configuration code.
type Options struct {
	Servers     []ServerAddress
	Namespace   string
	Username    string
	Password    string
	Timeout     time.Duration
	LogDir      string
	CacheDir    string
	SDKLogLevel string
}

// Registry publishes ephemeral clinical speech worker instances through the official Nacos SDK.
type Registry struct {
	register   func(vo.RegisterInstanceParam) (bool, error)
	deregister func(vo.DeregisterInstanceParam) (bool, error)
	logger     *slog.Logger
}

// NewRegistry creates and authenticates a Nacos naming client for clinical speech discovery.
func NewRegistry(options Options, logger *slog.Logger) (*Registry, error) {
	if len(options.Servers) == 0 {
		return nil, errors.New("at least one Nacos server must be configured")
	}
	if err := os.MkdirAll(options.LogDir, 0o750); err != nil {
		return nil, fmt.Errorf("create Nacos log directory: %w", err)
	}
	if err := os.MkdirAll(options.CacheDir, 0o750); err != nil {
		return nil, fmt.Errorf("create Nacos cache directory: %w", err)
	}

	serverConfigs := make([]constant.ServerConfig, 0, len(options.Servers))
	for _, server := range options.Servers {
		serverConfigs = append(serverConfigs, *constant.NewServerConfig(
			server.Host,
			server.Port,
			constant.WithScheme("http"),
			constant.WithContextPath("/nacos"),
		))
	}
	clientConfig := constant.ClientConfig{
		// An empty namespace identifier is the Nacos public namespace.
		NamespaceId:         options.Namespace,
		TimeoutMs:           uint64(options.Timeout.Milliseconds()),
		NotLoadCacheAtStart: true,
		Username:            options.Username,
		Password:            options.Password,
		LogDir:              options.LogDir,
		CacheDir:            options.CacheDir,
		LogLevel:            options.SDKLogLevel,
	}

	client, err := clients.NewNamingClient(vo.NacosClientParam{
		ClientConfig:  &clientConfig,
		ServerConfigs: serverConfigs,
	})
	if err != nil {
		return nil, fmt.Errorf("create Nacos naming client: %w", err)
	}

	return &Registry{
		register:   client.RegisterInstance,
		deregister: client.DeregisterInstance,
		logger:     logger,
	}, nil
}

// Register publishes one healthy ephemeral worker capable of accepting speech-generation commands.
func (registry *Registry) Register(ctx context.Context, instance registryport.ServiceInstance) error {
	if err := ctx.Err(); err != nil {
		return err
	}
	startedAt := time.Now()
	// Ephemeral registration lets Nacos remove a crashed speech worker without retaining a stale
	// endpoint that Java workflow services could continue selecting.
	success, err := registry.register(vo.RegisterInstanceParam{
		Ip:          instance.IP,
		Port:        instance.Port,
		ServiceName: instance.ServiceName,
		Weight:      1,
		Enable:      true,
		Healthy:     true,
		Ephemeral:   true,
		Metadata:    cloneMetadata(instance.Metadata),
		ClusterName: instance.Cluster,
		GroupName:   instance.Group,
	})
	if err != nil {
		return fmt.Errorf("register Nacos instance: %w", err)
	}
	if !success {
		return errors.New("Nacos rejected service instance registration")
	}
	registry.logger.Info(
		sharedlog.Event("nacos_service_registered"),
		"serviceName", instance.ServiceName,
		"group", instance.Group,
		"cluster", instance.Cluster,
		"ip", instance.IP,
		"port", instance.Port,
		"durationMs", time.Since(startedAt).Milliseconds(),
	)
	return nil
}

// Deregister removes the worker before its health listener and process are terminated.
func (registry *Registry) Deregister(ctx context.Context, instance registryport.ServiceInstance) error {
	if err := ctx.Err(); err != nil {
		return err
	}
	startedAt := time.Now()
	success, err := registry.deregister(vo.DeregisterInstanceParam{
		Ip:          instance.IP,
		Port:        instance.Port,
		ServiceName: instance.ServiceName,
		Ephemeral:   true,
		Cluster:     instance.Cluster,
		GroupName:   instance.Group,
	})
	if err != nil {
		return fmt.Errorf("deregister Nacos instance: %w", err)
	}
	if !success {
		return errors.New("Nacos rejected service instance deregistration")
	}
	registry.logger.Info(
		sharedlog.Event("nacos_service_deregistered"),
		"serviceName", instance.ServiceName,
		"group", instance.Group,
		"cluster", instance.Cluster,
		"ip", instance.IP,
		"port", instance.Port,
		"durationMs", time.Since(startedAt).Milliseconds(),
	)
	return nil
}

// cloneMetadata prevents SDK-side mutation from changing the application service identity.
func cloneMetadata(metadata map[string]string) map[string]string {
	cloned := make(map[string]string, len(metadata))
	for key, value := range metadata {
		cloned[key] = value
	}
	return cloned
}
