package com.sherwinzeng.mementomed.education.infrastructure.async;

import java.time.Clock;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.sherwinzeng.mementomed.education.domain.session.StudyFeedbackBatchRepository;

/**
 * Deletes successfully processed raw feedback after its compensation retention period.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Component
public class StudyFeedbackAuditCleanupJob {
    private static final int CLEANUP_BATCH_SIZE = 500;

    private final StudyFeedbackBatchRepository batchRepository;
    private final Clock clock;
    private final Duration retention;

    public StudyFeedbackAuditCleanupJob(
            StudyFeedbackBatchRepository batchRepository,
            Clock clock,
            @Value("${memento.medical-education.feedback.processed-retention:PT720H}") Duration retention
    ) {
        this.batchRepository = batchRepository;
        this.clock = clock;
        this.retention = retention;
    }

    @Transactional
    @Scheduled(cron = "${memento.medical-education.feedback.cleanup-cron:0 45 3 * * *}")
    public void cleanup() {
        for (String batchId : batchRepository.findProcessedBefore(
                clock.instant().minus(retention),
                CLEANUP_BATCH_SIZE
        )) {
            batchRepository.deletePermanently(batchId);
        }
    }
}
