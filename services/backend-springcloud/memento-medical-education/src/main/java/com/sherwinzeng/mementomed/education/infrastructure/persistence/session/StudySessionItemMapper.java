package com.sherwinzeng.mementomed.education.infrastructure.persistence.session;

import java.time.LocalDate;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * MyBatis-Plus mapper for study-session items and allocation-history queries.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface StudySessionItemMapper extends BaseMapper<StudySessionItemEntity> {
    @Select("""
            SELECT i.department_code AS departmentCode,
                   COUNT(*) AS recentSelectionCount,
                   MAX(s.study_date) AS lastSelectedDate
              FROM edu_study_session_item i
              JOIN edu_study_session s ON s.session_id = i.session_id
             WHERE s.learner_id = #{learnerId}
               AND i.item_source = 'NEW'
               AND s.study_date >= #{sinceDate}
               AND s.study_date < #{beforeDate}
             GROUP BY i.department_code
            """)
    List<DepartmentStudyHistoryRow> selectDepartmentHistory(
            @Param("learnerId") Long learnerId,
            @Param("sinceDate") LocalDate sinceDate,
            @Param("beforeDate") LocalDate beforeDate
    );
}
