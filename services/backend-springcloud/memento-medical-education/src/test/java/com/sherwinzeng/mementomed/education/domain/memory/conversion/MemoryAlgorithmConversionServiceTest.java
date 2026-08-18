package com.sherwinzeng.mementomed.education.domain.memory.conversion;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;
import com.sherwinzeng.mementomed.education.domain.study.StudyItemType;

/**
 * Contract tests for conservative conversion between all supported memory algorithms.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class MemoryAlgorithmConversionServiceTest {
    private static final Instant LAST_PRACTICED_AT = Instant.parse("2026-08-01T08:00:00Z");
    private static final Instant CONVERTED_AT = Instant.parse("2026-08-10T08:00:00Z");
    private static final Instant NEXT_REVIEW_AT = LAST_PRACTICED_AT.plus(Duration.ofDays(15));

    private final MemoryAlgorithmConversionService conversionService = new MemoryAlgorithmConversionService(
            new MemoryStateAdapterRegistry(List.of(
                    new EbbinghausMemoryStateAdapter(),
                    new Sm2MemoryStateAdapter(),
                    new FsrsMemoryStateAdapter()
            )),
            new ConservativeMemoryConversionPolicy()
    );

    @ParameterizedTest
    @MethodSource("conversionDirections")
    void convertsEveryDirectionWithoutSkippingReviews(
            MemoryAlgorithmCode sourceAlgorithm,
            MemoryAlgorithmCode targetAlgorithm
    ) {
        LearnerStudyProgress source = progress(sourceAlgorithm, stateJson(sourceAlgorithm));

        MemoryConversionResult result = conversionService.convert(source, targetAlgorithm, CONVERTED_AT);
        LearnerStudyProgress converted = result.toProgress(source);

        assertThat(result.sourceAlgorithm()).isEqualTo(sourceAlgorithm);
        assertThat(result.targetAlgorithm()).isEqualTo(targetAlgorithm);
        assertThat(result.nextReviewAt()).isBeforeOrEqualTo(source.nextReviewAt());
        assertThat(result.masteryLevel()).isLessThanOrEqualTo(source.masteryLevel());
        assertThat(result.memoryStrength()).isLessThanOrEqualTo(source.memoryStrength());
        assertThat(result.practiceCount()).isEqualTo(source.practiceCount());
        assertThat(result.lapseCount()).isEqualTo(source.lapseCount());
        assertThat(result.lastPracticedAt()).isEqualTo(source.lastPracticedAt());
        assertThat(result.status()).isEqualTo(source.status());
        assertThat(result.confidence()).isEqualTo(MemoryConversionConfidence.MEDIUM);
        assertThat(result.migrationGuard().reviewsRemaining()).isEqualTo(2);
        assertThat(result.migrationGuard().maximumInterval()).isEqualTo(Duration.ofDays(15));
        assertThat(result.algorithmStateJson())
                .contains("\"algorithm\":\"" + targetAlgorithm.code() + "\"")
                .contains("\"migrationSourceAlgorithm\":\"" + sourceAlgorithm.code() + "\"")
                .contains("\"migrationGuardReviewsRemaining\":2");
        assertThat(converted.memoryAlgorithmCode()).isEqualTo(targetAlgorithm.code());
        assertThat(converted.practiceCount()).isEqualTo(source.practiceCount());
        assertTargetStateIsValid(targetAlgorithm, result.algorithmStateJson());
    }

    @Test
    void fallsBackToCommonProgressWhenPrivateStateIsInvalid() {
        LearnerStudyProgress source = progress(MemoryAlgorithmCode.FSRS, "not-json");

        MemoryConversionResult result = conversionService.convert(source, MemoryAlgorithmCode.SM2, CONVERTED_AT);

        assertThat(result.confidence()).isEqualTo(MemoryConversionConfidence.LOW);
        assertThat(result.migrationGuard().reviewsRemaining()).isEqualTo(3);
        assertThat(result.nextReviewAt()).isBeforeOrEqualTo(source.nextReviewAt());
        assertThat(result.masteryLevel()).isLessThan(source.masteryLevel());
        assertThat(result.memoryStrength()).isLessThan(source.memoryStrength());
    }

    @Test
    void returnsExactNoOpWhenAlgorithmDoesNotChange() {
        LearnerStudyProgress source = progress(MemoryAlgorithmCode.FSRS, stateJson(MemoryAlgorithmCode.FSRS));

        MemoryConversionResult result = conversionService.convert(source, MemoryAlgorithmCode.FSRS, CONVERTED_AT);

        assertThat(result.nextReviewAt()).isEqualTo(source.nextReviewAt());
        assertThat(result.masteryLevel()).isEqualByComparingTo(source.masteryLevel());
        assertThat(result.memoryStrength()).isEqualByComparingTo(source.memoryStrength());
        assertThat(result.algorithmStateJson()).isEqualTo(source.algorithmStateJson());
        assertThat(result.confidence()).isEqualTo(MemoryConversionConfidence.HIGH);
        assertThat(result.migrationGuard().active()).isFalse();
    }

    private static Stream<Arguments> conversionDirections() {
        return Stream.of(
                Arguments.of(MemoryAlgorithmCode.FSRS, MemoryAlgorithmCode.SM2),
                Arguments.of(MemoryAlgorithmCode.FSRS, MemoryAlgorithmCode.EBBINGHAUS),
                Arguments.of(MemoryAlgorithmCode.SM2, MemoryAlgorithmCode.FSRS),
                Arguments.of(MemoryAlgorithmCode.SM2, MemoryAlgorithmCode.EBBINGHAUS),
                Arguments.of(MemoryAlgorithmCode.EBBINGHAUS, MemoryAlgorithmCode.FSRS),
                Arguments.of(MemoryAlgorithmCode.EBBINGHAUS, MemoryAlgorithmCode.SM2)
        );
    }

    private LearnerStudyProgress progress(MemoryAlgorithmCode algorithm, String algorithmStateJson) {
        return LearnerStudyProgress.rehydrate(
                1001L,
                2001L,
                StudyItemType.VOCABULARY_CARD,
                algorithm.code(),
                LearnerStudyProgress.Status.REVIEWING,
                NEXT_REVIEW_AT,
                LAST_PRACTICED_AT,
                12,
                2,
                BigDecimal.valueOf(0.8),
                BigDecimal.valueOf(0.7),
                algorithmStateJson
        );
    }

    private String stateJson(MemoryAlgorithmCode algorithm) {
        return switch (algorithm) {
            case FSRS -> """
                    {"algorithm":"fsrs","version":"fsrs-6","stability":15.0,"difficulty":6.0,
                    "retrievability":0.82,"intervalDays":15,"lastRating":3,"desiredRetention":0.9}
                    """;
            case SM2 -> """
                    {"algorithm":"sm2","easeFactor":2.1,"repetition":4,"intervalDays":15,"lastQuality":4}
                    """;
            case EBBINGHAUS -> """
                    {"algorithm":"ebbinghaus","stage":7,"reviewInterval":"PT360H","lastFeedback":"GOOD"}
                    """;
        };
    }

    private void assertTargetStateIsValid(MemoryAlgorithmCode targetAlgorithm, String stateJson) {
        switch (targetAlgorithm) {
            case FSRS -> assertThat(stateJson)
                    .contains("\"version\":\"fsrs-6\"")
                    .contains("\"stability\":")
                    .contains("\"difficulty\":");
            case SM2 -> assertThat(stateJson)
                    .contains("\"easeFactor\":")
                    .contains("\"repetition\":")
                    .contains("\"intervalDays\":15");
            case EBBINGHAUS -> assertThat(stateJson)
                    .contains("\"stage\":7")
                    .contains("\"reviewInterval\":\"PT360H\"");
        }
    }
}
