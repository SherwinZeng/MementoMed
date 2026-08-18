package generate

import (
	"context"
	"io"
	"log/slog"
	"testing"

	"github.com/sherwinzeng/mementomed/services/speech-go/internal/domain/speech"
)

func TestGenerateReusesOSSAssetWithoutCallingPaidTTS(t *testing.T) {
	task := validTask()
	asset := validAsset(task)
	synthesizer := &fakeSynthesizer{}
	store := &fakeStore{headAsset: asset, found: true}
	service := NewService(discardLogger(), synthesizer, store)

	result, err := service.Generate(context.Background(), task, 1)
	if err != nil {
		t.Fatalf("Generate() error = %v", err)
	}
	if !result.Reused || synthesizer.calls != 0 || store.putCalls != 0 {
		t.Fatalf("result.Reused=%t synthCalls=%d putCalls=%d", result.Reused, synthesizer.calls, store.putCalls)
	}
}

func TestGenerateSynthesizesAndUploadsWhenObjectDoesNotExist(t *testing.T) {
	task := validTask()
	synthesizer := &fakeSynthesizer{audio: speech.Audio{Content: []byte("medical-audio"), DurationMillis: 780, ProviderRequestID: "provider-1"}}
	store := &fakeStore{}
	service := NewService(discardLogger(), synthesizer, store)

	result, err := service.Generate(context.Background(), task, 2)
	if err != nil {
		t.Fatalf("Generate() error = %v", err)
	}
	if result.Reused || synthesizer.calls != 1 || store.putCalls != 1 || result.Attempt != 2 {
		t.Fatalf("result=%#v synthCalls=%d putCalls=%d", result, synthesizer.calls, store.putCalls)
	}
	if result.Asset.Checksum != "28fff190c8576256c6489fb5e9b9368bd5967d84fe7689fbc449ac72a3935386" {
		t.Fatalf("Checksum = %s", result.Asset.Checksum)
	}
}

type fakeSynthesizer struct {
	audio speech.Audio
	calls int
}

func (provider *fakeSynthesizer) Synthesize(context.Context, speech.GenerationTask) (speech.Audio, error) {
	provider.calls++
	return provider.audio, nil
}
func (provider *fakeSynthesizer) Close(context.Context) error { return nil }

type fakeStore struct {
	headAsset speech.AssetMetadata
	found     bool
	putCalls  int
}

func (store *fakeStore) Head(context.Context, speech.GenerationTask) (speech.AssetMetadata, bool, error) {
	return store.headAsset, store.found, nil
}
func (store *fakeStore) PutIfAbsent(_ context.Context, task speech.GenerationTask, audio speech.Audio, checksum string) (speech.AssetMetadata, bool, error) {
	store.putCalls++
	asset := validAsset(task)
	asset.Checksum, asset.ContentLength, asset.DurationMillis, asset.ProviderRequestID = checksum, int64(len(audio.Content)), audio.DurationMillis, audio.ProviderRequestID
	return asset, false, nil
}

func validTask() speech.GenerationTask {
	task := speech.GenerationTask{TaskID: "task-1", ReleaseVersion: "release-1", TermID: 12, SpeechText: "myocardial infarction", Provider: "aliyun", Model: "cosyvoice-v3-flash", Voice: "longyingmu_v3", Format: "mp3", SampleRate: 24000}
	task.ContentHash = task.CalculateContentHash()
	task.ObjectKey = task.ExpectedObjectKey()
	return task
}

func validAsset(task speech.GenerationTask) speech.AssetMetadata {
	return speech.AssetMetadata{ObjectKey: task.ObjectKey, ETag: "etag", Checksum: "a694d8c1866117d0067376465b5b9dfcf43d766fc6b133256dc26c729f7067ce", ContentLength: 13, DurationMillis: 780, ProviderRequestID: "provider-1", ContentHash: task.ContentHash, Provider: task.Provider, Model: task.Model, Voice: task.Voice, Format: task.Format, SampleRate: task.SampleRate}
}

func discardLogger() *slog.Logger { return slog.New(slog.NewTextHandler(io.Discard, nil)) }
