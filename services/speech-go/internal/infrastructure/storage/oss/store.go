// Package oss persists immutable medical pronunciation audio in Alibaba Cloud OSS.
//
// @author Sherwin Zeng <zengxiangruiit@gmail.com>
package oss

import (
	"bytes"
	"context"
	"errors"
	"fmt"
	"strconv"
	"strings"

	aliyunoss "github.com/aliyun/alibabacloud-oss-go-sdk-v2/oss"
	"github.com/aliyun/alibabacloud-oss-go-sdk-v2/oss/credentials"
	"github.com/sherwinzeng/mementomed/services/speech-go/internal/domain/speech"
)

const (
	metadataContentHash       = "content-hash"
	metadataAudioSHA256       = "audio-sha256"
	metadataDurationMillis    = "duration-ms"
	metadataProvider          = "provider"
	metadataModel             = "model"
	metadataVoice             = "voice"
	metadataFormat            = "format"
	metadataSampleRate        = "sample-rate"
	metadataProviderRequestID = "provider-request-id"
	metadataTaskID            = "task-id"
)

// Options identifies one Alibaba Cloud OSS bucket and its deployment credentials.
type Options struct {
	Region          string
	Endpoint        string
	Bucket          string
	AccessKeyID     string
	AccessKeySecret string
	SecurityToken   string
	MaxConnections  int
}

// Store implements immutable HeadObject-before-PutObject asset storage.
type Store struct {
	client *aliyunoss.Client
	bucket string
}

// NewStore creates an OSS SDK V2 client with CRC64 upload verification enabled by default.
func NewStore(options Options) (*Store, error) {
	if strings.TrimSpace(options.Region) == "" || strings.TrimSpace(options.Bucket) == "" ||
		strings.TrimSpace(options.AccessKeyID) == "" || strings.TrimSpace(options.AccessKeySecret) == "" {
		return nil, errors.New("OSS region, bucket, access key ID, and access key secret must not be blank")
	}
	credentialProvider := credentials.NewStaticCredentialsProvider(options.AccessKeyID, options.AccessKeySecret)
	if options.SecurityToken != "" {
		credentialProvider = credentials.NewStaticCredentialsProvider(options.AccessKeyID, options.AccessKeySecret, options.SecurityToken)
	}
	configuration := aliyunoss.LoadDefaultConfig().
		WithRegion(options.Region).
		WithCredentialsProvider(credentialProvider)
	if options.Endpoint != "" {
		configuration.WithEndpoint(options.Endpoint)
	}
	if options.MaxConnections > 0 {
		configuration.MaxConnections = pointer(options.MaxConnections)
	}
	return &Store{client: aliyunoss.NewClient(configuration), bucket: options.Bucket}, nil
}

// Head reads durable identity metadata without downloading audio content.
func (store *Store) Head(ctx context.Context, task speech.GenerationTask) (speech.AssetMetadata, bool, error) {
	result, err := store.client.HeadObject(ctx, &aliyunoss.HeadObjectRequest{Bucket: pointer(store.bucket), Key: pointer(task.ObjectKey)})
	if err != nil {
		if isNotFound(err) {
			return speech.AssetMetadata{}, false, nil
		}
		return speech.AssetMetadata{}, false, classifyOSSError("OSS_HEAD_FAILED", "cannot inspect medical pronunciation object", err)
	}
	asset, err := metadataFromHead(task.ObjectKey, result)
	if err != nil {
		return speech.AssetMetadata{}, false, speech.NewFailure("OSS_METADATA_INVALID", err.Error(), false, err)
	}
	return asset, true, nil
}

