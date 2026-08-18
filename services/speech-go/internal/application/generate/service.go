// Package generate coordinates idempotent medical pronunciation asset generation.
//
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
package generate

import (
	"context"
	"crypto/sha256"
	"encoding/hex"
	"fmt"
	"log/slog"

	"github.com/sherwinzeng/mementomed/services/speech-go/internal/domain/speech"
	storageport "github.com/sherwinzeng/mementomed/services/speech-go/internal/ports/storage"
	ttsport "github.com/sherwinzeng/mementomed/services/speech-go/internal/ports/tts"
	sharedlog "github.com/sherwinzeng/mementomed/services/speech-go/internal/shared/logging"
)

// Service applies the OSS-first idempotency rule before any billable synthesis request.
type Service struct {
	logger      *slog.Logger
	synthesizer ttsport.Synthesizer
	assetStore  storageport.SpeechAssetStore
}

// NewService constructs the medical pronunciation generation use case.
func NewService(logger *slog.Logger, synthesizer ttsport.Synthesizer, assetStore storageport.SpeechAssetStore) *Service {
	return &Service{logger: logger, synthesizer: synthesizer, assetStore: assetStore}
}

// Generate returns an existing immutable asset or creates exactly one new OSS object.
func (service *Service) Generate(ctx context.Context, task speech.GenerationTask, attempt int) (speech.GenerationResult, error) {
	if err := task.Validate(); err != nil {
		return speech.GenerationResult{}, speech.NewFailure("INVALID_GENERATION_TASK", err.Error(), false, err)
	}

	asset, found, err := service.assetStore.Head(ctx, task)
	if err != nil {
		return speech.GenerationResult{}, fmt.Errorf("inspect immutable OSS asset: %w", err)
	}
	if found {
		if err := asset.ValidateFor(task); err != nil {
			return speech.GenerationResult{}, speech.NewFailure("OSS_ASSET_CONFLICT", err.Error(), false, err)
		}
		service.logger.Info(
			sharedlog.Event("speech_asset_reused"),
			"taskId", task.TaskID, "releaseVersion", task.ReleaseVersion, "termId", task.TermID,
			"contentHash", task.ContentHash, "provider", task.Provider, "model", task.Model,
			"voice", task.Voice, "objectKey", task.ObjectKey, "durationMs", asset.DurationMillis,
		)
		return speech.GenerationResult{Task: task, Asset: asset, Reused: true, Attempt: attempt}, nil
	}

	audio, err := service.synthesizer.Synthesize(ctx, task)
	if err != nil {
		return speech.GenerationResult{}, fmt.Errorf("synthesize medical pronunciation: %w", err)
	}
	if len(audio.Content) == 0 || audio.DurationMillis <= 0 {
		return speech.GenerationResult{}, speech.NewFailure("INVALID_PROVIDER_AUDIO", "Alibaba Cloud returned empty audio or an invalid duration", true, nil)
	}
	digest := sha256.Sum256(audio.Content)
	checksum := hex.EncodeToString(digest[:])
	asset, reused, err := service.assetStore.PutIfAbsent(ctx, task, audio, checksum)
	if err != nil {
		return speech.GenerationResult{}, fmt.Errorf("persist immutable OSS asset: %w", err)
	}
	if err := asset.ValidateFor(task); err != nil {
		return speech.GenerationResult{}, speech.NewFailure("OSS_ASSET_CONFLICT", err.Error(), false, err)
	}
	service.logger.Info(
		sharedlog.Event("speech_asset_ready"),
		"taskId", task.TaskID,
		"releaseVersion", task.ReleaseVersion,
		"termId", task.TermID,
		"contentHash", task.ContentHash,
		"provider", task.Provider,
		"model", task.Model,
		"voice", task.Voice,
		"objectKey", task.ObjectKey,
		"contentLength", asset.ContentLength,
		"durationMs", asset.DurationMillis,
		"reused", reused,
	)
	return speech.GenerationResult{Task: task, Asset: asset, Reused: reused, Attempt: attempt}, nil
}

// Close releases provider sessions after RabbitMQ has stopped accepting new work.
func (service *Service) Close(ctx context.Context) error {
	return service.synthesizer.Close(ctx)
}
