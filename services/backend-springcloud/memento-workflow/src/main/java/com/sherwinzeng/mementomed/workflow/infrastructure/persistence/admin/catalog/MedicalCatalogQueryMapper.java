package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.admin.catalog;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * MyBatis mapper for paginated administration projections over the medical catalog.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface MedicalCatalogQueryMapper {
    /**
     * Counts canonical medical terms matching administration filters.
     *
     * @param keyword optional English term filter
     * @param departmentCode optional department membership filter
     * @param enabled optional canonical term status filter
     * @return matching canonical term count
     */
    @Select("""
            <script>
            SELECT COUNT(*)
              FROM edu_medical_term t
             WHERE t.deleted = 0
            <if test="keyword != null and keyword != ''">
               AND (t.english_term LIKE CONCAT('%', #{keyword}, '%')
                    OR t.normalized_english LIKE CONCAT('%', #{keyword}, '%')
                    OR EXISTS (
                        SELECT 1
                          FROM edu_medical_term_speech_profile filter_speech
                         WHERE filter_speech.term_id = t.id
                           AND filter_speech.speech_text LIKE CONCAT('%', #{keyword}, '%')
                    ))
            </if>
            <if test="enabled != null">
               AND t.enabled = #{enabled}
            </if>
            <if test="departmentCode != null and departmentCode != ''">
               AND EXISTS (
                    SELECT 1
                      FROM edu_medical_term_context filter_context
                     WHERE filter_context.term_id = t.id
                       AND filter_context.department_code = #{departmentCode}
                       AND filter_context.deleted = 0
               )
            </if>
            </script>
            """)
    long countTerms(
            @Param("keyword") String keyword,
            @Param("departmentCode") String departmentCode,
            @Param("enabled") Boolean enabled
    );

    /**
     * Selects a stable page of canonical terms with aggregated department memberships.
     *
     * @param keyword optional English term filter
     * @param departmentCode optional department membership filter
     * @param enabled optional canonical term status filter
     * @param offset zero-based row offset
     * @param limit maximum rows returned
     * @return canonical term rows
     */
    @Select("""
            <script>
            SELECT t.id AS term_id,
                   t.english_term,
                   t.normalized_english,
                   COALESCE(NULLIF(speech.speech_text, ''), t.english_term) AS speech_text,
                   t.enabled,
                   COUNT(context.context_id) AS context_count,
                   COUNT(DISTINCT context.department_code) AS department_count,
                   GROUP_CONCAT(DISTINCT context.department_code
                                ORDER BY context.department_code SEPARATOR ',') AS department_codes,
                   t.created_at,
                   t.updated_at
              FROM edu_medical_term t
              LEFT JOIN edu_medical_term_speech_profile speech
                ON speech.term_id = t.id
              LEFT JOIN edu_medical_term_context context
                ON context.term_id = t.id
               AND context.deleted = 0
             WHERE t.deleted = 0
            <if test="keyword != null and keyword != ''">
               AND (t.english_term LIKE CONCAT('%', #{keyword}, '%')
                    OR t.normalized_english LIKE CONCAT('%', #{keyword}, '%')
                    OR speech.speech_text LIKE CONCAT('%', #{keyword}, '%'))
            </if>
            <if test="enabled != null">
               AND t.enabled = #{enabled}
            </if>
            <if test="departmentCode != null and departmentCode != ''">
               AND EXISTS (
                    SELECT 1
                      FROM edu_medical_term_context filter_context
                     WHERE filter_context.term_id = t.id
                       AND filter_context.department_code = #{departmentCode}
                       AND filter_context.deleted = 0
               )
            </if>
             GROUP BY t.id,
                      t.english_term,
                      t.normalized_english,
                      speech.speech_text,
                      t.enabled,
                      t.created_at,
                      t.updated_at
             ORDER BY t.id ASC
             LIMIT #{limit} OFFSET #{offset}
            </script>
            """)
    List<MedicalTermCatalogRow> selectTermPage(
            @Param("keyword") String keyword,
            @Param("departmentCode") String departmentCode,
            @Param("enabled") Boolean enabled,
            @Param("offset") long offset,
            @Param("limit") int limit
    );

    /**
     * Selects every canonical and speech-profile field required by the administration detail view.
     *
     * @param termId canonical medical term identifier
     * @return canonical term detail row, or {@code null} when absent
     */
    @Select("""
            SELECT term.id AS term_id,
                   term.english_term,
                   term.normalized_english,
                   term.enabled,
                   term.deleted,
                   COALESCE(NULLIF(speech.speech_text, ''), term.english_term) AS speech_text,
                   speech.profile_source AS speech_profile_source,
                   speech.revision AS speech_profile_revision,
                   speech.created_at AS speech_profile_created_at,
                   speech.updated_at AS speech_profile_updated_at,
                   term.created_at,
                   term.updated_at
              FROM edu_medical_term term
              LEFT JOIN edu_medical_term_speech_profile speech
                ON speech.term_id = term.id
             WHERE term.id = #{termId}
               AND term.deleted = 0
            """)
    MedicalTermDetailRow selectTermDetail(@Param("termId") long termId);

    /**
     * Selects every persisted field for the active department contexts of one canonical term.
     *
     * @param termId canonical medical term identifier
     * @return stable clinical context rows
     */
    @Select("""
            SELECT context.context_id,
                   context.term_id,
                   context.department_code,
                   department.chinese_name AS department_chinese_name,
                   department.english_name AS department_english_name,
                   context.english_term,
                   context.abbreviation,
                   context.chinese_translation,
                   context.chinese_definition,
                   context.medical_system,
                   context.term_type_code,
                   context.differentiation,
                   context.clinical_example,
                   context.clinical_example_translation,
                   context.key_points,
                   context.clinical_tip,
                   context.source_reference,
                   context.pronunciation,
                   context.difficulty_code,
                   context.compound_term,
                   context.enabled,
                   context.deleted,
                   context.created_at,
                   context.updated_at
              FROM edu_medical_term_context context
              JOIN edu_medical_department department
                ON department.department_code = context.department_code
             WHERE context.term_id = #{termId}
               AND context.deleted = 0
             ORDER BY department.display_order ASC, context.context_id ASC
            """)
    List<MedicalTermContextRow> selectTermContexts(@Param("termId") long termId);

    /**
     * Selects one persisted clinical context for post-mutation responses.
     *
     * @param contextId clinical context identifier
     * @return context row, or {@code null} when absent
     */
    @Select("""
            SELECT context.context_id,
                   context.term_id,
                   context.department_code,
                   department.chinese_name AS department_chinese_name,
                   department.english_name AS department_english_name,
                   context.english_term,
                   context.abbreviation,
                   context.chinese_translation,
                   context.chinese_definition,
                   context.medical_system,
                   context.term_type_code,
                   context.differentiation,
                   context.clinical_example,
                   context.clinical_example_translation,
                   context.key_points,
                   context.clinical_tip,
                   context.source_reference,
                   context.pronunciation,
                   context.difficulty_code,
                   context.compound_term,
                   context.enabled,
                   context.deleted,
                   context.created_at,
                   context.updated_at
              FROM edu_medical_term_context context
              JOIN edu_medical_department department
                ON department.department_code = context.department_code
             WHERE context.context_id = #{contextId}
               AND context.deleted = 0
            """)
    MedicalTermContextRow selectContext(@Param("contextId") long contextId);

    /**
     * Counts medical departments matching administration filters.
     *
     * @param keyword optional localized or English department filter
     * @param enabled optional department status filter
     * @return matching department count
     */
    @Select("""
            <script>
            SELECT COUNT(*)
              FROM edu_medical_department department
             WHERE 1 = 1
            <if test="keyword != null and keyword != ''">
               AND (department.department_code LIKE CONCAT('%', #{keyword}, '%')
                    OR department.chinese_name LIKE CONCAT('%', #{keyword}, '%')
                    OR department.english_name LIKE CONCAT('%', #{keyword}, '%'))
            </if>
            <if test="enabled != null">
               AND department.enabled = #{enabled}
            </if>
            </script>
            """)
    long countDepartments(
            @Param("keyword") String keyword,
            @Param("enabled") Boolean enabled
    );

    /**
     * Selects a stable page of departments and counts their non-deleted catalog contexts.
     *
     * @param keyword optional localized or English department filter
     * @param enabled optional department status filter
     * @param offset zero-based row offset
     * @param limit maximum rows returned
     * @return medical department rows
     */
    @Select("""
            <script>
            SELECT department.department_code,
                   department.chinese_name,
                   department.english_name,
                   department.display_order,
                   department.enabled,
                   COUNT(DISTINCT term.id) AS canonical_term_count,
                   COUNT(term.id) AS context_count,
                   department.created_at,
                   department.updated_at
              FROM edu_medical_department department
              LEFT JOIN edu_medical_term_context context
                ON context.department_code = department.department_code
               AND context.deleted = 0
              LEFT JOIN edu_medical_term term
                ON term.id = context.term_id
               AND term.deleted = 0
             WHERE 1 = 1
            <if test="keyword != null and keyword != ''">
               AND (department.department_code LIKE CONCAT('%', #{keyword}, '%')
                    OR department.chinese_name LIKE CONCAT('%', #{keyword}, '%')
                    OR department.english_name LIKE CONCAT('%', #{keyword}, '%'))
            </if>
            <if test="enabled != null">
               AND department.enabled = #{enabled}
            </if>
             GROUP BY department.department_code,
                      department.chinese_name,
                      department.english_name,
                      department.display_order,
                      department.enabled,
                      department.created_at,
                      department.updated_at
             ORDER BY department.display_order ASC, department.department_code ASC
             LIMIT #{limit} OFFSET #{offset}
            </script>
            """)
    List<MedicalDepartmentCatalogRow> selectDepartmentPage(
            @Param("keyword") String keyword,
            @Param("enabled") Boolean enabled,
            @Param("offset") long offset,
            @Param("limit") int limit
    );

    /**
     * Selects one medical department and its vocabulary totals.
     *
     * @param departmentCode stable department code
     * @return department row, or {@code null} when absent
     */
    @Select("""
            SELECT department.department_code,
                   department.chinese_name,
                   department.english_name,
                   department.display_order,
                   department.enabled,
                   COUNT(DISTINCT term.id) AS canonical_term_count,
                   COUNT(term.id) AS context_count,
                   department.created_at,
                   department.updated_at
              FROM edu_medical_department department
              LEFT JOIN edu_medical_term_context context
                ON context.department_code = department.department_code
               AND context.deleted = 0
              LEFT JOIN edu_medical_term term
                ON term.id = context.term_id
               AND term.deleted = 0
             WHERE department.department_code = #{departmentCode}
             GROUP BY department.department_code,
                      department.chinese_name,
                      department.english_name,
                      department.display_order,
                      department.enabled,
                      department.created_at,
                      department.updated_at
            """)
    MedicalDepartmentCatalogRow selectDepartment(@Param("departmentCode") String departmentCode);
}
