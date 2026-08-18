package com.sherwinzeng.mementomed.event.speech;

/**
 * Stable routing keys and contract versions for the speech asset workflow.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public final class SpeechEventTypes {
    public static final String GENERATION_REQUESTED = "education.speech.generation-requested.v1";
    public static final String ASSET_GENERATED = "speech.asset.generated.v1";
    public static final String ASSET_GENERATION_FAILED = "speech.asset.generation-failed.v1";
    public static final int VERSION_1 = 1;

    private SpeechEventTypes() {
    }
}
