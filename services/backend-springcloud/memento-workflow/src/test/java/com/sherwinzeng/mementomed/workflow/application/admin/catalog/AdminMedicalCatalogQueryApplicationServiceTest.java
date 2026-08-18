package com.sherwinzeng.mementomed.workflow.application.admin.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for Workflow validation and pagination of medical catalog administration queries.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class AdminMedicalCatalogQueryApplicationServiceTest {
    private final CapturingCatalogRepository repository = new CapturingCatalogRepository();
    private final AdminMedicalCatalogQueryApplicationService service =
            new AdminMedicalCatalogQueryApplicationService(repository);

    @Test
    void normalizesCanonicalTermFiltersBeforePersistence() {
        CatalogPage<MedicalTermCatalogItem> page = service.queryTerms(new MedicalTermCatalogQuery(
                2, 50, "  infarction  ", "  cardiovascular_medicine  ", true));

        assertThat(page.pageNumber()).isEqualTo(2);
        assertThat(repository.termQuery.keyword()).isEqualTo("infarction");
        assertThat(repository.termQuery.departmentCode()).isEqualTo("cardiovascular_medicine");
        assertThat(repository.termQuery.offset()).isEqualTo(50L);
    }

    @Test
    void rejectsPagesThatCouldBypassTheAdministrationLimit() {
        assertThatThrownBy(() -> service.queryDepartments(new MedicalDepartmentCatalogQuery(
                1, 101, "", null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("pageSize");
    }

    private static final class CapturingCatalogRepository implements MedicalCatalogReadRepository {
        private MedicalTermCatalogQuery termQuery;

        @Override
        public CatalogPage<MedicalTermCatalogItem> queryTerms(MedicalTermCatalogQuery query) {
            termQuery = query;
            return CatalogPage.of(List.of(), query.pageNumber(), query.pageSize(), 0);
        }

        @Override
        public Optional<MedicalTermCatalogDetail> findTermDetail(long termId) {
            return Optional.empty();
        }

        @Override
        public Optional<MedicalTermContextItem> findContext(long contextId) {
            return Optional.empty();
        }

        @Override
        public CatalogPage<MedicalDepartmentCatalogItem> queryDepartments(MedicalDepartmentCatalogQuery query) {
            return CatalogPage.of(List.of(), query.pageNumber(), query.pageSize(), 0);
        }

        @Override
        public Optional<MedicalDepartmentCatalogItem> findDepartment(String departmentCode) {
            return Optional.empty();
        }
    }
}
