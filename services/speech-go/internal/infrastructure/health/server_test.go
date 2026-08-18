package health

import (
	"net/http"
	"net/http/httptest"
	"testing"
	"time"
)

func TestHealthAndReadinessEndpoints(t *testing.T) {
	server := NewServer("127.0.0.1:0", time.Second)

	assertResponse(t, server.Handler(), http.MethodGet, "/healthz", http.StatusOK, `{"status":"UP"}`)
	assertResponse(t, server.Handler(), http.MethodGet, "/readyz", http.StatusServiceUnavailable, `{"status":"OUT_OF_SERVICE"}`)

	server.SetReady(true)
	assertResponse(t, server.Handler(), http.MethodGet, "/readyz", http.StatusOK, `{"status":"UP"}`)
	assertResponse(t, server.Handler(), http.MethodPost, "/healthz", http.StatusMethodNotAllowed, `{"status":"METHOD_NOT_ALLOWED"}`)
}

func assertResponse(t *testing.T, handler http.Handler, method, target string, expectedStatus int, expectedBody string) {
	t.Helper()
	request := httptest.NewRequest(method, target, nil)
	recorder := httptest.NewRecorder()

	handler.ServeHTTP(recorder, request)

	if recorder.Code != expectedStatus {
		t.Fatalf("%s %s status = %d, want %d", method, target, recorder.Code, expectedStatus)
	}
	if recorder.Body.String() != expectedBody {
		t.Fatalf("%s %s body = %q, want %q", method, target, recorder.Body.String(), expectedBody)
	}
	if contentType := recorder.Header().Get("Content-Type"); contentType != "application/json; charset=utf-8" {
		t.Fatalf("Content-Type = %q", contentType)
	}
}
