package com.sherwinzeng.mementomed.workflow.infrastructure.verification;

import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.sherwinzeng.mementomed.common.logging.MementoLogContext;
import com.sherwinzeng.mementomed.workflow.application.datasource.WorkflowDataSource;
import com.sherwinzeng.mementomed.workflow.application.speech.SpeechReleaseVerificationApplicationService;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechReleaseRepository;

import lombok.extern.slf4j.Slf4j;

/**
 * Recovers and activates durable releases that reached the VERIFYING state.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Component
@WorkflowDataSource("medicalEducation")
public class SpeechReleaseVerificationJob {
    private final SpeechReleaseRepository releaseRepository;
    private final SpeechReleaseVerificationApplicationService verificationApplicationService;
    private final int batchSize;

    @Autowired
    public SpeechReleaseVerificationJob(
            SpeechReleaseRepository releaseRepository,
            SpeechReleaseVerificationApplicationService verificationApplicationService,
            @Value("${memento.workflow.speech.verification.batch-size:20}") int batchSize
    ) {
        this.releaseRepository = Objects.requireNonNull(releaseRepository, "releaseRepository must not be null");
        this.verificationApplicationService = Objects.requireNonNull(
                verificationApplicationService, "verificationApplicationService must not be null");
        this.batchSize = Math.max(1, batchSize);
    }

    @Scheduled(fixedDelayString = "${memento.workflow.speech.verification.poll-interval:1s}")
    public void activateVerifiedReleases() {
        for (String releaseId : releaseRepository.findVerificationCandidates(batchSize)) {
            try {
                verificationApplicationService.verifyAndActivate(releaseId);
            } catch (RuntimeException exception) {
                log.error("{} speech_release_verification_failed releaseId={} error={}",
                        MementoLogContext.LOG_TITLE,
                        releaseId,
                        exception.getMessage(),
                        exception);
            }
        }
    }
}
