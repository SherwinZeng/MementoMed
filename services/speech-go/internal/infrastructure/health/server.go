// Package health exposes infrastructure-only liveness and readiness probes for the speech worker.
//
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
package health

import (
	"context"
	"errors"
	"io"
	"net"
	"net/http"
	"sync"
	"sync/atomic"
	"time"
)

// Server reports process liveness separately from clinical speech processing readiness.
type Server struct {
	server   *http.Server
	address  string
	ready    atomic.Bool
	startMu  sync.Mutex
	listener net.Listener
}

// NewServer creates a health server without binding its network listener.
func NewServer(address string, readHeaderTimeout time.Duration) *Server {
	server := &Server{address: address}
	mux := http.NewServeMux()
	mux.HandleFunc("/healthz", server.health)
	mux.HandleFunc("/readyz", server.readiness)
	server.server = &http.Server{
		Addr:              address,
		Handler:           mux,
		ReadHeaderTimeout: readHeaderTimeout,
		IdleTimeout:       30 * time.Second,
	}
	return server
}

// Start binds the configured address and returns asynchronous serving failures to the lifecycle layer.
func (server *Server) Start() (<-chan error, error) {
	server.startMu.Lock()
	defer server.startMu.Unlock()
	if server.listener != nil {
		return nil, errors.New("health server has already started")
	}
	listener, err := net.Listen("tcp", server.address)
	if err != nil {
		return nil, err
	}
	server.listener = listener
	errorsChannel := make(chan error, 1)
	go func() {
		err := server.server.Serve(listener)
		if errors.Is(err, http.ErrServerClosed) {
			err = nil
		}
		errorsChannel <- err
		close(errorsChannel)
	}()
	return errorsChannel, nil
}

// Shutdown clears readiness before gracefully closing active health connections.
func (server *Server) Shutdown(ctx context.Context) error {
	server.ready.Store(false)
	return server.server.Shutdown(ctx)
}

// SetReady changes whether this process may receive new speech-generation work.
func (server *Server) SetReady(ready bool) {
	server.ready.Store(ready)
}

// Handler exposes the probe handler for isolated transport testing.
func (server *Server) Handler() http.Handler {
	return server.server.Handler
}

func (server *Server) health(writer http.ResponseWriter, request *http.Request) {
	if request.Method != http.MethodGet {
		writeJSON(writer, http.StatusMethodNotAllowed, `{"status":"METHOD_NOT_ALLOWED"}`)
		return
	}
	writeJSON(writer, http.StatusOK, `{"status":"UP"}`)
}

func (server *Server) readiness(writer http.ResponseWriter, request *http.Request) {
	if request.Method != http.MethodGet {
		writeJSON(writer, http.StatusMethodNotAllowed, `{"status":"METHOD_NOT_ALLOWED"}`)
		return
	}
	if !server.ready.Load() {
		writeJSON(writer, http.StatusServiceUnavailable, `{"status":"OUT_OF_SERVICE"}`)
		return
	}
	writeJSON(writer, http.StatusOK, `{"status":"UP"}`)
}

// writeJSON writes the intentionally minimal probe contract without a general-purpose API framework.
func writeJSON(writer http.ResponseWriter, status int, body string) {
	writer.Header().Set("Content-Type", "application/json; charset=utf-8")
	writer.Header().Set("Cache-Control", "no-store")
	writer.WriteHeader(status)
	_, _ = io.WriteString(writer, body)
}
