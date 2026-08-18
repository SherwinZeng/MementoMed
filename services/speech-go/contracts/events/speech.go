// Package events defines the versioned Java-Go contract for medical pronunciation assets.
//
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
package events

import (
	"crypto/sha256"
	"encoding/hex"
	"encoding/json"
	"errors"
	"fmt"
	"strings"
	"time"

	"github.com/sherwinzeng/mementomed/services/speech-go/internal/domain/speech"
)

const (
	// GenerationRequestedV1 is the Java-to-Go command routing key.
	GenerationRequestedV1 = "education.speech.generation-requested.v1"
	// AssetGeneratedV1 is the Go-to-Java successful result routing key.
	AssetGeneratedV1 = "speech.asset.generated.v1"
	// AssetGenerationFailedV1 is the Go-to-Java terminal failure routing key.
	AssetGenerationFailedV1 = "speech.asset.generation-failed.v1"
	// ContractVersion1 identifies the first immutable speech event schema.
	ContractVersion1 = 1

	speechGenerationAggregate = "SpeechGenerationTask"
)

// Envelope mirrors the shared Java DomainEventEnvelope JSON representation.
type Envelope[T any] struct {
	EventID       string    `json:"eventId"`
	EventType     string    `json:"eventType"`
	EventVersion  int       `json:"eventVersion"`
	AggregateType string    `json:"aggregateType"`
	AggregateID   string    `json:"aggregateId"`
	OccurredAt    time.Time `json:"occurredAt"`
	TraceID       string    `json:"traceId"`
	Payload       T         `json:"payload"`
}

// GenerationRequestedPayload mirrors the immutable Java speech execution snapshot.
type GenerationRequestedPayload struct {
	TaskID         string `json:"taskId"`
	ReleaseVersion string `json:"releaseVersion"`
	TermID         int64  `json:"termId"`
	SpeechText     string `json:"speechText"`
	Provider       string `json:"provider"`
	Model          string `json:"model"`
	Voice          string `json:"voice"`
	Format         string `json:"format"`
	SampleRate     int    `json:"sampleRate"`
	ContentHash    string `json:"contentHash"`
	ObjectKey      string `json:"objectKey"`
}

// AssetGeneratedPayload mirrors the successful Java workflow result contract.
type AssetGeneratedPayload struct {
	TaskID            string `json:"taskId"`
	ReleaseVersion    string `json:"releaseVersion"`
	TermID            int64  `json:"termId"`
	SpeechText        string `json:"speechText"`
	Provider          string `json:"provider"`
	Model             string `json:"model"`
	Voice             string `json:"voice"`
	Format            string `json:"format"`
	SampleRate        int    `json:"sampleRate"`
	ContentHash       string `json:"contentHash"`
	ObjectKey         string `json:"objectKey"`
	ETag              string `json:"etag,omitempty"`
	Checksum          string `json:"checksum"`
	ContentLength     int64  `json:"contentLength"`
	DurationMillis    int64  `json:"durationMs"`
	ProviderRequestID string `json:"providerRequestId,omitempty"`
}

// AssetGenerationFailedPayload mirrors the terminal Java workflow failure contract.
type AssetGenerationFailedPayload struct {
	TaskID            string `json:"taskId"`
	ReleaseVersion    string `json:"releaseVersion"`
	TermID            int64  `json:"termId"`
	ContentHash       string `json:"contentHash"`
	Retryable         bool   `json:"retryable"`
	ErrorCode         string `json:"errorCode"`
	ErrorMessage      string `json:"errorMessage"`
	Attempt           int    `json:"attempt"`
	ProviderRequestID string `json:"providerRequestId,omitempty"`
}

// DecodeGenerationRequested validates the envelope identity before exposing a paid synthesis task.
func DecodeGenerationRequested(body []byte) (Envelope[GenerationRequestedPayload], speech.GenerationTask, error) {
	var envelope Envelope[GenerationRequestedPayload]
	if err := json.Unmarshal(body, &envelope); err != nil {
		return envelope, speech.GenerationTask{}, fmt.Errorf("decode generation request envelope: %w", err)
	}
	if strings.TrimSpace(envelope.EventID) == "" {
		return envelope, speech.GenerationTask{}, errors.New("eventId must not be blank")
	}
	if envelope.EventType != GenerationRequestedV1 || envelope.EventVersion != ContractVersion1 {
		return envelope, speech.GenerationTask{}, errors.New("unsupported speech generation event contract")
	}
	if envelope.AggregateType != speechGenerationAggregate {
		return envelope, speech.GenerationTask{}, errors.New("aggregateType must be SpeechGenerationTask")
	}
	task := envelope.Payload.DomainTask()
	if envelope.AggregateID != task.TaskID {
		return envelope, task, errors.New("aggregateId does not match payload taskId")
	}
	if err := task.Validate(); err != nil {
		return envelope, task, fmt.Errorf("validate generation task: %w", err)
	}
	return envelope, task, nil
}

