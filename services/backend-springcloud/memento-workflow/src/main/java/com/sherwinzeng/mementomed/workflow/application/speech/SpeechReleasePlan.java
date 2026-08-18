package com.sherwinzeng.mementomed.workflow.application.speech;

/**
 * Planning result returned to an internal management workflow caller.
 *
 * @param releaseId generated release aggregate id
 * @param releaseVersion immutable release version
 * @param inputCount raw input candidate count
 * @param canonicalTermCount deduplicated canonical term count
 * @param generationTaskCount tasks requiring provider execution
 * @param reusedAssetCount tasks satisfied by an identical existing asset
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public record SpeechReleasePlan(
        String releaseId,
        String releaseVersion,
        int inputCount,
        int canonicalTermCount,
        int generationTaskCount,
        int reusedAssetCount
) {
}
