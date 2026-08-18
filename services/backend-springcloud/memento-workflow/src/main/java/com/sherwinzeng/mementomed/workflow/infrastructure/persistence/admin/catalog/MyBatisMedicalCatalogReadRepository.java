package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.admin.catalog;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.sherwinzeng.mementomed.workflow.application.admin.catalog.CatalogPage;
import com.sherwinzeng.mementomed.workflow.application.admin.catalog.MedicalCatalogReadRepository;
import com.sherwinzeng.mementomed.workflow.application.admin.catalog.MedicalDepartmentCatalogItem;
import com.sherwinzeng.mementomed.workflow.application.admin.catalog.MedicalDepartmentCatalogQuery;
import com.sherwinzeng.mementomed.workflow.application.admin.catalog.MedicalTermCatalogItem;
import com.sherwinzeng.mementomed.workflow.application.admin.catalog.MedicalTermCatalogQuery;
import com.sherwinzeng.mementomed.workflow.application.admin.catalog.MedicalTermCatalogDetail;
import com.sherwinzeng.mementomed.workflow.application.admin.catalog.MedicalTermContextItem;

/**
 * MyBatis implementation of paginated medical catalog administration queries.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class MyBatisMedicalCatalogReadRepository implements MedicalCatalogReadRepository {
    private final MedicalCatalogQueryMapper mapper;

    @Autowired
    public MyBatisMedicalCatalogReadRepository(MedicalCatalogQueryMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public CatalogPage<MedicalTermCatalogItem> queryTerms(MedicalTermCatalogQuery query) {
        long total = mapper.countTerms(query.keyword(), query.departmentCode(), query.enabled());
        List<MedicalTermCatalogItem> items = total == 0
                ? List.of()
                : mapper.selectTermPage(
                                query.keyword(),
                                query.departmentCode(),
                                query.enabled(),
                                query.offset(),
                                query.pageSize())
                        .stream()
                        .map(this::toTermItem)
                        .toList();
        return CatalogPage.of(items, query.pageNumber(), query.pageSize(), total);
    }

    @Override
    public Optional<MedicalTermCatalogDetail> findTermDetail(long termId) {
        MedicalTermDetailRow term = mapper.selectTermDetail(termId);
        if (term == null) {
            return Optional.empty();
        }
        List<MedicalTermContextItem> contexts = mapper.selectTermContexts(termId).stream()
                .map(this::toContextItem)
                .toList();
        List<String> departmentCodes = contexts.stream()
                .map(MedicalTermContextItem::departmentCode)
                .distinct()
                .toList();
        return Optional.of(new MedicalTermCatalogDetail(
                term.getTermId(),
                term.getEnglishTerm(),
                term.getNormalizedEnglish(),
                Boolean.TRUE.equals(term.getEnabled()),
                Boolean.TRUE.equals(term.getDeleted()),
                term.getSpeechText(),
                term.getSpeechProfileSource(),
                term.getSpeechProfileRevision(),
                term.getSpeechProfileCreatedAt(),
                term.getSpeechProfileUpdatedAt(),
                contexts.size(),
                departmentCodes.size(),
                departmentCodes,
                contexts,
                term.getCreatedAt(),
                term.getUpdatedAt()));
    }

    @Override
    public Optional<MedicalTermContextItem> findContext(long contextId) {
        return Optional.ofNullable(mapper.selectContext(contextId)).map(this::toContextItem);
    }

    @Override
    public CatalogPage<MedicalDepartmentCatalogItem> queryDepartments(MedicalDepartmentCatalogQuery query) {
        long total = mapper.countDepartments(query.keyword(), query.enabled());
        List<MedicalDepartmentCatalogItem> items = total == 0
                ? List.of()
                : mapper.selectDepartmentPage(
                                query.keyword(),
                                query.enabled(),
                                query.offset(),
                                query.pageSize())
                        .stream()
                        .map(this::toDepartmentItem)
                        .toList();
        return CatalogPage.of(items, query.pageNumber(), query.pageSize(), total);
    }

    @Override
    public Optional<MedicalDepartmentCatalogItem> findDepartment(String departmentCode) {
        return Optional.ofNullable(mapper.selectDepartment(departmentCode)).map(this::toDepartmentItem);
    }

    private MedicalTermCatalogItem toTermItem(MedicalTermCatalogRow row) {
        return new MedicalTermCatalogItem(
                row.getTermId(),
                row.getEnglishTerm(),
                row.getNormalizedEnglish(),
                row.getSpeechText(),
                Boolean.TRUE.equals(row.getEnabled()),
                valueOrZero(row.getContextCount()),
                valueOrZero(row.getDepartmentCount()),
                splitDepartmentCodes(row.getDepartmentCodes()),
                row.getCreatedAt(),
                row.getUpdatedAt());
    }

    private MedicalDepartmentCatalogItem toDepartmentItem(MedicalDepartmentCatalogRow row) {
        return new MedicalDepartmentCatalogItem(
                row.getDepartmentCode(),
                row.getChineseName(),
                row.getEnglishName(),
                valueOrZero(row.getDisplayOrder()),
                Boolean.TRUE.equals(row.getEnabled()),
                valueOrZero(row.getCanonicalTermCount()),
                valueOrZero(row.getContextCount()),
                row.getCreatedAt(),
                row.getUpdatedAt());
    }

    private MedicalTermContextItem toContextItem(MedicalTermContextRow row) {
        return new MedicalTermContextItem(
                row.getContextId(),
                row.getTermId(),
                row.getDepartmentCode(),
                row.getDepartmentChineseName(),
                row.getDepartmentEnglishName(),
                row.getEnglishTerm(),
                row.getAbbreviation(),
                row.getChineseTranslation(),
                row.getChineseDefinition(),
                row.getMedicalSystem(),
                row.getTermTypeCode(),
                row.getDifferentiation(),
                row.getClinicalExample(),
                row.getClinicalExampleTranslation(),
                row.getKeyPoints(),
                row.getClinicalTip(),
                row.getSourceReference(),
                row.getPronunciation(),
                row.getDifficultyCode(),
                Boolean.TRUE.equals(row.getCompoundTerm()),
                Boolean.TRUE.equals(row.getEnabled()),
                Boolean.TRUE.equals(row.getDeleted()),
                row.getCreatedAt(),
                row.getUpdatedAt());
    }

    private List<String> splitDepartmentCodes(String departmentCodes) {
        if (departmentCodes == null || departmentCodes.isBlank()) {
            return List.of();
        }
        return Arrays.stream(departmentCodes.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .toList();
    }

    private int valueOrZero(Integer value) {
        return value == null ? 0 : value;
    }
}