// DomainTask maps the transport payload into the provider-neutral speech domain.
func (payload GenerationRequestedPayload) DomainTask() speech.GenerationTask {
	return speech.GenerationTask{
		TaskID:         payload.TaskID,
		ReleaseVersion: payload.ReleaseVersion,
		TermID:         payload.TermID,
		SpeechText:     payload.SpeechText,
		Provider:       payload.Provider,
		Model:          payload.Model,
		Voice:          payload.Voice,
		Format:         strings.ToLower(payload.Format),
		SampleRate:     payload.SampleRate,
		ContentHash:    payload.ContentHash,
		ObjectKey:      payload.ObjectKey,
	}
}

// NewAssetGenerated creates a deterministic, replay-safe successful result event.
func NewAssetGenerated(
	request Envelope[GenerationRequestedPayload],
	result speech.GenerationResult,
	now time.Time,
) Envelope[AssetGeneratedPayload] {
	task := result.Task
	return Envelope[AssetGeneratedPayload]{
		EventID:       deterministicEventID(task, AssetGeneratedV1),
		EventType:     AssetGeneratedV1,
		EventVersion:  ContractVersion1,
		AggregateType: speechGenerationAggregate,
		AggregateID:   task.TaskID,
		OccurredAt:    now.UTC(),
		TraceID:       request.TraceID,
		Payload: AssetGeneratedPayload{
			TaskID:            task.TaskID,
			ReleaseVersion:    task.ReleaseVersion,
			TermID:            task.TermID,
			SpeechText:        task.SpeechText,
			Provider:          task.Provider,
			Model:             task.Model,
			Voice:             task.Voice,
			Format:            task.Format,
			SampleRate:        task.SampleRate,
			ContentHash:       task.ContentHash,
			ObjectKey:         result.Asset.ObjectKey,
			ETag:              result.Asset.ETag,
			Checksum:          result.Asset.Checksum,
			ContentLength:     result.Asset.ContentLength,
			DurationMillis:    result.Asset.DurationMillis,
			ProviderRequestID: result.Asset.ProviderRequestID,
		},
	}
}

// NewAssetGenerationFailed creates a deterministic terminal result event for Java Inbox idempotency.
func NewAssetGenerationFailed(
	request Envelope[GenerationRequestedPayload],
	task speech.GenerationTask,
	failure *speech.Failure,
	attempt int,
	now time.Time,
) Envelope[AssetGenerationFailedPayload] {
	return Envelope[AssetGenerationFailedPayload]{
		EventID:       deterministicEventID(task, AssetGenerationFailedV1),
		EventType:     AssetGenerationFailedV1,
		EventVersion:  ContractVersion1,
		AggregateType: speechGenerationAggregate,
		AggregateID:   task.TaskID,
		OccurredAt:    now.UTC(),
		TraceID:       request.TraceID,
		Payload: AssetGenerationFailedPayload{
			TaskID:            task.TaskID,
			ReleaseVersion:    task.ReleaseVersion,
			TermID:            task.TermID,
			ContentHash:       task.ContentHash,
			Retryable:         failure.Retryable,
			ErrorCode:         truncate(failure.Code, 128),
			ErrorMessage:      truncate(failure.Message, 1000),
			Attempt:           attempt,
			ProviderRequestID: truncate(failure.ProviderRequestID, 255),
		},
	}
}

// Marshal serializes an event using the same camel-case JSON fields consumed by Jackson.
func Marshal[T any](envelope Envelope[T]) ([]byte, error) {
	return json.Marshal(envelope)
}

func deterministicEventID(task speech.GenerationTask, eventType string) string {
	digest := sha256.Sum256([]byte(strings.Join(
		[]string{"memento-speech-result", task.TaskID, task.ContentHash, eventType},
		"\u001f",
	)))
	return hex.EncodeToString(digest[:])
}

func truncate(value string, maximumLength int) string {
	runes := []rune(strings.TrimSpace(value))
	if len(runes) <= maximumLength {
		return string(runes)
	}
	return string(runes[:maximumLength])
}
