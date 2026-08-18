package com.sherwinzeng.mementomed.event.speech;

/**
 * Successful immutable speech asset result published after OSS upload.
 *
 * @param taskId stable generation task id
 * @param releaseVersion immutable release version
 * @param termId canonical medical term id
 * @param speechText exact synthesized text
 * @param provider actual TTS provider
 * @param model actual provider model
 * @param voice actual provider voice
 * @param format output audio format
 * @param sampleRate output sample rate
 * @param contentHash deterministic generation content hash
 * @param objectKey durable OSS object key
 * @param etag OSS entity tag
 * @param checksum generated audio checksum
 * @param contentLength generated audio byte length
 * @param durationMs generated audio duration in milliseconds
 * @param providerRequestId provider-side request identifier
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record SpeechAssetGeneratedPayload(
        String taskId,
        String releaseVersion,
        long termId,
        String speechText,
        String provider,
        String model,
        String voice,
        String format,
        int sampleRate,
        String contentHash,
        String objectKey,
        String etag,
        String checksum,
        long contentLength,
        long durationMs,
        String providerRequestId
) {
    public SpeechAssetGeneratedPayload {
        taskId = SpeechContractSupport.requireText(taskId, "taskId", 64);
        releaseVersion = SpeechContractSupport.requireText(releaseVersion, "releaseVersion", 128);
        termId = SpeechContractSupport.requirePositive(termId, "termId");
        speechText = SpeechContractSupport.requireText(speechText, "speechText", 1024);
        provider = SpeechContractSupport.requireText(provider, "provider", 128);
        model = SpeechContractSupport.requireText(model, "model", 128);
        voice = SpeechContractSupport.requireText(voice, "voice", 128);
        format = SpeechContractSupport.requireText(format, "format", 32);
        sampleRate = Math.toIntExact(SpeechContractSupport.requirePositive(sampleRate, "sampleRate"));
        contentHash = SpeechContractSupport.requireSha256(contentHash, "contentHash");
        objectKey = SpeechContractSupport.requireText(objectKey, "objectKey", 1024);
        etag = SpeechContractSupport.optionalText(etag, "etag", 255);
        checksum = SpeechContractSupport.requireText(checksum, "checksum", 255);
        contentLength = SpeechContractSupport.requirePositive(contentLength, "contentLength");
        durationMs = SpeechContractSupport.requirePositive(durationMs, "durationMs");
        providerRequestId = SpeechContractSupport.optionalText(providerRequestId, "providerRequestId", 255);
    }
}
