package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.admin.catalog;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * MyBatis mapper for transactional administration changes to the medical catalog.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface MedicalCatalogMutationMapper {
    @Insert("""
            INSERT INTO edu_medical_term (english_term, normalized_english, enabled, deleted)
            VALUES (#{englishTerm}, #{normalizedEnglish}, #{enabled}, 0)
            """)
    @Options(useGeneratedKeys = true, keyProperty = "termId", keyColumn = "id")
    int insertTerm(MedicalTermMutationEntity entity);

    @Update("""
            UPDATE edu_medical_term
               SET english_term = #{englishTerm},
                   normalized_english = #{normalizedEnglish},
                   enabled = #{enabled}
             WHERE id = #{termId}
               AND deleted = 0
            """)
    int updateTerm(
            @Param("termId") long termId,
            @Param("englishTerm") String englishTerm,
            @Param("normalizedEnglish") String normalizedEnglish,
            @Param("enabled") boolean enabled
    );

    @Update("""
            UPDATE edu_medical_term
               SET enabled = 0
             WHERE id = #{termId}
               AND deleted = 0
            """)
    int deactivateTerm(@Param("termId") long termId);

    @Update("""
            UPDATE edu_medical_term
               SET enabled = 1
             WHERE id = #{termId}
               AND deleted = 0
            """)
    int activateTerm(@Param("termId") long termId);

    @Insert("""
            INSERT INTO edu_medical_term_speech_profile (
                term_id, speech_text, profile_source, revision, created_at, updated_at
            ) VALUES (
                #{termId}, #{speechText}, 'ADMIN_WORKFLOW', 1, CURRENT_TIMESTAMP(3), CURRENT_TIMESTAMP(3)
            )
            ON DUPLICATE KEY UPDATE
                revision = IF(speech_text = VALUES(speech_text), revision, revision + 1),
                speech_text = VALUES(speech_text),
                profile_source = 'ADMIN_WORKFLOW',
                updated_at = CURRENT_TIMESTAMP(3)
            """)
    int upsertSpeechProfile(@Param("termId") long termId, @Param("speechText") String speechText);

    @Delete("DELETE FROM edu_medical_term_speech_profile WHERE term_id = #{termId}")
    int deleteSpeechProfile(@Param("termId") long termId);

    @Insert("""
            INSERT INTO edu_medical_term_context (
                term_id, department_code, english_term, abbreviation, chinese_translation,
                chinese_definition, medical_system, term_type_code, differentiation,
                clinical_example, clinical_example_translation, key_points, clinical_tip,
                source_reference, pronunciation, difficulty_code, compound_term, enabled, deleted
            ) VALUES (
                #{termId}, #{departmentCode}, #{englishTerm}, #{abbreviation}, #{chineseTranslation},
                #{chineseDefinition}, #{medicalSystem}, #{termTypeCode}, #{differentiation},
                #{clinicalExample}, #{clinicalExampleTranslation}, #{keyPoints}, #{clinicalTip},
                #{sourceReference}, #{pronunciation}, #{difficultyCode}, #{compoundTerm}, #{enabled}, 0
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "contextId", keyColumn = "context_id")
    int insertContext(MedicalTermContextMutationEntity entity);

    @Update("""
            UPDATE edu_medical_term_context
               SET term_id = #{entity.termId},
                   department_code = #{entity.departmentCode},
                   english_term = #{entity.englishTerm},
                   abbreviation = #{entity.abbreviation},
                   chinese_translation = #{entity.chineseTranslation},
                   chinese_definition = #{entity.chineseDefinition},
                   medical_system = #{entity.medicalSystem},
                   term_type_code = #{entity.termTypeCode},
                   differentiation = #{entity.differentiation},
                   clinical_example = #{entity.clinicalExample},
                   clinical_example_translation = #{entity.clinicalExampleTranslation},
                   key_points = #{entity.keyPoints},
                   clinical_tip = #{entity.clinicalTip},
                   source_reference = #{entity.sourceReference},
                   pronunciation = #{entity.pronunciation},
                   difficulty_code = #{entity.difficultyCode},
                   compound_term = #{entity.compoundTerm},
                   enabled = #{entity.enabled}
             WHERE context_id = #{contextId}
               AND deleted = 0
            """)
    int updateContext(
            @Param("contextId") long contextId,
            @Param("entity") MedicalTermContextMutationEntity entity
    );

    @Update("""
            UPDATE edu_medical_term_context
               SET enabled = 0
             WHERE context_id = #{contextId}
               AND deleted = 0
            """)
    int deactivateContext(@Param("contextId") long contextId);

    @Update("""
            UPDATE edu_medical_term_context
               SET enabled = 1
             WHERE context_id = #{contextId}
               AND deleted = 0
            """)
    int activateContext(@Param("contextId") long contextId);

    @Insert("""
            INSERT INTO edu_medical_department (
                department_code, chinese_name, english_name, display_order, enabled
            ) VALUES (
                #{departmentCode}, #{chineseName}, #{englishName}, #{displayOrder}, #{enabled}
            )
            """)
    int insertDepartment(
            @Param("departmentCode") String departmentCode,
            @Param("chineseName") String chineseName,
            @Param("englishName") String englishName,
            @Param("displayOrder") int displayOrder,
            @Param("enabled") boolean enabled
    );

    @Update("""
            UPDATE edu_medical_department
               SET chinese_name = #{chineseName},
                   english_name = #{englishName},
                   display_order = #{displayOrder},
                   enabled = #{enabled}
             WHERE department_code = #{departmentCode}
            """)
    int updateDepartment(
            @Param("departmentCode") String departmentCode,
            @Param("chineseName") String chineseName,
            @Param("englishName") String englishName,
            @Param("displayOrder") int displayOrder,
            @Param("enabled") boolean enabled
    );

    @Update("""
            UPDATE edu_medical_department
               SET enabled = 0
             WHERE department_code = #{departmentCode}
            """)
    int deactivateDepartment(@Param("departmentCode") String departmentCode);

    @Update("""
            UPDATE edu_medical_department
               SET enabled = 1
             WHERE department_code = #{departmentCode}
            """)
    int activateDepartment(@Param("departmentCode") String departmentCode);
}
