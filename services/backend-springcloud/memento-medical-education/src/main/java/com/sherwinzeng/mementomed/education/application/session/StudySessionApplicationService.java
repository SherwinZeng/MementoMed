package com.sherwinzeng.mementomed.education.application.session;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;

import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sherwinzeng.mementomed.common.application.i18n.MessageLocalizer;
import com.sherwinzeng.mementomed.common.logging.MementoLogContext;
import com.sherwinzeng.mementomed.education.application.common.EducationNotFoundException;
import com.sherwinzeng.mementomed.education.application.session.runtime.StudySessionRuntime;
import com.sherwinzeng.mementomed.education.domain.plan.LearnerStudyPlan;
import com.sherwinzeng.mementomed.education.domain.plan.LearnerStudyPlanRepository;
import com.sherwinzeng.mementomed.education.domain.plan.StudyPlanDepartment;
import com.sherwinzeng.mementomed.education.domain.session.DailyStudyLoad;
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
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTermRepository;
import com.sherwinzeng.mementomed.education.domain.vocabulary.sampling.DepartmentSamplingCandidate;
import com.sherwinzeng.mementomed.education.domain.vocabulary.sampling.DepartmentSamplingContext;
import com.sherwinzeng.mementomed.education.domain.vocabulary.sampling.DepartmentSamplingPolicy;
import com.sherwinzeng.mementomed.education.domain.vocabulary.sampling.DepartmentSamplingResult;
import lombok.extern.slf4j.Slf4j;

