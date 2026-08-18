package com.sherwinzeng.mementomed.event.speech;

/**
 * Terminal speech generation failure published after the worker exhausts safe retries.
 *
 * @param taskId stable generation task id
 * @param releaseVersion immutable release version
 * @param termId canonical medical term id
 * @param contentHash deterministic generation content hash
 * @param retryable whether the reported provider failure was classified as transient
 * @param errorCode stable bounded failure code
 * @param errorMessage bounded diagnostic message
 * @param attempt final worker attempt count
 * @param providerRequestId provider-side request identifier when available
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record SpeechAssetGenerationFailedPayload(
        String taskId,
        String releaseVersion,
        long termId,
        String contentHash,
        boolean retryable,
        String errorCode,
        String errorMessage,
        int attempt,
        String providerRequestId
) {
    public SpeechAssetGenerationFailedPayload {
        taskId = SpeechContractSupport.requireText(taskId, "taskId", 64);
        releaseVersion = SpeechContractSupport.requireText(releaseVersion, "releaseVersion", 128);
        termId = SpeechContractSupport.requirePositive(termId, "termId");
        contentHash = SpeechContractSupport.requireSha256(contentHash, "contentHash");
        errorCode = SpeechContractSupport.requireText(errorCode, "errorCode", 128);
        errorMessage = SpeechContractSupport.requireText(errorMessage, "errorMessage", 1000);
        attempt = Math.toIntExact(SpeechContractSupport.requirePositive(attempt, "attempt"));
        providerRequestId = SpeechContractSupport.optionalText(providerRequestId, "providerRequestId", 255);
    }
}
