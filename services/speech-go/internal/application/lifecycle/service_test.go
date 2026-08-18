package lifecycle

import (
	"context"
	"errors"
	"io"
	"log/slog"
	"testing"
	"time"

	registryport "github.com/sherwinzeng/mementomed/services/speech-go/internal/ports/registry"
)

func TestRunRegistersBeforeReadyAndDeregistersDuringShutdown(t *testing.T) {
	ctx, cancel := context.WithCancel(context.Background())
	registry := &fakeRegistry{}
	health := newFakeHealthServer()
	runtime := newFakeRuntime()
	instance := testInstance()
	service := NewService(
		discardLogger(),
		registry,
		health,
		runtime,
		instance,
		time.Second,
		func(registryport.ServiceInstance) { cancel() },
	)

	if err := service.Run(ctx); err != nil {
		t.Fatalf("Run() error = %v", err)
	}

	if !registry.registered || !registry.deregistered {
		t.Fatalf("registry calls: registered=%t deregistered=%t", registry.registered, registry.deregistered)
	}
	if len(health.readyTransitions) != 2 || !health.readyTransitions[0] || health.readyTransitions[1] {
		t.Fatalf("ready transitions = %#v, want [true false]", health.readyTransitions)
	}
	if !health.shutdown {
		t.Fatal("health server was not shut down")
	}
	if !runtime.started || !runtime.shutdown {
		t.Fatalf("runtime calls: started=%t shutdown=%t", runtime.started, runtime.shutdown)
	}
}

func TestRunShutsHealthServerDownWhenRegistrationFails(t *testing.T) {
	registrationErr := errors.New("Nacos unavailable")
	registry := &fakeRegistry{registerErr: registrationErr}
	health := newFakeHealthServer()
	runtime := newFakeRuntime()
	service := NewService(discardLogger(), registry, health, runtime, testInstance(), time.Second, nil)

	err := service.Run(context.Background())
	if !errors.Is(err, registrationErr) {
		t.Fatalf("Run() error = %v, want registration error", err)
	}
	if registry.deregistered {
		t.Fatal("Deregister() called after failed registration")
	}
	if !health.shutdown {
		t.Fatal("health server was not shut down after failed registration")
	}
	if !runtime.shutdown {
		t.Fatal("worker runtime was not shut down after failed registration")
	}
}

type fakeRegistry struct {
	registered   bool
	deregistered bool
	registerErr  error
}

func (registry *fakeRegistry) Register(context.Context, registryport.ServiceInstance) error {
	registry.registered = true
	return registry.registerErr
}

func (registry *fakeRegistry) Deregister(context.Context, registryport.ServiceInstance) error {
	registry.deregistered = true
	return nil
}

type fakeHealthServer struct {
	errors           chan error
	readyTransitions []bool
	shutdown         bool
}

type fakeRuntime struct {
	errors   chan error
	started  bool
	shutdown bool
}

func newFakeRuntime() *fakeRuntime { return &fakeRuntime{errors: make(chan error)} }
func (runtime *fakeRuntime) Start(context.Context) (<-chan error, error) {
	runtime.started = true
	return runtime.errors, nil
}
func (runtime *fakeRuntime) Shutdown(context.Context) error {
	runtime.shutdown = true
	return nil
}

func newFakeHealthServer() *fakeHealthServer {
	return &fakeHealthServer{errors: make(chan error)}
}

func (server *fakeHealthServer) Start() (<-chan error, error) {
	return server.errors, nil
}

func (server *fakeHealthServer) Shutdown(context.Context) error {
	server.shutdown = true
	return nil
}

func (server *fakeHealthServer) SetReady(ready bool) {
	server.readyTransitions = append(server.readyTransitions, ready)
}

func testInstance() registryport.ServiceInstance {
	return registryport.ServiceInstance{
		ServiceName: "memento-speech",
		IP:          "127.0.0.1",
		Port:        8300,
		Group:       "DEFAULT_GROUP",
		Cluster:     "DEFAULT",
	}
}

func discardLogger() *slog.Logger {
	return slog.New(slog.NewTextHandler(io.Discard, nil))
}