/**
 * Application service that creates and restores deterministic daily vocabulary sessions.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
@Slf4j
public class StudySessionApplicationService {
    private static final int HISTORY_DAYS = 30;
    private static final int FIRST_SESSION_SEQUENCE = 1;
    public static final int DEFAULT_CARD_PAGE_SIZE = 10;
    public static final int MAX_CARD_PAGE_SIZE = 50;

    private final LearnerStudyPlanRepository studyPlanRepository;
    private final LearnerStudyProgressRepository progressRepository;
    private final MedicalTermRepository termRepository;
    private final StudySessionRepository sessionRepository;
    private final StudySessionRuntime sessionRuntime;
    private final DepartmentSamplingPolicy departmentSamplingPolicy;
    private final OverdueRecoveryPolicy overdueRecoveryPolicy;
    private final MessageLocalizer messageLocalizer;
    private final Clock clock;

    public StudySessionApplicationService(
            LearnerStudyPlanRepository studyPlanRepository,
            LearnerStudyProgressRepository progressRepository,
            MedicalTermRepository termRepository,
            StudySessionRepository sessionRepository,
            StudySessionRuntime sessionRuntime,
            DepartmentSamplingPolicy departmentSamplingPolicy,
            OverdueRecoveryPolicy overdueRecoveryPolicy,
            MessageLocalizer messageLocalizer,
            Clock clock
    ) {
        this.studyPlanRepository = Objects.requireNonNull(studyPlanRepository, "studyPlanRepository must not be null");
        this.progressRepository = Objects.requireNonNull(progressRepository, "progressRepository must not be null");
        this.termRepository = Objects.requireNonNull(termRepository, "termRepository must not be null");
        this.sessionRepository = Objects.requireNonNull(sessionRepository, "sessionRepository must not be null");
        this.sessionRuntime = Objects.requireNonNull(sessionRuntime, "sessionRuntime must not be null");
        this.departmentSamplingPolicy = Objects.requireNonNull(
                departmentSamplingPolicy,
                "departmentSamplingPolicy must not be null"
        );
        this.overdueRecoveryPolicy = Objects.requireNonNull(
                overdueRecoveryPolicy,
                "overdueRecoveryPolicy must not be null"
        );
        this.messageLocalizer = Objects.requireNonNull(messageLocalizer, "messageLocalizer must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Transactional
    public StudySessionView createOrGetToday(Long learnerId) {
        LearnerStudyPlan plan = studyPlanRepository.findByLearnerIdForUpdate(learnerId)
                .orElseThrow(() -> new EducationNotFoundException("Study plan does not exist"));
        Instant now = clock.instant();
        LocalDate studyDate = LocalDate.ofInstant(now, plan.timeZone());
        log.info(
                "{} study_session_resolve_start traceId={} learnerId={} studyDate={} planVersion={} dailyNewWordTarget={}",
                MementoLogContext.LOG_TITLE,
                traceId(),
                learnerId,
                studyDate,
                plan.version(),
                plan.dailyNewWordTarget()
        );
        StudySession existingSession = sessionRepository.findByLearnerIdAndStudyDate(learnerId, studyDate)
                .orElse(null);
        if (existingSession == null) {
            return createSession(plan, studyDate, now);
        }
        sessionRuntime.initialize(existingSession);
        StudySessionView view = toView(existingSession);
        logSessionResolved("study_session_restored", learnerId, view);
        return view;
    }

    @Transactional(readOnly = true)
    public StudySessionView getToday(Long learnerId) {
        LearnerStudyPlan plan = studyPlanRepository.findByLearnerId(learnerId)
                .orElseThrow(() -> new EducationNotFoundException("Study plan does not exist"));
        LocalDate studyDate = LocalDate.ofInstant(clock.instant(), plan.timeZone());
        StudySession session = sessionRepository.findByLearnerIdAndStudyDate(learnerId, studyDate)
                .orElseThrow(() -> new EducationNotFoundException("Today's study session does not exist"));
        sessionRuntime.initialize(session);
        StudySessionView view = toView(session);
        logSessionResolved("study_session_loaded", learnerId, view);
        return view;
    }

    @Transactional(readOnly = true)
    public StudySessionCardPage getCards(
            Long learnerId,
            String sessionId,
            int afterPosition,
        int pageSize
    ) {
        if (afterPosition < -1) {
            log.warn(
                    "{} study_card_page_rejected traceId={} learnerId={} sessionId={} "
                            + "reason=invalid_cursor afterPosition={}",
                    MementoLogContext.LOG_TITLE,
                    traceId(),
                    learnerId,
                    sessionId,
                    afterPosition
            );
            throw new IllegalArgumentException("afterPosition must be at least -1");
        }
        if (pageSize < 1 || pageSize > MAX_CARD_PAGE_SIZE) {
            log.warn(
                    "{} study_card_page_rejected traceId={} learnerId={} sessionId={} "
                            + "reason=invalid_page_size pageSize={}",
                    MementoLogContext.LOG_TITLE,
                    traceId(),
                    learnerId,
                    sessionId,
                    pageSize
            );
            throw new IllegalArgumentException("pageSize must be between 1 and " + MAX_CARD_PAGE_SIZE);
        }
        StudySession session = sessionRepository.findBySessionIdAndLearnerId(sessionId, learnerId).orElse(null);
        if (session == null) {
            log.warn(
                    "{} study_card_page_rejected traceId={} learnerId={} sessionId={} "
                            + "reason=session_not_found_or_not_owned",
                    MementoLogContext.LOG_TITLE,
                    traceId(),
                    learnerId,
                    sessionId
            );
            throw new EducationNotFoundException("Study session does not exist");
        }
        sessionRuntime.initialize(session);
        StudySessionCardPage page = toCardPage(sessionRuntime.issueCards(
                learnerId,
                sessionId,
                afterPosition,
                pageSize
        ));
        log.info(
                "{} study_card_page_loaded traceId={} learnerId={} sessionId={} afterPosition={} pageSize={} "
                        + "returnedCount={} nextCardPosition={} hasMore={}",
                MementoLogContext.LOG_TITLE,
                traceId(),
                learnerId,
                sessionId,
                afterPosition,
                pageSize,
                page.cards().size(),
                page.nextCardPosition(),
                page.hasMore()
        );
        return page;
    }

    private StudySessionView createSession(LearnerStudyPlan plan, LocalDate studyDate, Instant now) {
        long dueReviewCount = progressRepository.countDueVocabularyByLearnerId(plan.learnerId(), now);
        int boundedDueCount = dueReviewCount > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) dueReviewCount;
        DailyStudyLoad load = overdueRecoveryPolicy.calculate(boundedDueCount, plan.dailyNewWordTarget());
        List<LearnerStudyProgress> dueProgress = progressRepository.findDueVocabularyByLearnerId(
                plan.learnerId(),
                now,
                Math.max(1, load.scheduledReviewCount())
        );
        List<MedicalTerm> dueTerms = resolveDueTerms(dueProgress, plan);
        Set<Long> trackedTermIds = trackedVocabularyTermIds(plan.learnerId());
        Map<MedicalDepartment, List<MedicalTerm>> unseenTerms = loadUnseenTerms(plan, trackedTermIds, studyDate);
        Map<MedicalDepartment, DepartmentStudyHistory> history = sessionRepository.findDepartmentHistory(
                plan.learnerId(),
                studyDate.minusDays(HISTORY_DAYS),
                studyDate
        );
        DepartmentSamplingResult allocation = departmentSamplingPolicy.sample(new DepartmentSamplingContext(
                plan.learnerId(),
                studyDate,
                plan.version(),
                FIRST_SESSION_SEQUENCE,
                load.newWordQuota(),
                samplingCandidates(plan, unseenTerms, history, studyDate)
        ));
        List<MedicalTerm> newTerms = resolveAllocatedTerms(allocation, unseenTerms);
        String sessionId = UUID.randomUUID().toString();
        List<StudySessionItem> items = buildSessionItems(sessionId, dueTerms, newTerms);
        StudySession session = StudySession.create(
                sessionId,
                plan.learnerId(),
                studyDate,
                plan.version(),
                FIRST_SESSION_SEQUENCE,
                load.newWordQuota(),
                load.dueReviewCount(),
                items,
                now
        );
        StudySession savedSession = sessionRepository.save(session);
        sessionRuntime.initialize(savedSession);
        StudySessionView view = toView(savedSession);
        log.info(
                "{} study_session_created traceId={} learnerId={} sessionId={} studyDate={} planVersion={} "
                        + "dueReviewCount={} scheduledReviewCount={} newWordQuota={} selectedReviewCount={} "
                        + "selectedNewCount={} totalItemCount={} initialCardCount={} nextCardPosition={} hasMoreCards={}",
                MementoLogContext.LOG_TITLE,
                traceId(),
                plan.learnerId(),
                view.sessionId(),
                studyDate,
                plan.version(),
                load.dueReviewCount(),
                load.scheduledReviewCount(),
                load.newWordQuota(),
                dueTerms.size(),
                newTerms.size(),
                view.reviewItemCount() + view.newItemCount(),
                view.cards().size(),
                view.nextCardPosition(),
                view.hasMoreCards()
        );
        return view;
    }

    private List<MedicalTerm> resolveDueTerms(
            List<LearnerStudyProgress> dueProgress,
            LearnerStudyPlan plan
    ) {
        Map<Long, MedicalTerm> termsById = indexTermsByCanonicalId(termRepository.findPreferredByTermIds(
                dueProgress.stream().map(LearnerStudyProgress::studyItemId).toList(),
                plan.departments().stream().map(StudyPlanDepartment::department).toList()
        ));
        return dueProgress.stream()
                .map(progress -> termsById.get(progress.studyItemId()))
                .filter(Objects::nonNull)
                .filter(MedicalTerm::enabled)
                .toList();
    }

    private Set<Long> trackedVocabularyTermIds(Long learnerId) {
        Set<Long> termIds = new HashSet<>();
        for (LearnerStudyProgress progress : progressRepository.findAllByLearnerId(learnerId)) {
            if (progress.studyItemType() == StudyItemType.VOCABULARY_CARD) {
                termIds.add(progress.studyItemId());
            }
        }
        return termIds;
    }

    private Map<MedicalDepartment, List<MedicalTerm>> loadUnseenTerms(
            LearnerStudyPlan plan,
            Set<Long> trackedTermIds,
            LocalDate studyDate
    ) {
        Map<MedicalDepartment, List<MedicalTerm>> unseenTerms = new EnumMap<>(MedicalDepartment.class);
        Map<Long, MedicalTerm> contextByCanonicalTerm = new HashMap<>();
        long seed = plan.learnerId() ^ studyDate.toEpochDay() ^ Long.rotateLeft(plan.version(), 17);
        for (StudyPlanDepartment selection : plan.departments()) {
            unseenTerms.put(selection.department(), new ArrayList<>());
            termRepository.findEnabledByDepartment(selection.department()).stream()
                    .filter(MedicalTerm::enabled)
                    .filter(term -> !trackedTermIds.contains(term.studyItemId()))
                    .forEach(term -> contextByCanonicalTerm.merge(
                            term.termId(),
                            term,
                            (current, candidate) -> Long.compareUnsigned(
                                    stableOrder(candidate.contextId(), seed),
                                    stableOrder(current.contextId(), seed)
                            ) < 0 ? candidate : current
                    ));
        }
        contextByCanonicalTerm.values().forEach(
                term -> unseenTerms.get(term.department()).add(term)
        );
        unseenTerms.replaceAll((department, terms) -> terms.stream()
                .sorted(Comparator.comparingLong(term -> stableOrder(term.contextId(), seed)))
                .toList());
        return unseenTerms;
    }

    private List<DepartmentSamplingCandidate> samplingCandidates(
            LearnerStudyPlan plan,
            Map<MedicalDepartment, List<MedicalTerm>> unseenTerms,
            Map<MedicalDepartment, DepartmentStudyHistory> history,
            LocalDate studyDate
    ) {
        return plan.departments().stream().map(selection -> {
            DepartmentStudyHistory departmentHistory = history.getOrDefault(
                    selection.department(),
                    DepartmentStudyHistory.empty()
            );
            int daysSinceLastSelected = departmentHistory.lastSelectedDate() == null
                    ? HISTORY_DAYS
                    : (int) Math.max(0, ChronoUnit.DAYS.between(departmentHistory.lastSelectedDate(), studyDate));
            return new DepartmentSamplingCandidate(
                    selection.department(),
                    selection.preferenceWeight().doubleValue(),
                    selection.primaryDepartment(),
                    departmentHistory.recentSelectionCount(),
                    daysSinceLastSelected,
                    unseenTerms.getOrDefault(selection.department(), List.of()).size()
            );
        }).toList();
    }

    private List<MedicalTerm> resolveAllocatedTerms(
            DepartmentSamplingResult allocation,
            Map<MedicalDepartment, List<MedicalTerm>> unseenTerms
    ) {
        Map<MedicalDepartment, Queue<MedicalTerm>> queues = new EnumMap<>(MedicalDepartment.class);
        unseenTerms.forEach((department, terms) -> queues.put(department, new ArrayDeque<>(terms)));
        List<MedicalTerm> allocatedTerms = new ArrayList<>(allocation.allocatedCount());
        for (MedicalDepartment department : allocation.departmentSequence()) {
            MedicalTerm term = queues.get(department).poll();
            if (term == null) {
                throw new IllegalStateException("Department allocation exceeded unseen term inventory");
            }
            allocatedTerms.add(term);
        }
        return allocatedTerms;
    }

    private List<StudySessionItem> buildSessionItems(
            String sessionId,
            List<MedicalTerm> dueTerms,
            List<MedicalTerm> newTerms
    ) {
        List<StudySessionItem> items = new ArrayList<>(dueTerms.size() + newTerms.size());
        int position = 0;
        for (MedicalTerm term : dueTerms) {
            items.add(StudySessionItem.pending(
                    sessionId,
                    position++,
                    term.termId(),
                    term.contextId(),
                    term.department(),
                    StudySessionItem.Source.REVIEW
            ));
        }
        for (MedicalTerm term : newTerms) {
            items.add(StudySessionItem.pending(
                    sessionId,
                    position++,
                    term.termId(),
                    term.contextId(),
                    term.department(),
                    StudySessionItem.Source.NEW
            ));
        }
        return items;
    }

    private StudySessionView toView(StudySession session) {
        int initialAfterPosition = initialAfterPosition(session);
        StudySessionRuntime.CardDelivery delivery = sessionRuntime.issueCards(
                session.learnerId(),
                session.sessionId(),
                initialAfterPosition,
                DEFAULT_CARD_PAGE_SIZE
        );
        StudySessionCardPage initialPage = toCardPage(delivery);
        StudySessionRuntime.SessionSnapshot snapshot = sessionRuntime.load(
                session.learnerId(),
                session.sessionId(),
                List.of()
        );
        return new StudySessionView(
                session.sessionId(),
                session.studyDate(),
                session.planVersion(),
                snapshot.sessionVersion(),
                snapshot.status(),
                session.dailyNewWordTarget(),
                session.dueReviewCount(),
                session.reviewItemCount(),
                session.newItemCount(),
                snapshot.completedItemCount(),
                initialPage.cards(),
                initialPage.pageSize(),
                initialPage.nextCardPosition(),
                initialPage.hasMore(),
                session.createdAt(),
                session.completedAt()
        );
    }

    private StudySessionCardPage toCardPage(StudySessionRuntime.CardDelivery delivery) {
        Map<Long, MedicalTerm> termsById = indexTermsByContextId(termRepository.findByIds(
                delivery.items().stream().map(StudySessionRuntime.ItemState::contextId).toList()
        ));
        List<StudySessionCardView> cards = delivery.items().stream()
                .map(item -> {
                    MedicalTerm term = termsById.get(item.contextId());
                    if (term == null) {
                        throw new EducationNotFoundException(
                                "Study session vocabulary context no longer exists: " + item.contextId()
                        );
                    }
                    return StudySessionCardView.from(item.toDomain(), term, messageLocalizer);
                })
                .toList();
        return new StudySessionCardPage(
                delivery.sessionId(),
                delivery.pageSize(),
                delivery.afterPosition(),
                delivery.nextPosition(),
                delivery.hasMore(),
                cards
        );
    }

    private int initialAfterPosition(StudySession session) {
        int firstPendingPosition = session.items().stream()
                .filter(item -> item.status() == StudySessionItem.Status.PENDING)
                .mapToInt(StudySessionItem::position)
                .min()
                .orElse(-1);
        if (firstPendingPosition >= 0) {
            return firstPendingPosition - 1;
        }
        return session.items().stream()
                .mapToInt(StudySessionItem::position)
                .max()
                .orElse(-1);
    }

    private void logSessionResolved(String event, Long learnerId, StudySessionView view) {
        log.info(
                "{} {} traceId={} learnerId={} sessionId={} studyDate={} sessionVersion={} status={} "
                        + "completedItemCount={} "
                        + "totalItemCount={} initialCardCount={} nextCardPosition={} hasMoreCards={}",
                MementoLogContext.LOG_TITLE,
                event,
                traceId(),
                learnerId,
                view.sessionId(),
                view.studyDate(),
                view.sessionVersion(),
                view.status(),
                view.completedItemCount(),
                view.reviewItemCount() + view.newItemCount(),
                view.cards().size(),
                view.nextCardPosition(),
                view.hasMoreCards()
        );
    }

    private String traceId() {
        return MementoLogContext.valueOrUnknown(MDC.get(MementoLogContext.MDC_TRACE_ID));
    }

    private Map<Long, MedicalTerm> indexTermsByContextId(List<MedicalTerm> terms) {
        Map<Long, MedicalTerm> termsById = new HashMap<>();
        for (MedicalTerm term : terms) {
            termsById.put(term.contextId(), term);
        }
        return termsById;
    }

    private Map<Long, MedicalTerm> indexTermsByCanonicalId(List<MedicalTerm> terms) {
        Map<Long, MedicalTerm> termsById = new HashMap<>();
        for (MedicalTerm term : terms) {
            termsById.putIfAbsent(term.termId(), term);
        }
        return termsById;
    }

    private long stableOrder(long termId, long seed) {
        long value = termId + seed + 0x9E3779B97F4A7C15L;
        value = (value ^ (value >>> 30)) * 0xBF58476D1CE4E5B9L;
        value = (value ^ (value >>> 27)) * 0x94D049BB133111EBL;
        return value ^ (value >>> 31);
    }
}