// PutIfAbsent atomically prevents a racing worker from overwriting an immutable object.
func (store *Store) PutIfAbsent(
	ctx context.Context,
	task speech.GenerationTask,
	audio speech.Audio,
	checksum string,
) (speech.AssetMetadata, bool, error) {
	contentLength := int64(len(audio.Content))
	result, err := store.client.PutObject(ctx, &aliyunoss.PutObjectRequest{
		Bucket:          pointer(store.bucket),
		Key:             pointer(task.ObjectKey),
		Body:            bytes.NewReader(audio.Content),
		ContentLength:   pointer(contentLength),
		ContentType:     pointer(contentType(task.Format)),
		CacheControl:    pointer("public, max-age=31536000, immutable"),
		ForbidOverwrite: pointer("true"),
		Metadata: map[string]string{
			metadataContentHash: task.ContentHash, metadataAudioSHA256: checksum,
			metadataDurationMillis: strconv.FormatInt(audio.DurationMillis, 10),
			metadataProvider:       task.Provider, metadataModel: task.Model, metadataVoice: task.Voice,
			metadataFormat: task.Format, metadataSampleRate: strconv.Itoa(task.SampleRate),
			metadataProviderRequestID: audio.ProviderRequestID, metadataTaskID: task.TaskID,
		},
	})
	if err != nil {
		if isAlreadyExists(err) {
			asset, found, headErr := store.Head(ctx, task)
			if headErr != nil {
				return speech.AssetMetadata{}, false, headErr
			}
			if !found {
				return speech.AssetMetadata{}, false, speech.NewFailure("OSS_RACE_INCONSISTENT", "OSS reported an existing object that cannot be inspected", true, err)
			}
			return asset, true, nil
		}
		return speech.AssetMetadata{}, false, classifyOSSError("OSS_UPLOAD_FAILED", "cannot upload medical pronunciation object", err)
	}
	return speech.AssetMetadata{
		ObjectKey: task.ObjectKey, ETag: trimETag(value(result.ETag)), Checksum: checksum,
		ContentLength: contentLength, DurationMillis: audio.DurationMillis,
		ProviderRequestID: audio.ProviderRequestID, ContentHash: task.ContentHash,
		Provider: task.Provider, Model: task.Model, Voice: task.Voice,
		Format: task.Format, SampleRate: task.SampleRate,
	}, false, nil
}

func metadataFromHead(objectKey string, result *aliyunoss.HeadObjectResult) (speech.AssetMetadata, error) {
	duration, err := strconv.ParseInt(metadataValue(result.Metadata, metadataDurationMillis), 10, 64)
	if err != nil {
		return speech.AssetMetadata{}, fmt.Errorf("parse duration metadata: %w", err)
	}
	sampleRate, err := strconv.Atoi(metadataValue(result.Metadata, metadataSampleRate))
	if err != nil {
		return speech.AssetMetadata{}, fmt.Errorf("parse sample rate metadata: %w", err)
	}
	return speech.AssetMetadata{
		ObjectKey: objectKey, ETag: trimETag(value(result.ETag)),
		Checksum: metadataValue(result.Metadata, metadataAudioSHA256), ContentLength: result.ContentLength,
		DurationMillis: duration, ProviderRequestID: metadataValue(result.Metadata, metadataProviderRequestID),
		ContentHash: metadataValue(result.Metadata, metadataContentHash), Provider: metadataValue(result.Metadata, metadataProvider),
		Model: metadataValue(result.Metadata, metadataModel), Voice: metadataValue(result.Metadata, metadataVoice),
		Format: metadataValue(result.Metadata, metadataFormat), SampleRate: sampleRate,
	}, nil
}

func metadataValue(metadata map[string]string, name string) string {
	for key, value := range metadata {
		if strings.EqualFold(key, name) {
			return value
		}
	}
	return ""
}

func classifyOSSError(code, message string, err error) error {
	var serviceError *aliyunoss.ServiceError
	retryable := true
	requestID := ""
	if errors.As(err, &serviceError) {
		retryable = serviceError.StatusCode == 408 || serviceError.StatusCode == 429 || serviceError.StatusCode >= 500
		requestID = serviceError.RequestID
	}
	return speech.NewFailure(code, message, retryable, err).WithProviderRequestID(requestID)
}

func isNotFound(err error) bool {
	var serviceError *aliyunoss.ServiceError
	return errors.As(err, &serviceError) && (serviceError.StatusCode == 404 || serviceError.Code == "NoSuchKey")
}

func isAlreadyExists(err error) bool {
	var serviceError *aliyunoss.ServiceError
	return errors.As(err, &serviceError) && (serviceError.StatusCode == 409 || serviceError.Code == "FileAlreadyExists")
}

func contentType(format string) string {
	switch strings.ToLower(format) {
	case "mp3":
		return "audio/mpeg"
	case "wav":
		return "audio/wav"
	case "opus":
		return "audio/ogg"
	default:
		return "application/octet-stream"
	}
}

func trimETag(etag string) string { return strings.Trim(etag, "\"") }
func value(input *string) string {
	if input == nil {
		return ""
	}
	return *input
}
func pointer[T any](input T) *T { return &input }
