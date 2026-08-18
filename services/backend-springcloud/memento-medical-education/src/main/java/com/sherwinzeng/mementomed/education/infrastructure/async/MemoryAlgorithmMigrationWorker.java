package com.sherwinzeng.mementomed.education.infrastructure.async;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import com.sherwinzeng.mementomed.common.logging.MementoLogContext;
import com.sherwinzeng.mementomed.education.application.migration.MemoryAlgorithmMigrationApplicationService;
import com.sherwinzeng.mementomed.education.application.migration.MemoryAlgorithmMigrationProcessor;
import com.sherwinzeng.mementomed.education.domain.migration.MemoryAlgorithmMigration;
import com.sherwinzeng.mementomed.education.domain.migration.MemoryAlgorithmMigrationRepository;
import lombok.extern.slf4j.Slf4j;

/**
 * Durable polling worker for migration and rollback jobs stored in MySQL.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Component
public class MemoryAlgorithmMigrationWorker {
    private static final int DISPATCH_BATCH_SIZE = 10;

    private final MemoryAlgorithmMigrationRepository migrationRepository;
    private final MemoryAlgorithmMigrationProcessor processor;
    private final MemoryAlgorithmMigrationApplicationService applicationService;
    private final ThreadPoolTaskExecutor executor;
    private final Set<String> inFlight = ConcurrentHashMap.newKeySet();

    public MemoryAlgorithmMigrationWorker(
            MemoryAlgorithmMigrationRepository migrationRepository,
            MemoryAlgorithmMigrationProcessor processor,
            MemoryAlgorithmMigrationApplicationService applicationService,
            @Qualifier("memoryMigrationExecutor") ThreadPoolTaskExecutor executor
    ) {
        this.migrationRepository = migrationRepository;
        this.processor = processor;
        this.applicationService = applicationService;
        this.executor = executor;
    }

    @Scheduled(fixedDelayString = "${memento.medical-education.migration.dispatch-delay:1000}")
    public void dispatch() {
        for (MemoryAlgorithmMigration migration : migrationRepository.findPending(DISPATCH_BATCH_SIZE)) {
            if (inFlight.add(migration.migrationId())) {
                executor.execute(() -> process(migration));
            }
        }
    }

    private void process(MemoryAlgorithmMigration migration) {
        boolean rollback = migration.status() == MemoryAlgorithmMigration.Status.ROLLBACK_REQUESTED;
        try {
            log.info("{} memory migration processing started: migrationId={}, learnerId={}, status={}",
                    MementoLogContext.LOG_TITLE,
                    migration.migrationId(),
                    migration.learnerId(),
                    migration.status());
            processor.process(migration.migrationId(), migration.learnerId());
            log.info("{} memory migration processing finished: migrationId={}, learnerId={}",
                    MementoLogContext.LOG_TITLE, migration.migrationId(), migration.learnerId());
        } catch (RuntimeException ex) {
            log.error("{} memory migration processing failed: migrationId={}, learnerId={}",
                    MementoLogContext.LOG_TITLE, migration.migrationId(), migration.learnerId(), ex);
            try {
                applicationService.markFailed(
                        migration.migrationId(),
                        migration.learnerId(),
                        rollback,
                        ex.getMessage()
                );
            } catch (RuntimeException compensationFailure) {
                log.error("{} memory migration failure compensation failed: migrationId={}, learnerId={}",
                        MementoLogContext.LOG_TITLE,
                        migration.migrationId(),
                        migration.learnerId(),
                        compensationFailure);
            }
        } finally {
            inFlight.remove(migration.migrationId());
        }
    }
}
