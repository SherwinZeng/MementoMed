package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.admin.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.workflow.application.admin.catalog.CatalogPage;
import com.sherwinzeng.mementomed.workflow.application.admin.catalog.MedicalTermCatalogItem;
import com.sherwinzeng.mementomed.workflow.application.admin.catalog.MedicalTermCatalogDetail;
import com.sherwinzeng.mementomed.workflow.application.admin.catalog.MedicalTermCatalogQuery;

/**
 * Unit tests for batched medical catalog projection mapping without N+1 queries.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class MyBatisMedicalCatalogReadRepositoryTest {
    @Test
    void mapsAggregatedDepartmentMembershipsUsingCountAndPageQueriesOnly() {
        StubMedicalCatalogQueryMapper mapper = new StubMedicalCatalogQueryMapper();
        mapper.termCount = 101L;
        mapper.termPage = List.of(termRow());
        MyBatisMedicalCatalogReadRepository repository = new MyBatisMedicalCatalogReadRepository(mapper);

        CatalogPage<MedicalTermCatalogItem> page = repository.queryTerms(new MedicalTermCatalogQuery(
                2, 20, "infarction", "cardiovascular_medicine", true));

        assertThat(page.totalElements()).isEqualTo(101);
        assertThat(page.totalPages()).isEqualTo(6);
        assertThat(page.items()).singleElement().satisfies(item -> {
            assertThat(item.departmentCodes()).containsExactly(
                    "cardiovascular_medicine", "emergency_medicine");
            assertThat(item.speechText()).isEqualTo("myocardial infarction");
        });
        assertThat(mapper.termCountQueries).isEqualTo(1);
        assertThat(mapper.termPageQueries).isEqualTo(1);
        assertThat(mapper.detailQueries).isZero();
    }

    @Test
    void loadsCompleteTermDetailWithOneCanonicalAndOneContextQuery() {
        StubMedicalCatalogQueryMapper mapper = new StubMedicalCatalogQueryMapper();
        mapper.detailRow = detailRow();
        mapper.contextRows = List.of(contextRow());
        MyBatisMedicalCatalogReadRepository repository = new MyBatisMedicalCatalogReadRepository(mapper);

        MedicalTermCatalogDetail detail = repository.findTermDetail(1001L).orElseThrow();

        assertThat(detail.speechProfileSource()).isEqualTo("ADMIN_WORKFLOW");
        assertThat(detail.departmentCodes()).containsExactly("cardiovascular_medicine");
        assertThat(detail.contexts()).singleElement().satisfies(context -> {
            assertThat(context.chineseTranslation()).isEqualTo("心肌梗死");
            assertThat(context.clinicalExampleTranslation()).isEqualTo("心电图提示急性心肌梗死。");
            assertThat(context.pronunciation()).isEqualTo("/ˌmaɪoʊˈkɑːrdiəl ɪnˈfɑːrkʃən/");
        });
        assertThat(mapper.detailQueries).isEqualTo(1);
        assertThat(mapper.contextQueries).isEqualTo(1);
        assertThat(mapper.termPageQueries).isZero();
    }

    private MedicalTermCatalogRow termRow() {
        MedicalTermCatalogRow row = new MedicalTermCatalogRow();
        row.setTermId(1001L);
        row.setEnglishTerm("myocardial infarction");
        row.setNormalizedEnglish("myocardial infarction");
        row.setSpeechText("myocardial infarction");
        row.setEnabled(true);
        row.setContextCount(2);
        row.setDepartmentCount(2);
        row.setDepartmentCodes("cardiovascular_medicine,emergency_medicine");
        row.setCreatedAt(LocalDateTime.parse("2026-08-18T10:00:00"));
        row.setUpdatedAt(LocalDateTime.parse("2026-08-18T11:00:00"));
        return row;
    }

    private MedicalTermDetailRow detailRow() {
        MedicalTermDetailRow row = new MedicalTermDetailRow();
        row.setTermId(1001L);
        row.setEnglishTerm("myocardial infarction");
        row.setNormalizedEnglish("myocardial infarction");
        row.setEnabled(true);
        row.setDeleted(false);
        row.setSpeechText("myocardial infarction");
        row.setSpeechProfileSource("ADMIN_WORKFLOW");
        row.setSpeechProfileRevision(2L);
        row.setSpeechProfileCreatedAt(LocalDateTime.parse("2026-08-18T09:00:00"));
        row.setSpeechProfileUpdatedAt(LocalDateTime.parse("2026-08-18T11:00:00"));
        row.setCreatedAt(LocalDateTime.parse("2026-08-18T08:00:00"));
        row.setUpdatedAt(LocalDateTime.parse("2026-08-18T11:00:00"));
        return row;
    }

    private MedicalTermContextRow contextRow() {
        MedicalTermContextRow row = new MedicalTermContextRow();
        row.setContextId(2001L);
        row.setTermId(1001L);
        row.setDepartmentCode("cardiovascular_medicine");
        row.setDepartmentChineseName("心血管内科");
        row.setDepartmentEnglishName("Cardiovascular Medicine");
        row.setEnglishTerm("myocardial infarction");
        row.setAbbreviation("MI");
        row.setChineseTranslation("心肌梗死");
        row.setChineseDefinition("冠状动脉供血中断导致的心肌坏死。");
        row.setMedicalSystem("循环系统");
        row.setTermTypeCode("DIAGNOSIS");
        row.setDifferentiation("需与心绞痛进行临床鉴别。");
        row.setClinicalExample("The ECG indicated an acute myocardial infarction.");
        row.setClinicalExampleTranslation("心电图提示急性心肌梗死。");
        row.setKeyPoints("Urgent reperfusion assessment is required.");
        row.setClinicalTip("Assess symptom onset before selecting reperfusion strategy.");
        row.setSourceReference("Curated clinical terminology");
        row.setPronunciation("/ˌmaɪoʊˈkɑːrdiəl ɪnˈfɑːrkʃən/");
        row.setDifficultyCode("clinical");
        row.setCompoundTerm(true);
        row.setEnabled(true);
        row.setDeleted(false);
        row.setCreatedAt(LocalDateTime.parse("2026-08-18T08:00:00"));
        row.setUpdatedAt(LocalDateTime.parse("2026-08-18T11:00:00"));
        return row;
    }

    private static final class StubMedicalCatalogQueryMapper implements MedicalCatalogQueryMapper {
        private long termCount;
        private List<MedicalTermCatalogRow> termPage = List.of();
        private MedicalTermDetailRow detailRow;
        private List<MedicalTermContextRow> contextRows = List.of();
        private int termCountQueries;
        private int termPageQueries;
        private int detailQueries;
        private int contextQueries;

        @Override
        public long countTerms(String keyword, String departmentCode, Boolean enabled) {
            termCountQueries++;
            return termCount;
        }

        @Override
        public List<MedicalTermCatalogRow> selectTermPage(
                String keyword,
                String departmentCode,
                Boolean enabled,
                long offset,
                int limit
        ) {
            termPageQueries++;
            return termPage;
        }

        @Override
        public MedicalTermDetailRow selectTermDetail(long termId) {
            detailQueries++;
            return detailRow;
        }

        @Override
        public List<MedicalTermContextRow> selectTermContexts(long termId) {
            contextQueries++;
            return contextRows;
        }

        @Override
        public MedicalTermContextRow selectContext(long contextId) {
            return null;
        }

        @Override
        public long countDepartments(String keyword, Boolean enabled) {
            return 0;
        }

        @Override
        public List<MedicalDepartmentCatalogRow> selectDepartmentPage(
                String keyword,
                Boolean enabled,
                long offset,
                int limit
        ) {
            return List.of();
        }

        @Override
        public MedicalDepartmentCatalogRow selectDepartment(String departmentCode) {
            return null;
        }
    }
}
