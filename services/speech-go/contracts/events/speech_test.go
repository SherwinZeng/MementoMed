package events

import (
	"fmt"
	"testing"
	"time"

	"github.com/sherwinzeng/mementomed/services/speech-go/internal/domain/speech"
)

func TestDecodeGenerationRequestedMatchesJavaEnvelope(t *testing.T) {
	payload := GenerationRequestedPayload{TaskID: "task-1", ReleaseVersion: "2026.08.18", TermID: 6088, SpeechText: "myocardial infarction", Provider: "aliyun", Model: "cosyvoice-v3-flash", Voice: "longyingmu_v3", Format: "mp3", SampleRate: 24000}
	task := payload.DomainTask()
	task.ContentHash = task.CalculateContentHash()
	task.ObjectKey = task.ExpectedObjectKey()
	payload.ContentHash, payload.ObjectKey = task.ContentHash, task.ObjectKey
	body := []byte(fmt.Sprintf(`{"eventId":"event-1","eventType":"%s","eventVersion":1,"aggregateType":"SpeechGenerationTask","aggregateId":"task-1","occurredAt":"2026-08-18T01:02:03Z","traceId":"trace-1","payload":{"taskId":"task-1","releaseVersion":"2026.08.18","termId":6088,"speechText":"myocardial infarction","provider":"aliyun","model":"cosyvoice-v3-flash","voice":"longyingmu_v3","format":"mp3","sampleRate":24000,"contentHash":"%s","objectKey":"%s"}}`, GenerationRequestedV1, payload.ContentHash, payload.ObjectKey))

	envelope, decoded, err := DecodeGenerationRequested(body)
	if err != nil {
		t.Fatalf("DecodeGenerationRequested() error = %v", err)
	}
	if envelope.TraceID != "trace-1" || decoded != task {
		t.Fatalf("envelope=%#v task=%#v", envelope, decoded)
	}
}

func TestResultEventIDIsDeterministicAcrossRedelivery(t *testing.T) {
	payload := GenerationRequestedPayload{TaskID: "task-1", ReleaseVersion: "release-1", TermID: 1, SpeechText: "warfarin", Provider: "aliyun", Model: "cosyvoice-v3-flash", Voice: "longyingmu_v3", Format: "mp3", SampleRate: 24000}
	task := payload.DomainTask()
	task.ContentHash = task.CalculateContentHash()
	first := NewAssetGenerationFailed(Envelope[GenerationRequestedPayload]{TraceID: "trace", Payload: payload}, task, nilFailure(), 5, time.Now())
	second := NewAssetGenerationFailed(Envelope[GenerationRequestedPayload]{TraceID: "trace", Payload: payload}, task, nilFailure(), 5, time.Now().Add(time.Hour))
	if first.EventID != second.EventID {
		t.Fatalf("event IDs differ: %s != %s", first.EventID, second.EventID)
	}
}

func nilFailure() *speech.Failure {
	return speech.NewFailure("TEST", "test", false, nil)
}
