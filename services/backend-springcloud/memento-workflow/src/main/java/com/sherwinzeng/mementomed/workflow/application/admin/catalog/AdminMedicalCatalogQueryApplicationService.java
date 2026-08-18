package com.sherwinzeng.mementomed.workflow.application.admin.catalog;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sherwinzeng.mementomed.common.logging.MementoLogContext;
import com.sherwinzeng.mementomed.workflow.application.datasource.WorkflowDataSource;

/**
 * Coordinates administration queries over canonical terminology owned by Medical Education.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Service
@WorkflowDataSource("medicalEducation")
@Transactional(readOnly = true)
public class AdminMedicalCatalogQueryApplicationService {
    private static final int MAX_PAGE_SIZE = 100;
    private static final int MAX_KEYWORD_LENGTH = 255;
    private static final int MAX_DEPARTMENT_CODE_LENGTH = 64;

    private final MedicalCatalogReadRepository catalogReadRepository;

    @Autowired
    public AdminMedicalCatalogQueryApplicationService(MedicalCatalogReadRepository catalogReadRepository) {
        this.catalogReadRepository = Objects.requireNonNull(
                catalogReadRepository, "catalogReadRepository must not be null");
    }

    /**
     * Returns canonical medical terms while preserving global term deduplication.
     *
     * @param query untrusted internal query
     * @return one validated page
     */
    public CatalogPage<MedicalTermCatalogItem> queryTerms(MedicalTermCatalogQuery query) {
        MedicalTermCatalogQuery validated = validate(query);
        long startedAt = System.nanoTime();
        CatalogPage<MedicalTermCatalogItem> page = catalogReadRepository.queryTerms(validated);
        log.info("{} Queried canonical medical term administration page. pageNumber={}, pageSize={}, "
                        + "keywordPresent={}, departmentCode={}, enabled={}, returned={}, totalElements={}, durationMs={}",
                MementoLogContext.LOG_TITLE,
                validated.pageNumber(),
                validated.pageSize(),
                !validated.keyword().isEmpty(),
                validated.departmentCode(),
                validated.enabled(),
                page.items().size(),
                page.totalElements(),
                elapsedMillis(startedAt));
        return page;
    }

    /**
     * Returns the complete persisted medical terminology detail for one canonical identifier.
     *
     * @param termId canonical medical term identifier
     * @return detail when the term exists
     */
    public Optional<MedicalTermCatalogDetail> findTermDetail(Long termId) {
        if (termId == null || termId <= 0) {
            throw new IllegalArgumentException("termId must be a positive identifier");
        }
        long startedAt = System.nanoTime();
        Optional<MedicalTermCatalogDetail> detail = catalogReadRepository.findTermDetail(termId);
        log.info("{} Queried canonical medical term detail. termId={}, found={}, contextCount={}, durationMs={}",
                MementoLogContext.LOG_TITLE,
                termId,
                detail.isPresent(),
                detail.map(MedicalTermCatalogDetail::contextCount).orElse(0),
                elapsedMillis(startedAt));
        return detail;
    }

    /**
     * Returns medical departments and aggregate catalog totals.
     *
     * @param query untrusted internal query
     * @return one validated page
     */
    public CatalogPage<MedicalDepartmentCatalogItem> queryDepartments(MedicalDepartmentCatalogQuery query) {
        MedicalDepartmentCatalogQuery validated = validate(query);
        long startedAt = System.nanoTime();
        CatalogPage<MedicalDepartmentCatalogItem> page = catalogReadRepository.queryDepartments(validated);
        log.info("{} Queried medical department administration page. pageNumber={}, pageSize={}, "
                        + "keywordPresent={}, enabled={}, returned={}, totalElements={}, durationMs={}",
                MementoLogContext.LOG_TITLE,
                validated.pageNumber(),
                validated.pageSize(),
                !validated.keyword().isEmpty(),
                validated.enabled(),
                page.items().size(),
                page.totalElements(),
                elapsedMillis(startedAt));
        return page;
    }

    private MedicalTermCatalogQuery validate(MedicalTermCatalogQuery query) {
        Objects.requireNonNull(query, "query must not be null");
        validatePage(query.pageNumber(), query.pageSize());
        return new MedicalTermCatalogQuery(
                query.pageNumber(),
                query.pageSize(),
                normalize(query.keyword(), MAX_KEYWORD_LENGTH, "keyword"),
                normalize(query.departmentCode(), MAX_DEPARTMENT_CODE_LENGTH, "departmentCode"),
                query.enabled());
    }

    private MedicalDepartmentCatalogQuery validate(MedicalDepartmentCatalogQuery query) {
        Objects.requireNonNull(query, "query must not be null");
        validatePage(query.pageNumber(), query.pageSize());
        return new MedicalDepartmentCatalogQuery(
                query.pageNumber(),
                query.pageSize(),
                normalize(query.keyword(), MAX_KEYWORD_LENGTH, "keyword"),
                query.enabled());
    }

    private void validatePage(int pageNumber, int pageSize) {
        if (pageNumber < 1) {
            throw new IllegalArgumentException("pageNumber must be at least 1");
        }
        if (pageSize < 1 || pageSize > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException("pageSize must be between 1 and " + MAX_PAGE_SIZE);
        }
    }

    private String normalize(String value, int maximumLength, String fieldName) {
        String normalized = value == null ? "" : value.trim();
        if (normalized.length() > maximumLength) {
            throw new IllegalArgumentException(fieldName + " must not exceed " + maximumLength + " characters");
        }
        return normalized;
    }

    private long elapsedMillis(long startedAt) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt);
    }
}
