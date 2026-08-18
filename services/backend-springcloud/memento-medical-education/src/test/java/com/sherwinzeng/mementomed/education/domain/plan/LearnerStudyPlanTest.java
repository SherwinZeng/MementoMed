package com.sherwinzeng.mementomed.education.domain.plan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.education.domain.memory.MemoryAlgorithmCode;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;

class LearnerStudyPlanTest {
    private static final Instant CREATED_AT = Instant.parse("2026-08-17T06:00:00Z");

    @Test
    void versionsLongTermSettingChangesWithoutRecreatingThePlan() {
        LearnerStudyPlan plan = plan();

        plan.updateSettings(
                75,
                ZoneId.of("Asia/Shanghai"),
                List.of(new StudyPlanDepartment(
                        MedicalDepartment.NEUROLOGY,
                        BigDecimal.ONE,
                        true
                )),
                CREATED_AT.plusSeconds(1)
        );

        assertThat(plan.version()).isEqualTo(2);
        assertThat(plan.dailyNewWordTarget()).isEqualTo(75);
        assertThat(plan.departments()).extracting(StudyPlanDepartment::department)
                .containsExactly(MedicalDepartment.NEUROLOGY);
    }

    @Test
    void rejectsDailyTargetsOutsideTheFiveWordStep() {
        assertThatThrownBy(() -> plan().updateSettings(
                53,
                ZoneId.of("Asia/Shanghai"),
                plan().departments(),
                CREATED_AT.plusSeconds(1)
        )).isInstanceOf(IllegalArgumentException.class);
    }

    private LearnerStudyPlan plan() {
        return LearnerStudyPlan.create(
                1L,
                MemoryAlgorithmCode.FSRS,
                50,
                ZoneId.of("Asia/Shanghai"),
                List.of(new StudyPlanDepartment(
                        MedicalDepartment.CARDIOVASCULAR_MEDICINE,
                        BigDecimal.ONE,
                        true
                )),
                CREATED_AT
        );
    }
}
