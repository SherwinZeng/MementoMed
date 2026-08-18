package com.sherwinzeng.mementomed.education.domain.session;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;

/**
 * Repository contract for daily study sessions and allocation history.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface StudySessionRepository {
    Optional<StudySession> findByLearnerIdAndStudyDate(Long learnerId, LocalDate studyDate);

    Optional<StudySession> findBySessionIdAndLearnerId(String sessionId, Long learnerId);

    boolean existsBySessionIdAndLearnerId(String sessionId, Long learnerId);

    Optional<StudySession> findBySessionIdAndLearnerIdForUpdate(String sessionId, Long learnerId);

    List<StudySessionItem> findItemsAfterPosition(String sessionId, int afterPosition, int limit);

    Map<MedicalDepartment, DepartmentStudyHistory> findDepartmentHistory(
            Long learnerId,
            LocalDate sinceDate,
            LocalDate beforeDate
    );

    StudySession save(StudySession session);
}
