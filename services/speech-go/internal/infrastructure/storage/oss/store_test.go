package oss

import (
	"testing"

	aliyunoss "github.com/aliyun/alibabacloud-oss-go-sdk-v2/oss"
)

func TestMetadataFromHeadRestoresImmutableSpeechIdentity(t *testing.T) {
	etag := "\"etag-value\""
	result := &aliyunoss.HeadObjectResult{
		ContentLength: 2048,
		ETag:          &etag,
		Metadata: map[string]string{
			metadataContentHash:    "50b7d5dce3fc052176f40538f028b3292a6ba3bb17d8d6255bd42352b26930dc",
			metadataAudioSHA256:    "28fff190c8576256c6489fb5e9b9368bd5967d84fe7689fbc449ac72a3935386",
			metadataDurationMillis: "840", metadataProvider: "aliyun", metadataModel: "cosyvoice-v3-flash",
			metadataVoice: "longxiaochun_v3", metadataFormat: "mp3", metadataSampleRate: "24000",
			metadataProviderRequestID: "request-1",
		},
	}

	asset, err := metadataFromHead("medical-vocabulary/object.mp3", result)
	if err != nil {
		t.Fatalf("metadataFromHead() error = %v", err)
	}
	if asset.ETag != "etag-value" || asset.DurationMillis != 840 || asset.SampleRate != 24000 || asset.ProviderRequestID != "request-1" {
		t.Fatalf("asset = %#v", asset)
	}
}
