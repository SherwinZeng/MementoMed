// Package tts defines the provider-neutral boundary for medical terminology speech synthesis.
//
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
package tts

import (
	"context"

	"github.com/sherwinzeng/mementomed/services/speech-go/internal/domain/speech"
)

// Synthesizer converts corrected medical speech text into one complete audio asset.
type Synthesizer interface {
	Synthesize(ctx context.Context, task speech.GenerationTask) (speech.Audio, error)
	Close(ctx context.Context) error
}
