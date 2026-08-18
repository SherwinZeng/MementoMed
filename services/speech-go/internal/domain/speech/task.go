// Package speech defines provider-neutral medical pronunciation generation rules.
//
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
package speech

import (
	"crypto/sha256"
	"encoding/hex"
	"errors"
	"fmt"
	"regexp"
	"strconv"
	"strings"
	"unicode/utf8"
)

const contentFieldSeparator = "\u001f"

var (
	codePattern    = regexp.MustCompile(`^[a-zA-Z0-9._-]{1,128}$`)
	releasePattern = regexp.MustCompile(`^[a-zA-Z0-9._-]{1,96}$`)
	sha256Pattern  = regexp.MustCompile(`^[0-9a-f]{64}$`)
)

// GenerationTask is the immutable execution snapshot received from Java Workflow.
type GenerationTask struct {
	TaskID         string
	ReleaseVersion string
	TermID         int64
	SpeechText     string
	Provider       string
	Model          string
	Voice          string
	Format         string
	SampleRate     int
	ContentHash    string
	ObjectKey      string
}

// Validate protects paid synthesis from malformed, stale, or cross-provider commands.
func (task GenerationTask) Validate() error {
	if err := validateText(task.TaskID, "taskId", 64); err != nil {
		return err
	}
	if !releasePattern.MatchString(task.ReleaseVersion) {
		return errors.New("releaseVersion contains unsupported characters")
	}
	if task.TermID <= 0 {
		return errors.New("termId must be positive")
	}
	if err := validateText(task.SpeechText, "speechText", 1024); err != nil {
		return err
	}
	if task.Provider != "aliyun" {
		return errors.New("provider must be aliyun")
	}
	for fieldName, value := range map[string]string{
		"provider": task.Provider,
		"model":    task.Model,
		"voice":    task.Voice,
		"format":   task.Format,
	} {
		if !codePattern.MatchString(value) {
			return fmt.Errorf("%s contains unsupported characters", fieldName)
		}
	}
	if !supportedFormat(task.Format) {
		return errors.New("format must be mp3, wav, pcm, or opus")
	}
	if !supportedSampleRate(task.SampleRate) {
		return errors.New("sampleRate is not supported by CosyVoice")
	}
	if !sha256Pattern.MatchString(task.ContentHash) {
		return errors.New("contentHash must be a lowercase SHA-256 value")
	}
	if expected := task.CalculateContentHash(); task.ContentHash != expected {
		return errors.New("contentHash does not match the immutable synthesis snapshot")
	}
	if expected := task.ExpectedObjectKey(); task.ObjectKey != expected {
		return errors.New("objectKey does not match the deterministic medical speech asset key")
	}
	return nil
}

// CalculateContentHash implements the Java cross-language fingerprint contract exactly.
func (task GenerationTask) CalculateContentHash() string {
	canonical := strings.Join([]string{
		strings.TrimSpace(task.SpeechText),
		task.Provider,
		task.Model,
		task.Voice,
		strings.ToLower(task.Format),
		strconv.Itoa(task.SampleRate),
	}, contentFieldSeparator)
	digest := sha256.Sum256([]byte(canonical))
	return hex.EncodeToString(digest[:])
}

// ExpectedObjectKey returns the immutable OSS key owned by this canonical medical term task.
func (task GenerationTask) ExpectedObjectKey() string {
	return fmt.Sprintf(
		"medical-vocabulary/releases/%s/%s/%s/%s/%d-%s.%s",
		task.ReleaseVersion,
		task.Provider,
		task.Model,
		task.Voice,
		task.TermID,
		task.ContentHash,
		strings.ToLower(task.Format),
	)
}

// Audio is one completed provider synthesis held in bounded memory before OSS persistence.
type Audio struct {
	Content           []byte
	DurationMillis    int64
	ProviderRequestID string
}

// AssetMetadata is the durable identity required to reuse an existing OSS pronunciation asset.
type AssetMetadata struct {
	ObjectKey         string
	ETag              string
	Checksum          string
	ContentLength     int64
	DurationMillis    int64
	ProviderRequestID string
	ContentHash       string
	Provider          string
	Model             string
	Voice             string
	Format            string
	SampleRate        int
}

// ValidateFor rejects an OSS object whose metadata does not match the immutable generation task.
func (asset AssetMetadata) ValidateFor(task GenerationTask) error {
	if asset.ObjectKey != task.ObjectKey ||
		asset.ContentHash != task.ContentHash ||
		asset.Provider != task.Provider ||
		asset.Model != task.Model ||
		asset.Voice != task.Voice ||
		asset.Format != task.Format ||
		asset.SampleRate != task.SampleRate {
		return errors.New("OSS object metadata does not match the immutable generation task")
	}
	if !sha256Pattern.MatchString(asset.Checksum) {
		return errors.New("OSS object checksum metadata is missing or invalid")
	}
	if asset.ContentLength <= 0 || asset.DurationMillis <= 0 {
		return errors.New("OSS object metrics must be positive")
	}
	return nil
}

// GenerationResult is the provider-neutral successful outcome published back to Java Workflow.
type GenerationResult struct {
	Task    GenerationTask
	Asset   AssetMetadata
	Reused  bool
	Attempt int
}

func validateText(value, fieldName string, maximumLength int) error {
	normalized := strings.TrimSpace(value)
	if normalized == "" {
		return fmt.Errorf("%s must not be blank", fieldName)
	}
	if utf8.RuneCountInString(normalized) > maximumLength {
		return fmt.Errorf("%s exceeds maximum length %d", fieldName, maximumLength)
	}
	return nil
}

func supportedFormat(format string) bool {
	switch strings.ToLower(format) {
	case "mp3", "wav", "pcm", "opus":
		return true
	default:
		return false
	}
}

func supportedSampleRate(sampleRate int) bool {
	switch sampleRate {
	case 8000, 16000, 22050, 24000, 44100, 48000:
		return true
	default:
		return false
	}
}
