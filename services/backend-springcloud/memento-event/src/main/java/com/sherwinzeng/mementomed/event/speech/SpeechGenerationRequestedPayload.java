package com.sherwinzeng.mementomed.event.speech;

/**
 * Immutable execution snapshot sent by Java Workflow to a speech worker.
 *
 * @param taskId stable generation task id
 * @param releaseVersion immutable release version
 * @param termId canonical medical term id
 * @param speechText exact text submitted to the TTS provider
 * @param provider configured TTS provider
 * @param model configured provider model
 * @param voice configured provider voice
 * @param format output audio format
 * @param sampleRate output sample rate
 * @param contentHash deterministic generation content hash
 * @param objectKey deterministic OSS object key
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record SpeechGenerationRequestedPayload(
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
        String objectKey
) {
    public SpeechGenerationRequestedPayload {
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
    }
}
