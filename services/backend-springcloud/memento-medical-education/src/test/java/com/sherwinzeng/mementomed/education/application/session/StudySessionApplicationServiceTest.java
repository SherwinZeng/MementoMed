package com.sherwinzeng.mementomed.education.application.session;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.education.application.common.EducationNotFoundException;
import com.sherwinzeng.mementomed.education.domain.plan.LearnerStudyPlanRepository;
import com.sherwinzeng.mementomed.education.domain.session.DepartmentStudyHistory;
import com.sherwinzeng.mementomed.education.domain.session.OverdueRecoveryPolicy;
import com.sherwinzeng.mementomed.education.domain.session.StudySession;
import com.sherwinzeng.mementomed.education.domain.session.StudySessionItem;
import com.sherwinzeng.mementomed.education.domain.session.StudySessionRepository;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgress;
import com.sherwinzeng.mementomed.education.domain.study.LearnerStudyProgressRepository;
import com.sherwinzeng.mementomed.education.domain.study.StudyItemType;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTerm;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTermDifficulty;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTermRepository;
import com.sherwinzeng.mementomed.education.domain.vocabulary.sampling.DepartmentSamplingPolicy;

class StudySessionApplicationServiceTest {
    private final PagingSessionRepository sessionRepository = new PagingSessionRepository();
    private final InMemoryMedicalTermRepository termRepository = new InMemoryMedicalTermRepository();
    private final InMemoryStudySessionRuntime sessionRuntime = new InMemoryStudySessionRuntime();
    private StudySessionApplicationService applicationService;

    @BeforeEach
    void setUp() {
        applicationService = new StudySessionApplicationService(
                new UnusedPlanRepository(),
                new UnusedProgressRepository(),
                termRepository,
                sessionRepository,
                sessionRuntime,
                context -> {
                    throw new UnsupportedOperationException("Sampling is not used by card pagination tests");
                },
                new OverdueRecoveryPolicy(),
                (messageKey, args) -> messageKey,
                Clock.fixed(Instant.parse("2026-08-17T05:00:00Z"), ZoneOffset.UTC)
        );
    }

    @Test
    void returnsTenCardsAndAnImmutablePositionCursor() {
        List<StudySessionItem> loadedItems = java.util.stream.IntStream.rangeClosed(10, 20)
                .mapToObj(this::item)
                .toList();
        sessionRepository.owned = true;
        sessionRepository.items = loadedItems;

        StudySessionCardPage page = applicationService.getCards(7L, "session-1", 9, 10);

        assertThat(page.cards()).hasSize(10);
        assertThat(page.cards()).extracting(StudySessionCardView::position)
                .containsExactlyElementsOf(java.util.stream.IntStream.rangeClosed(10, 19).boxed().toList());
        assertThat(page.nextCardPosition()).isEqualTo(19);
        assertThat(page.hasMore()).isTrue();
    }

