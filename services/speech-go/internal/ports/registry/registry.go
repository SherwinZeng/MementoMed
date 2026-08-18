// Package registry defines the discovery boundary for the clinical speech capability.
//
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
package registry

import (
	"context"
	"errors"
	"net"
	"strings"
)

// ServiceInstance is the language-neutral clinical speech identity published to service discovery.
type ServiceInstance struct {
	ServiceName string
	IP          string
	Port        uint64
	Group       string
	Cluster     string
	Metadata    map[string]string
}

// Validate rejects incomplete or unreachable identities before they can receive speech-generation work.
func (instance ServiceInstance) Validate() error {
	if strings.TrimSpace(instance.ServiceName) == "" {
		return errors.New("service name must not be blank")
	}
	parsedIP := net.ParseIP(strings.TrimSpace(instance.IP))
	if parsedIP == nil || parsedIP.IsUnspecified() {
		return errors.New("registration IP must be a concrete IP address")
	}
	if instance.Port == 0 || instance.Port > 65535 {
		return errors.New("registration port must be between 1 and 65535")
	}
	if strings.TrimSpace(instance.Group) == "" {
		return errors.New("Nacos group must not be blank")
	}
	if strings.TrimSpace(instance.Cluster) == "" {
		return errors.New("Nacos cluster must not be blank")
	}
	return nil
}

// Registry publishes and removes one ephemeral clinical speech worker instance.
type Registry interface {
	Register(ctx context.Context, instance ServiceInstance) error
	Deregister(ctx context.Context, instance ServiceInstance) error
}
