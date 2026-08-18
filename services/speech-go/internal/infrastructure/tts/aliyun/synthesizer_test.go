package aliyun

import (
	"context"
	"encoding/json"
	"io"
	"log/slog"
	"net"
	"net/http"
	"net/http/httptest"
	"strings"
	"testing"
	"time"

	"github.com/coder/websocket"
	"github.com/sherwinzeng/mementomed/services/speech-go/internal/domain/speech"
)

func TestSynthesizeUsesOfficialStreamingSequenceAndCollectsAudio(t *testing.T) {
	actions := make(chan string, 3)
	listener, err := net.Listen("tcp4", "127.0.0.1:0")
	if err != nil {
		t.Skipf("local WebSocket listener unavailable: %v", err)
	}
	server := httptest.NewUnstartedServer(http.HandlerFunc(func(writer http.ResponseWriter, request *http.Request) {
		if request.Header.Get("Authorization") != "Bearer test-key" {
			t.Errorf("Authorization = %q", request.Header.Get("Authorization"))
		}
		connection, err := websocket.Accept(writer, request, nil)
		if err != nil {
			t.Errorf("Accept() error = %v", err)
			return
		}
		defer connection.CloseNow()
		ctx := request.Context()
		first := readCommand(t, ctx, connection)
		taskID := first["header"].(map[string]any)["task_id"].(string)
		actions <- first["header"].(map[string]any)["action"].(string)
		writeServerEvent(t, ctx, connection, taskID, "task-started", nil)
		second := readCommand(t, ctx, connection)
		third := readCommand(t, ctx, connection)
		actions <- second["header"].(map[string]any)["action"].(string)
		actions <- third["header"].(map[string]any)["action"].(string)
		writeServerEvent(t, ctx, connection, taskID, "result-generated", map[string]any{"output": map[string]any{"words": []any{map[string]any{"end_time": 840}}}})
		if err := connection.Write(ctx, websocket.MessageBinary, []byte("medical-mp3")); err != nil {
			t.Errorf("write binary audio: %v", err)
		}
		writeServerEvent(t, ctx, connection, taskID, "task-finished", nil)
	}))
	server.Listener = listener
	server.Start()
	defer server.Close()

	provider, err := NewSynthesizer(Options{
		Endpoint: "ws" + strings.TrimPrefix(server.URL, "http"), APIKey: "test-key",
		PoolSize: 1, RequestsPerSecond: 100, Burst: 1, TaskTimeout: 3 * time.Second,
		MaximumAudioBytes: 1024, Volume: 50, Rate: 1, Pitch: 1, Language: "en",
	}, slog.New(slog.NewTextHandler(io.Discard, nil)))
	if err != nil {
		t.Fatalf("NewSynthesizer() error = %v", err)
	}
	defer provider.Close(context.Background())

	audio, err := provider.Synthesize(context.Background(), speech.GenerationTask{
		TaskID: "task-1", SpeechText: "myocardial infarction", Model: "cosyvoice-v3-flash",
		Voice: "longyingmu_v3", Format: "mp3", SampleRate: 24000,
	})
	if err != nil {
		t.Fatalf("Synthesize() error = %v", err)
	}
	if string(audio.Content) != "medical-mp3" || audio.DurationMillis != 840 || audio.ProviderRequestID != "provider-request-1" {
		t.Fatalf("audio = %#v", audio)
	}
	want := []string{"run-task", "continue-task", "finish-task"}
	for index, expected := range want {
		if got := <-actions; got != expected {
			t.Fatalf("actions[%d] = %s, want %s", index, got, expected)
		}
	}
}

func TestProviderFailureRetriesRateLimitsButNotInvalidMedicalInput(t *testing.T) {
	rateFailure := speech.ClassifyFailure(providerFailure("Throttling.RateQuota", "rate exceeded", http.StatusTooManyRequests, "request-1"))
	if !rateFailure.Retryable {
		t.Fatal("rate-limit failure must be retryable")
	}
	invalidFailure := speech.ClassifyFailure(providerFailure("InvalidParameter", "invalid voice", 0, "request-2"))
	if invalidFailure.Retryable {
		t.Fatal("invalid provider parameter must not be retryable")
	}
}

func readCommand(t *testing.T, ctx context.Context, connection *websocket.Conn) map[string]any {
	t.Helper()
	_, content, err := connection.Read(ctx)
	if err != nil {
		t.Fatalf("read command: %v", err)
	}
	var command map[string]any
	if err := json.Unmarshal(content, &command); err != nil {
		t.Fatalf("decode command: %v", err)
	}
	return command
}

func writeServerEvent(t *testing.T, ctx context.Context, connection *websocket.Conn, taskID, event string, payload any) {
	t.Helper()
	header := map[string]any{"event": event, "task_id": taskID, "status_code": 200}
	if event == "task-finished" {
		header["attributes"] = map[string]any{"request_uuid": "provider-request-1"}
	}
	content, err := json.Marshal(map[string]any{"header": header, "payload": payload})
	if err != nil {
		t.Fatalf("marshal server event: %v", err)
	}
	if err := connection.Write(ctx, websocket.MessageText, content); err != nil {
		t.Fatalf("write server event: %v", err)
	}
}
