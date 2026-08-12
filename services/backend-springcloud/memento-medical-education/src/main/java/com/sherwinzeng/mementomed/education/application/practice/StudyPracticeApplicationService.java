package com.sherwinzeng.mementomed.education.application.practice;

import java.util.Objects;
import java.util.function.Supplier;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sherwinzeng.mementomed.education.domain.memory.MemorySchedulingPolicy;
import com.sherwinzeng.mementomed.education.domain.memory.MemorySchedulingPolicyRegistry;
import com.sherwinzeng.mementomed.education.domain.memory.ReviewSchedule;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgressRepository;
import com.sherwinzeng.mementomed.education.domain.study.PracticePerformance;

/**
 * Application service that coordinates one completed medical practice attempt.
 *
 * <p>The service owns the use-case flow: load learner progress, create progress when this is the
 * first attempt, resolve the selected memory algorithm, apply the calculated review schedule, and
 * save the aggregate. Medical content grading belongs upstream; this service only handles learning
 * progress and memory scheduling.</p>
 *
 * @author sherwinzeng <zengxiangruiit@gmail.com>
 */
@Service
public class StudyPracticeApplicationService {
    private final Supplier<LearnerStudyProgressRepository> progressRepositorySupplier;
    private final MemorySchedulingPolicyRegistry policyRegistry;

    @Autowired
    public StudyPracticeApplicationService(
            ObjectProvider<LearnerStudyProgressRepository> progressRepositoryProvider,
            MemorySchedulingPolicyRegistry policyRegistry
    ) {
        this(
                Objects.requireNonNull(
                        progressRepositoryProvider,
                        "progressRepositoryProvider must not be null"
                )::getIfAvailable,
                policyRegistry
        );
    }

    StudyPracticeApplicationService(
            Supplier<LearnerStudyProgressRepository> progressRepositorySupplier,
            MemorySchedulingPolicyRegistry policyRegistry
    ) {
        this.progressRepositorySupplier = Objects.requireNonNull(
                progressRepositorySupplier,
                "progressRepositorySupplier must not be null"
        );
        this.policyRegistry = Objects.requireNonNull(policyRegistry, "policyRegistry must not be null");
    }

    /**
     * Submits one learner practice attempt and updates the spaced-review progress.
     *
     * @param command completed practice attempt command
     * @return saved learner progress after applying the calculated review schedule
     */
    @Transactional
    public LearnerStudyProgress submitPracticeAttempt(SubmitPracticeAttemptCommand command) {
        Objects.requireNonNull(command, "command must not be null");

        LearnerStudyProgressRepository progressRepository = progressRepository();
        LearnerStudyProgress progress = loadOrCreateProgress(command, progressRepository);
        PracticePerformance performance = command.toPracticePerformance();
        MemorySchedulingPolicy policy = policyRegistry.resolve(progress.memoryAlgorithmCode());
        ReviewSchedule schedule = policy.schedule(progress, performance);

        schedule.applyTo(progress, performance);
        return progressRepository.save(progress);
    }

    private LearnerStudyProgress loadOrCreateProgress(
            SubmitPracticeAttemptCommand command,
            LearnerStudyProgressRepository progressRepository
    ) {
        return progressRepository.findByLearnerIdAndStudyItem(
                command.learnerId(),
                command.studyItemId(),
                command.studyItemType()
        ).orElseGet(() -> LearnerStudyProgress.createNew(
                command.learnerId(),
                command.studyItemId(),
                command.studyItemType(),
                command.memoryAlgorithmCode(),
                command.practicedAt()
        ));
    }

    private LearnerStudyProgressRepository progressRepository() {
        LearnerStudyProgressRepository progressRepository = progressRepositorySupplier.get();
        if (progressRepository == null) {
            throw new IllegalStateException("LearnerStudyProgressRepository bean is required");
        }
        return progressRepository;
    }
}
