package com.sherwinzeng.mementomed.workflow.application.admin.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.sherwinzeng.mementomed.workflow.domain.catalog.CanonicalMedicalTermDefinition;
import com.sherwinzeng.mementomed.workflow.domain.catalog.MedicalDepartmentDefinition;
import com.sherwinzeng.mementomed.workflow.domain.catalog.MedicalTermContextDefinition;

/**
 * Unit tests for administration mutations over the canonical medical catalog.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
class AdminMedicalCatalogMutationApplicationServiceTest {
    private final CapturingWriteRepository writeRepository = new CapturingWriteRepository();
    private final AdminMedicalCatalogMutationApplicationService service =
            new AdminMedicalCatalogMutationApplicationService(writeRepository, new EmptyReadRepository());

    @Test
    void deactivatesCanonicalTermThroughStatusMutationWithoutPhysicalDeletion() {
        writeRepository.deactivateResult = true;

        service.deactivateTerm(42L);

        assertThat(writeRepository.deactivatedTermId).isEqualTo(42L);
    }

    @Test
    void reportsMissingCanonicalTermWhenStatusMutationAffectsNoRow() {
        assertThatThrownBy(() -> service.deactivateTerm(42L))
                .isInstanceOf(MedicalCatalogItemNotFoundException.class)
                .hasMessageContaining("42");
    }

    @Test
    void reactivatesCanonicalTermThroughDedicatedStatusMutation() {
        writeRepository.activateResult = true;

        service.activateTerm(42L);

        assertThat(writeRepository.activatedTermId).isEqualTo(42L);
    }

    private static final class CapturingWriteRepository implements MedicalCatalogWriteRepository {
        private boolean deactivateResult;
        private boolean activateResult;
        private Long deactivatedTermId;
        private Long activatedTermId;

        @Override
        public long createTerm(CanonicalMedicalTermDefinition definition) {
            throw unsupported();
        }

        @Override
        public boolean updateTerm(long termId, CanonicalMedicalTermDefinition definition) {
            throw unsupported();
        }

        @Override
        public boolean deactivateTerm(long termId) {
            deactivatedTermId = termId;
            return deactivateResult;
        }

        @Override
        public boolean activateTerm(long termId) {
            activatedTermId = termId;
            return activateResult;
        }

        @Override
        public long createContext(MedicalTermContextDefinition definition) {
            throw unsupported();
        }

        @Override
        public boolean updateContext(long contextId, MedicalTermContextDefinition definition) {
            throw unsupported();
        }

        @Override
        public boolean deactivateContext(long contextId) {
            throw unsupported();
        }

        @Override
        public boolean activateContext(long contextId) {
            throw unsupported();
        }

        @Override
        public void createDepartment(MedicalDepartmentDefinition definition) {
            throw unsupported();
        }

        @Override
        public boolean updateDepartment(String departmentCode, MedicalDepartmentDefinition definition) {
            throw unsupported();
        }

        @Override
        public boolean deactivateDepartment(String departmentCode) {
            throw unsupported();
        }

        @Override
        public boolean activateDepartment(String departmentCode) {
            throw unsupported();
        }

        private UnsupportedOperationException unsupported() {
            return new UnsupportedOperationException("Mutation is outside this test scenario");
        }
    }

    private static final class EmptyReadRepository implements MedicalCatalogReadRepository {
        @Override
        public CatalogPage<MedicalTermCatalogItem> queryTerms(MedicalTermCatalogQuery query) {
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
        public CatalogPage<MedicalDepartmentCatalogItem> queryDepartments(
                MedicalDepartmentCatalogQuery query
        ) {
            return CatalogPage.of(List.of(), query.pageNumber(), query.pageSize(), 0);
        }

        @Override
        public Optional<MedicalDepartmentCatalogItem> findDepartment(String departmentCode) {
            return Optional.empty();
        }
    }
}
