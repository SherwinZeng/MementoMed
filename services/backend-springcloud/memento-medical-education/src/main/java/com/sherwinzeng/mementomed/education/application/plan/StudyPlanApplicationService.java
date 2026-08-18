package com.sherwinzeng.mementomed.education.application.plan;

import java.time.Clock;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sherwinzeng.mementomed.education.application.common.EducationConflictException;
import com.sherwinzeng.mementomed.education.application.common.EducationNotFoundException;
import com.sherwinzeng.mementomed.education.domain.plan.LearnerStudyPlan;
import com.sherwinzeng.mementomed.education.domain.plan.LearnerStudyPlanRepository;

/**
 * Application service for learner-owned long-term study plans.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class StudyPlanApplicationService {
    private final LearnerStudyPlanRepository studyPlanRepository;
    private final Clock clock;

    public StudyPlanApplicationService(LearnerStudyPlanRepository studyPlanRepository, Clock clock) {
        this.studyPlanRepository = Objects.requireNonNull(
                studyPlanRepository,
                "studyPlanRepository must not be null"
        );
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Transactional(readOnly = true)
    public Optional<StudyPlanView> findCurrentPlan(Long learnerId) {
        return studyPlanRepository.findByLearnerId(learnerId).map(StudyPlanView::from);
    }

    @Transactional
    public StudyPlanView createPlan(SaveStudyPlanCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        if (studyPlanRepository.findByLearnerIdForUpdate(command.learnerId()).isPresent()) {
            throw new EducationConflictException("The learner already has a study plan");
        }
        Instant now = clock.instant();
        LearnerStudyPlan studyPlan = LearnerStudyPlan.create(
                command.learnerId(),
                command.memoryAlgorithm(),
                command.dailyNewWordTarget(),
                command.zoneId(),
                command.departmentSelections(),
                now
        );
        return StudyPlanView.from(studyPlanRepository.save(studyPlan));
    }

    @Transactional
    public StudyPlanView updateSettings(SaveStudyPlanCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        LearnerStudyPlan studyPlan = studyPlanRepository.findByLearnerIdForUpdate(command.learnerId())
                .orElseThrow(() -> new EducationNotFoundException("Study plan does not exist"));
        if (studyPlan.memoryAlgorithm() != command.memoryAlgorithm()) {
            throw new EducationConflictException("Memory algorithm changes must use the migration API");
        }
        studyPlan.updateSettings(
                command.dailyNewWordTarget(),
                command.zoneId(),
                command.departmentSelections(),
                clock.instant()
        );
        return StudyPlanView.from(studyPlanRepository.save(studyPlan));
    }
}
