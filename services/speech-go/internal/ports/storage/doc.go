// Package storage defines the boundary for immutable medical terminology pronunciation assets.
//
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
package storage

import (
	"context"

	"github.com/sherwinzeng/mementomed/services/speech-go/internal/domain/speech"
)

// SpeechAssetStore persists and inspects deterministic medical pronunciation assets.
type SpeechAssetStore interface {
	Head(ctx context.Context, task speech.GenerationTask) (speech.AssetMetadata, bool, error)
	PutIfAbsent(
		ctx context.Context,
		task speech.GenerationTask,
		audio speech.Audio,
		checksum string,
	) (speech.AssetMetadata, bool, error)
}
