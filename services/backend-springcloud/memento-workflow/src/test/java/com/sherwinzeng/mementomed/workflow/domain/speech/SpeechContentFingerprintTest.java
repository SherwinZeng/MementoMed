package com.sherwinzeng.mementomed.workflow.domain.speech;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SpeechContentFingerprintTest {
    private static final SpeechConfiguration CONFIGURATION = new SpeechConfiguration(
            "aliyun", "cosyvoice-v3-flash", "longxiaochun_v3", "mp3", 24000);

    @Test
    void producesStableCrossLanguageSha256Contract() {
        assertThat(SpeechContentFingerprint.sha256("myocardial infarction", CONFIGURATION))
                .isEqualTo("50b7d5dce3fc052176f40538f028b3292a6ba3bb17d8d6255bd42352b26930dc");
    }

    @Test
    void excludesUnrelatedClinicalMetadataByAcceptingOnlySpeechInputAndConfiguration() {
        String original = SpeechContentFingerprint.sha256("warfarin 5 milligrams", CONFIGURATION);
        String sameInput = SpeechContentFingerprint.sha256("  warfarin 5 milligrams  ", CONFIGURATION);
        String changedVoice = SpeechContentFingerprint.sha256(
                "warfarin 5 milligrams",
                new SpeechConfiguration("aliyun", "cosyvoice-v3-flash", "another_voice", "mp3", 24000));

        assertThat(sameInput).isEqualTo(original);
        assertThat(changedVoice).isNotEqualTo(original);
    }
}
