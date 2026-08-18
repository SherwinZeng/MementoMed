package com.sherwinzeng.mementomed.admin.interfaces.rest.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.admin.application.catalog.AdminCatalogPage;
import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalCatalogApplicationService;
import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalCatalogGateway;
import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalDepartmentCommand;
import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalDepartmentView;
import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalTermCommand;
import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalTermContextCommand;
import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalTermContextView;
import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalTermDetailView;
import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalTermView;
import com.sherwinzeng.mementomed.common.interfaces.rest.ApiResponse;

/**
 * Unit tests for administration medical catalog REST mapping and pagination.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class AdminMedicalCatalogControllerTest {
    private final StubCatalogGateway gateway = new StubCatalogGateway();
    private final AdminMedicalCatalogController controller = new AdminMedicalCatalogController(
            new AdminMedicalCatalogApplicationService(gateway));

    @Test
    void returnsCanonicalTermPageWithoutDepartmentDuplication() {
        ApiResponse<AdminMedicalTermPageResponse> response = controller.terms(
                2, 20, "infarction", "cardiovascular_medicine", true);

        assertThat(response.code()).isEqualTo("SUCCESS");
        assertThat(response.data().pageNumber()).isEqualTo(2);
        assertThat(response.data().totalElements()).isEqualTo(6088);
        assertThat(response.data().items()).singleElement().satisfies(item -> {
            assertThat(item.termId()).isEqualTo(1001L);
            assertThat(item.englishTerm()).isEqualTo("myocardial infarction");
            assertThat(item.departmentCodes()).containsExactly(
                    "cardiovascular_medicine", "emergency_medicine");
            assertThat(item.departmentCount()).isEqualTo(2);
        });
        assertThat(gateway.termDepartmentCode).isEqualTo("cardiovascular_medicine");
    }

    @Test
    void returnsDepartmentPageWithCatalogTotals() {
        ApiResponse<AdminMedicalDepartmentPageResponse> response = controller.departments(
                1, 10, "cardio", true);

        assertThat(response.data().pageSize()).isEqualTo(10);
        assertThat(response.data().totalElements()).isEqualTo(34);
        assertThat(response.data().items()).singleElement().satisfies(item -> {
            assertThat(item.departmentCode()).isEqualTo("cardiovascular_medicine");
            assertThat(item.canonicalTermCount()).isEqualTo(300);
            assertThat(item.contextCount()).isEqualTo(300);
        });
    }

    @Test
    void returnsEveryCanonicalAndClinicalContextDetailField() {
        ApiResponse<AdminMedicalTermDetailResponse> response = controller.termDetail(1001L);

        assertThat(response.data().termId()).isEqualTo(1001L);
        assertThat(response.data().speechProfileSource()).isEqualTo("ADMIN_WORKFLOW");
        assertThat(response.data().contexts()).singleElement().satisfies(context -> {
            assertThat(context.departmentChineseName()).isEqualTo("心血管内科");
            assertThat(context.chineseDefinition()).isEqualTo("冠状动脉供血中断导致的心肌坏死。");
            assertThat(context.clinicalExampleTranslation()).isEqualTo("心电图提示急性心肌梗死。");
        });
    }

    private static final class StubCatalogGateway implements AdminMedicalCatalogGateway {
        private String termDepartmentCode;

        @Override
        public AdminCatalogPage<AdminMedicalTermView> queryTerms(
                int pageNumber,
                int pageSize,
                String keyword,
                String departmentCode,
                Boolean enabled
        ) {
            termDepartmentCode = departmentCode;
            return new AdminCatalogPage<>(List.of(new AdminMedicalTermView(
                    1001L,
                    "myocardial infarction",
                    "myocardial infarction",
                    "myocardial infarction",
                    true,
                    2,
                    2,
                    List.of("cardiovascular_medicine", "emergency_medicine"),
                    LocalDateTime.parse("2026-08-18T10:00:00"),
                    LocalDateTime.parse("2026-08-18T11:00:00"))),
                    pageNumber,
                    pageSize,
                    6088,
                    305);
        }

        @Override
        public Optional<AdminMedicalTermDetailView> findTermDetail(long termId) {
            AdminMedicalTermContextView context = new AdminMedicalTermContextView(
                    2001L,
                    termId,
                    "cardiovascular_medicine",
                    "心血管内科",
                    "Cardiovascular Medicine",
                    "myocardial infarction",
                    "MI",
                    "心肌梗死",
                    "冠状动脉供血中断导致的心肌坏死。",
                    "循环系统",
                    "DIAGNOSIS",
                    "需与心绞痛进行临床鉴别。",
                    "The ECG indicated an acute myocardial infarction.",
                    "心电图提示急性心肌梗死。",
                    "Urgent reperfusion assessment is required.",
                    "Assess symptom onset before selecting reperfusion strategy.",
                    "Curated clinical terminology",
                    "/ˌmaɪoʊˈkɑːrdiəl ɪnˈfɑːrkʃən/",
                    "clinical",
                    true,
                    true,
                    false,
                    LocalDateTime.parse("2026-08-18T10:00:00"),
                    LocalDateTime.parse("2026-08-18T11:00:00"));
            return Optional.of(new AdminMedicalTermDetailView(
                    termId,
                    "myocardial infarction",
                    "myocardial infarction",
                    true,
                    false,
                    "myocardial infarction",
                    "ADMIN_WORKFLOW",
                    1L,
                    LocalDateTime.parse("2026-08-18T10:00:00"),
                    LocalDateTime.parse("2026-08-18T11:00:00"),
                    1,
                    1,
                    List.of("cardiovascular_medicine"),
                    List.of(context),
                    LocalDateTime.parse("2026-08-18T10:00:00"),
                    LocalDateTime.parse("2026-08-18T11:00:00")));
        }

        @Override
        public AdminCatalogPage<AdminMedicalDepartmentView> queryDepartments(
                int pageNumber,
                int pageSize,
                String keyword,
                Boolean enabled
        ) {
            return new AdminCatalogPage<>(List.of(new AdminMedicalDepartmentView(
                    "cardiovascular_medicine",
                    "心血管内科",
                    "Cardiovascular Medicine",
                    1,
                    true,
                    300,
                    300,
                    LocalDateTime.parse("2026-08-18T10:00:00"),
                    LocalDateTime.parse("2026-08-18T11:00:00"))),
                    pageNumber,
                    pageSize,
                    34,
                    4);
        }

        @Override
        public AdminMedicalTermDetailView createTerm(AdminMedicalTermCommand command) {
            throw new UnsupportedOperationException("Mutation is outside this query mapping test");
        }

        @Override
        public AdminMedicalTermDetailView updateTerm(long termId, AdminMedicalTermCommand command) {
            throw new UnsupportedOperationException("Mutation is outside this query mapping test");
        }

        @Override
        public void deactivateTerm(long termId) {
            throw new UnsupportedOperationException("Mutation is outside this query mapping test");
        }

        @Override
        public void activateTerm(long termId) {
            throw new UnsupportedOperationException("Mutation is outside this query mapping test");
        }

        @Override
        public AdminMedicalTermContextView createContext(AdminMedicalTermContextCommand command) {
            throw new UnsupportedOperationException("Mutation is outside this query mapping test");
        }

        @Override
        public AdminMedicalTermContextView updateContext(
                long contextId,
                AdminMedicalTermContextCommand command
        ) {
            throw new UnsupportedOperationException("Mutation is outside this query mapping test");
        }

        @Override
        public void deactivateContext(long contextId) {
            throw new UnsupportedOperationException("Mutation is outside this query mapping test");
        }

        @Override
        public void activateContext(long contextId) {
            throw new UnsupportedOperationException("Mutation is outside this query mapping test");
        }

        @Override
        public AdminMedicalDepartmentView createDepartment(AdminMedicalDepartmentCommand command) {
            throw new UnsupportedOperationException("Mutation is outside this query mapping test");
        }

        @Override
        public AdminMedicalDepartmentView updateDepartment(
                String departmentCode,
                AdminMedicalDepartmentCommand command
        ) {
            throw new UnsupportedOperationException("Mutation is outside this query mapping test");
        }

        @Override
        public void deactivateDepartment(String departmentCode) {
            throw new UnsupportedOperationException("Mutation is outside this query mapping test");
        }

        @Override
        public void activateDepartment(String departmentCode) {
            throw new UnsupportedOperationException("Mutation is outside this query mapping test");
        }
    }
}
