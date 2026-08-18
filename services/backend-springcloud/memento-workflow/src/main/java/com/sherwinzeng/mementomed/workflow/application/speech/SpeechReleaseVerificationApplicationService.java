package com.sherwinzeng.mementomed.workflow.application.speech;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sherwinzeng.mementomed.common.logging.MementoLogContext;
import com.sherwinzeng.mementomed.workflow.application.datasource.WorkflowDataSource;
import com.sherwinzeng.mementomed.workflow.domain.speech.MedicalTermAudioAssetRepository;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechRelease;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechReleaseRepository;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechReleaseStatus;

import lombok.extern.slf4j.Slf4j;

/**
 * Verifies one durable release snapshot and atomically switches the active publication pointer.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Service
@WorkflowDataSource("medicalEducation")
public class SpeechReleaseVerificationApplicationService {
    private static final String ACTIVE_CHANNEL = "medical-vocabulary";

    private final SpeechReleaseRepository releaseRepository;
    private final MedicalTermAudioAssetRepository assetRepository;
    private final Clock clock;

    @Autowired
    public SpeechReleaseVerificationApplicationService(
            SpeechReleaseRepository releaseRepository,
            MedicalTermAudioAssetRepository assetRepository,
            Clock clock
    ) {
        this.releaseRepository = Objects.requireNonNull(releaseRepository, "releaseRepository must not be null");
        this.assetRepository = Objects.requireNonNull(assetRepository, "assetRepository must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Transactional(rollbackFor = Exception.class)
    public void verifyAndActivate(String releaseId) {
        SpeechRelease release = releaseRepository.findByIdForUpdate(releaseId)
                .orElseThrow(() -> new IllegalArgumentException("Speech release does not exist: " + releaseId));
        if (release.status() != SpeechReleaseStatus.VERIFYING) {
            return;
        }
        int persistedAssetCount = assetRepository.countByReleaseId(release.releaseId());
        if (persistedAssetCount != release.totalTaskCount()) {
            throw new IllegalStateException(
                    "Speech release asset verification failed: expected=" + release.totalTaskCount()
                            + ", actual=" + persistedAssetCount);
        }

        Instant now = clock.instant();
        long expectedVersion = release.version();
        release.activate(now);
        releaseRepository.activate(ACTIVE_CHANNEL, release.releaseId());
        releaseRepository.update(release, expectedVersion);
        log.info("{} speech_release_activated releaseId={} releaseVersion={} assetCount={} activatedAt={}",
                MementoLogContext.LOG_TITLE,
                release.releaseId(),
                release.releaseVersion(),
                persistedAssetCount,
                release.activatedAt());
    }
}
