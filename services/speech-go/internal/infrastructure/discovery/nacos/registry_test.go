package nacos

import (
	"context"
	"io"
	"log/slog"
	"testing"

	"github.com/nacos-group/nacos-sdk-go/v2/vo"
	registryport "github.com/sherwinzeng/mementomed/services/speech-go/internal/ports/registry"
)

func TestRegistryMapsServiceInstanceToNacosParameters(t *testing.T) {
	var registered vo.RegisterInstanceParam
	var deregistered vo.DeregisterInstanceParam
	registry := &Registry{
		register: func(param vo.RegisterInstanceParam) (bool, error) {
			registered = param
			return true, nil
		},
		deregister: func(param vo.DeregisterInstanceParam) (bool, error) {
			deregistered = param
			return true, nil
		},
		logger: slog.New(slog.NewTextHandler(io.Discard, nil)),
	}
	instance := registryport.ServiceInstance{
		ServiceName: "memento-speech",
		IP:          "10.0.0.8",
		Port:        8300,
		Group:       "MEMENTO_MED",
		Cluster:     "DEFAULT",
		Metadata:    map[string]string{"language": "go"},
	}

	if err := registry.Register(context.Background(), instance); err != nil {
		t.Fatalf("Register() error = %v", err)
	}
	if err := registry.Deregister(context.Background(), instance); err != nil {
		t.Fatalf("Deregister() error = %v", err)
	}

	if registered.ServiceName != instance.ServiceName || registered.Ip != instance.IP || registered.Port != instance.Port {
		t.Fatalf("registered params = %#v", registered)
	}
	if !registered.Ephemeral || !registered.Enable || !registered.Healthy {
		t.Fatalf("registration flags = ephemeral:%t enable:%t healthy:%t", registered.Ephemeral, registered.Enable, registered.Healthy)
	}
	if registered.GroupName != instance.Group || registered.ClusterName != instance.Cluster {
		t.Fatalf("registration routing = group:%q cluster:%q", registered.GroupName, registered.ClusterName)
	}
	if deregistered.ServiceName != instance.ServiceName || deregistered.Ip != instance.IP || deregistered.Port != instance.Port {
		t.Fatalf("deregistered params = %#v", deregistered)
	}
	if !deregistered.Ephemeral || deregistered.GroupName != instance.Group || deregistered.Cluster != instance.Cluster {
		t.Fatalf("deregistration flags/routing = %#v", deregistered)
	}
}