    @Test
    void rejectsForeignSessionsAndOversizedPages() {
        sessionRepository.owned = false;

        assertThatThrownBy(() -> applicationService.getCards(7L, "foreign", -1, 10))
                .isInstanceOf(EducationNotFoundException.class);
        assertThatThrownBy(() -> applicationService.getCards(7L, "session-1", -1, 51))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private StudySessionItem item(int position) {
        return StudySessionItem.pending(
                "session-1",
                position,
                (long) position + 1,
                MedicalDepartment.CARDIOVASCULAR_MEDICINE,
                StudySessionItem.Source.NEW
        );
    }

    private MedicalTerm term(Long termId) {
        return MedicalTerm.create(
                termId,
                "term " + termId,
                "词义 " + termId,
                "/term/",
                null,
                MedicalDepartment.CARDIOVASCULAR_MEDICINE,
                MedicalTermDifficulty.CLINICAL,
                "Clinical example"
        );
    }

    private final class InMemoryMedicalTermRepository implements MedicalTermRepository {
        @Override
        public Optional<MedicalTerm> findById(Long termId) {
            return Optional.of(term(termId));
        }

        @Override
        public List<MedicalTerm> findEnabledByDepartment(MedicalDepartment department) {
            return List.of();
        }

        @Override
        public MedicalTerm save(MedicalTerm term) {
            return term;
        }
    }

    private static final class PagingSessionRepository implements StudySessionRepository {
        private boolean owned;
        private List<StudySessionItem> items = List.of();

        @Override
        public Optional<StudySession> findByLearnerIdAndStudyDate(Long learnerId, LocalDate studyDate) {
            return Optional.empty();
        }

        @Override
        public Optional<StudySession> findBySessionIdAndLearnerId(String sessionId, Long learnerId) {
            if (!owned) {
                return Optional.empty();
            }
            return Optional.of(StudySession.create(
                    sessionId,
                    learnerId,
                    LocalDate.of(2026, 8, 17),
                    1L,
                    1,
                    items.size(),
                    0,
                    items,
                    Instant.parse("2026-08-17T05:00:00Z")
            ));
        }

        @Override
        public boolean existsBySessionIdAndLearnerId(String sessionId, Long learnerId) {
            return owned;
        }

        @Override
        public Optional<StudySession> findBySessionIdAndLearnerIdForUpdate(String sessionId, Long learnerId) {
            return Optional.empty();
        }

        @Override
        public List<StudySessionItem> findItemsAfterPosition(String sessionId, int afterPosition, int limit) {
            return items.stream()
                    .filter(item -> item.position() > afterPosition)
                    .limit(limit)
                    .toList();
        }

        @Override
        public Map<MedicalDepartment, DepartmentStudyHistory> findDepartmentHistory(
                Long learnerId,
                LocalDate sinceDate,
                LocalDate beforeDate
        ) {
            return Map.of();
        }

        @Override
        public StudySession save(StudySession session) {
            return session;
        }
    }

    private static final class UnusedPlanRepository implements LearnerStudyPlanRepository {
        @Override
        public Optional<com.sherwinzeng.mementomed.education.domain.plan.LearnerStudyPlan> findByLearnerId(
                Long learnerId
        ) {
            return Optional.empty();
        }

        @Override
        public Optional<com.sherwinzeng.mementomed.education.domain.plan.LearnerStudyPlan> findByLearnerIdForUpdate(
                Long learnerId
        ) {
            return Optional.empty();
        }

        @Override
        public com.sherwinzeng.mementomed.education.domain.plan.LearnerStudyPlan save(
                com.sherwinzeng.mementomed.education.domain.plan.LearnerStudyPlan studyPlan
        ) {
            return studyPlan;
        }
    }

    private static final class UnusedProgressRepository implements LearnerStudyProgressRepository {
        @Override
        public Optional<LearnerStudyProgress> findByLearnerIdAndStudyItem(
                Long learnerId,
                Long studyItemId,
                StudyItemType studyItemType
        ) {
            return Optional.empty();
        }

        @Override
        public Optional<LearnerStudyProgress> findByLearnerIdAndStudyItemForUpdate(
                Long learnerId,
                Long studyItemId,
                StudyItemType studyItemType
        ) {
            return Optional.empty();
        }

        @Override
        public LearnerStudyProgress save(LearnerStudyProgress progress) {
            return progress;
        }

        @Override
        public List<LearnerStudyProgress> findDueVocabularyByLearnerId(Long learnerId, Instant dueAt, int limit) {
            return List.of();
        }

        @Override
        public long countDueVocabularyByLearnerId(Long learnerId, Instant dueAt) {
            return 0;
        }

        @Override
        public List<LearnerStudyProgress> findAllByLearnerId(Long learnerId) {
            return List.of();
        }

        @Override
        public List<LearnerStudyProgress> findAllByLearnerIdForUpdate(Long learnerId) {
            return List.of();
        }
    }
}
