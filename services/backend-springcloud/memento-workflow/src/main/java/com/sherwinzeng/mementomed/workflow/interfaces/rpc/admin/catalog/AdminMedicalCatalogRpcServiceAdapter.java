package com.sherwinzeng.mementomed.workflow.interfaces.rpc.admin.catalog;

import java.util.Objects;
import java.util.function.Supplier;

import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;

import com.sherwinzeng.mementomed.common.logging.MementoLogContext;
import com.sherwinzeng.mementomed.workflow.application.admin.catalog.AdminMedicalCatalogMutationApplicationService;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalCatalogRpcService;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalCatalogMutationResult;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalDepartmentMutationCommand;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalDepartmentPageQuery;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalDepartmentPageResult;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalDepartmentSummary;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalTermContextDetail;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalTermDetail;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalTermContextMutationCommand;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalTermMutationCommand;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalTermPageQuery;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalTermPageResult;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalTermSummary;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminWorkflowRpcContract;
import com.sherwinzeng.mementomed.workflow.application.admin.catalog.AdminMedicalCatalogQueryApplicationService;
import com.sherwinzeng.mementomed.workflow.application.admin.catalog.MedicalCatalogConflictException;
import com.sherwinzeng.mementomed.workflow.application.admin.catalog.MedicalCatalogItemNotFoundException;
import com.sherwinzeng.mementomed.workflow.application.admin.catalog.CatalogPage;
import com.sherwinzeng.mementomed.workflow.application.admin.catalog.MedicalDepartmentCatalogItem;
import com.sherwinzeng.mementomed.workflow.application.admin.catalog.MedicalDepartmentCatalogQuery;
import com.sherwinzeng.mementomed.workflow.application.admin.catalog.MedicalTermCatalogItem;
import com.sherwinzeng.mementomed.workflow.application.admin.catalog.MedicalTermCatalogQuery;
import com.sherwinzeng.mementomed.workflow.application.admin.catalog.MedicalTermCatalogDetail;
import com.sherwinzeng.mementomed.workflow.application.admin.catalog.MedicalTermContextItem;
import com.sherwinzeng.mementomed.workflow.domain.catalog.CanonicalMedicalTermDefinition;
import com.sherwinzeng.mementomed.workflow.domain.catalog.MedicalDepartmentDefinition;
import com.sherwinzeng.mementomed.workflow.domain.catalog.MedicalTermContextDefinition;

/**
 * Dubbo Triple adapter exposing Workflow-owned medical catalog reads to the Admin service.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@DubboService(
        group = AdminWorkflowRpcContract.GROUP,
        version = AdminWorkflowRpcContract.VERSION,
        protocol = AdminWorkflowRpcContract.PROTOCOL,
        timeout = 5000,
        retries = 0
)
@Slf4j
public class AdminMedicalCatalogRpcServiceAdapter implements AdminMedicalCatalogRpcService {
    private final AdminMedicalCatalogQueryApplicationService queryApplicationService;
    private final AdminMedicalCatalogMutationApplicationService mutationApplicationService;

    public AdminMedicalCatalogRpcServiceAdapter(
            AdminMedicalCatalogQueryApplicationService queryApplicationService,
            AdminMedicalCatalogMutationApplicationService mutationApplicationService
    ) {
        this.queryApplicationService = Objects.requireNonNull(
                queryApplicationService, "queryApplicationService must not be null");
        this.mutationApplicationService = Objects.requireNonNull(
                mutationApplicationService, "mutationApplicationService must not be null");
    }

    @Override
    public AdminMedicalTermPageResult queryTerms(AdminMedicalTermPageQuery query) {
        Objects.requireNonNull(query, "query must not be null");
        CatalogPage<MedicalTermCatalogItem> page = queryApplicationService.queryTerms(
                new MedicalTermCatalogQuery(
                        query.getPageNumber(),
                        query.getPageSize(),
                        query.getKeyword(),
                        query.getDepartmentCode(),
                        query.getEnabled()));
        return new AdminMedicalTermPageResult(
                page.items().stream().map(this::toTermSummary).toList(),
                page.pageNumber(),
                page.pageSize(),
                page.totalElements(),
                page.totalPages());
    }

    @Override
    public AdminMedicalTermDetail findTermDetail(Long termId) {
        return queryApplicationService.findTermDetail(termId)
                .map(this::toTermDetail)
                .orElse(null);
    }

    @Override
    public AdminMedicalDepartmentPageResult queryDepartments(AdminMedicalDepartmentPageQuery query) {
        Objects.requireNonNull(query, "query must not be null");
        CatalogPage<MedicalDepartmentCatalogItem> page = queryApplicationService.queryDepartments(
                new MedicalDepartmentCatalogQuery(
                        query.getPageNumber(),
                        query.getPageSize(),
                        query.getKeyword(),
                        query.getEnabled()));
        return new AdminMedicalDepartmentPageResult(
                page.items().stream().map(this::toDepartmentSummary).toList(),
                page.pageNumber(),
                page.pageSize(),
                page.totalElements(),
                page.totalPages());
    }

    @Override
    public AdminMedicalCatalogMutationResult createTerm(AdminMedicalTermMutationCommand command) {
        return executeMutation(() -> success(
                toTermDetail(mutationApplicationService.createTerm(toTermDefinition(command))),
                null,
                null));
    }

    @Override
    public AdminMedicalCatalogMutationResult updateTerm(
            Long termId,
            AdminMedicalTermMutationCommand command
    ) {
        return executeMutation(() -> success(
                toTermDetail(mutationApplicationService.updateTerm(requireIdentifier(termId, "termId"),
                        toTermDefinition(command))),
                null,
                null));
    }

    @Override
    public AdminMedicalCatalogMutationResult deactivateTerm(Long termId) {
        return executeMutation(() -> {
            mutationApplicationService.deactivateTerm(requireIdentifier(termId, "termId"));
            return success(null, null, null);
        });
    }

    @Override
    public AdminMedicalCatalogMutationResult activateTerm(Long termId) {
        return executeMutation(() -> {
            mutationApplicationService.activateTerm(requireIdentifier(termId, "termId"));
            return success(null, null, null);
        });
    }

    @Override
    public AdminMedicalCatalogMutationResult createTermContext(AdminMedicalTermContextMutationCommand command) {
        return executeMutation(() -> success(
                null,
                toContextDetail(mutationApplicationService.createContext(toContextDefinition(command))),
                null));
    }

    @Override
    public AdminMedicalCatalogMutationResult updateTermContext(
            Long contextId,
            AdminMedicalTermContextMutationCommand command
    ) {
        return executeMutation(() -> success(
                null,
                toContextDetail(mutationApplicationService.updateContext(
                        requireIdentifier(contextId, "contextId"),
                        toContextDefinition(command))),
                null));
    }

    @Override
    public AdminMedicalCatalogMutationResult deactivateTermContext(Long contextId) {
        return executeMutation(() -> {
            mutationApplicationService.deactivateContext(requireIdentifier(contextId, "contextId"));
            return success(null, null, null);
        });
    }

    @Override
    public AdminMedicalCatalogMutationResult activateTermContext(Long contextId) {
        return executeMutation(() -> {
            mutationApplicationService.activateContext(requireIdentifier(contextId, "contextId"));
            return success(null, null, null);
        });
    }

    @Override
    public AdminMedicalCatalogMutationResult createDepartment(AdminMedicalDepartmentMutationCommand command) {
        return executeMutation(() -> success(
                null,
                null,
                toDepartmentSummary(mutationApplicationService.createDepartment(toDepartmentDefinition(command)))));
    }

    @Override
    public AdminMedicalCatalogMutationResult updateDepartment(
            String departmentCode,
            AdminMedicalDepartmentMutationCommand command
    ) {
        return executeMutation(() -> success(
                null,
                null,
                toDepartmentSummary(mutationApplicationService.updateDepartment(
                        departmentCode,
                        toDepartmentDefinition(command)))));
    }

    @Override
    public AdminMedicalCatalogMutationResult deactivateDepartment(String departmentCode) {
        return executeMutation(() -> {
            mutationApplicationService.deactivateDepartment(departmentCode);
            return success(null, null, null);
        });
    }

    @Override
    public AdminMedicalCatalogMutationResult activateDepartment(String departmentCode) {
        return executeMutation(() -> {
            mutationApplicationService.activateDepartment(departmentCode);
            return success(null, null, null);
        });
    }

    private AdminMedicalTermSummary toTermSummary(MedicalTermCatalogItem item) {
        return new AdminMedicalTermSummary(
                item.termId(),
                item.englishTerm(),
                item.normalizedEnglish(),
                item.speechText(),
                item.enabled(),
                item.contextCount(),
                item.departmentCount(),
                item.departmentCodes(),
                item.createdAt(),
                item.updatedAt());
    }

    private AdminMedicalTermDetail toTermDetail(MedicalTermCatalogDetail detail) {
        return new AdminMedicalTermDetail(
                detail.termId(),
                detail.englishTerm(),
                detail.normalizedEnglish(),
                detail.enabled(),
                detail.deleted(),
                detail.speechText(),
                detail.speechProfileSource(),
                detail.speechProfileRevision(),
                detail.speechProfileCreatedAt(),
                detail.speechProfileUpdatedAt(),
                detail.contextCount(),
                detail.departmentCount(),
                detail.departmentCodes(),
                detail.contexts().stream().map(this::toContextDetail).toList(),
                detail.createdAt(),
                detail.updatedAt());
    }

    private AdminMedicalTermContextDetail toContextDetail(MedicalTermContextItem context) {
        return new AdminMedicalTermContextDetail(
                context.contextId(),
                context.termId(),
                context.departmentCode(),
                context.departmentChineseName(),
                context.departmentEnglishName(),
                context.englishTerm(),
                context.abbreviation(),
                context.chineseTranslation(),
                context.chineseDefinition(),
                context.medicalSystem(),
                context.termTypeCode(),
                context.differentiation(),
                context.clinicalExample(),
                context.clinicalExampleTranslation(),
                context.keyPoints(),
                context.clinicalTip(),
                context.sourceReference(),
                context.pronunciation(),
                context.difficultyCode(),
                context.compoundTerm(),
                context.enabled(),
                context.deleted(),
                context.createdAt(),
                context.updatedAt());
    }

    private AdminMedicalDepartmentSummary toDepartmentSummary(MedicalDepartmentCatalogItem item) {
        return new AdminMedicalDepartmentSummary(
                item.departmentCode(),
                item.chineseName(),
                item.englishName(),
                item.displayOrder(),
                item.enabled(),
                item.canonicalTermCount(),
                item.contextCount(),
                item.createdAt(),
                item.updatedAt());
    }

    private CanonicalMedicalTermDefinition toTermDefinition(AdminMedicalTermMutationCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        return new CanonicalMedicalTermDefinition(
                command.getEnglishTerm(),
                command.getSpeechText(),
                Boolean.TRUE.equals(command.getEnabled()));
    }

    private MedicalDepartmentDefinition toDepartmentDefinition(AdminMedicalDepartmentMutationCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        return new MedicalDepartmentDefinition(
                command.getDepartmentCode(),
                command.getChineseName(),
                command.getEnglishName(),
                command.getDisplayOrder() == null ? 0 : command.getDisplayOrder(),
                Boolean.TRUE.equals(command.getEnabled()));
    }

    private MedicalTermContextDefinition toContextDefinition(AdminMedicalTermContextMutationCommand command) {
        Objects.requireNonNull(command, "command must not be null");
        return new MedicalTermContextDefinition(
                requireIdentifier(command.getTermId(), "termId"),
                command.getDepartmentCode(),
                command.getEnglishTerm(),
                command.getAbbreviation(),
                command.getChineseTranslation(),
                command.getChineseDefinition(),
                command.getMedicalSystem(),
                command.getTermTypeCode(),
                command.getDifferentiation(),
                command.getClinicalExample(),
                command.getClinicalExampleTranslation(),
                command.getKeyPoints(),
                command.getClinicalTip(),
                command.getSourceReference(),
                command.getPronunciation(),
                command.getDifficultyCode(),
                Boolean.TRUE.equals(command.getCompoundTerm()),
                Boolean.TRUE.equals(command.getEnabled()));
    }

    private long requireIdentifier(Long value, String fieldName) {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be positive");
        }
        return value;
    }

    private AdminMedicalCatalogMutationResult executeMutation(
            Supplier<AdminMedicalCatalogMutationResult> mutation
    ) {
        try {
            return mutation.get();
        } catch (MedicalCatalogItemNotFoundException exception) {
            return failure("NOT_FOUND", exception.getMessage());
        } catch (MedicalCatalogConflictException exception) {
            return failure("CONFLICT", exception.getMessage());
        } catch (IllegalArgumentException | NullPointerException exception) {
            return failure("INVALID_ARGUMENT", exception.getMessage());
        } catch (RuntimeException exception) {
            log.error("{} Unexpected administration medical catalog mutation failure.",
                    MementoLogContext.LOG_TITLE, exception);
            return failure("INTERNAL_ERROR", "The medical catalog mutation could not be completed.");
        }
    }

    private AdminMedicalCatalogMutationResult success(
            AdminMedicalTermDetail term,
            AdminMedicalTermContextDetail context,
            AdminMedicalDepartmentSummary department
    ) {
        return new AdminMedicalCatalogMutationResult(true, "SUCCESS", "OK", term, context, department);
    }

    private AdminMedicalCatalogMutationResult failure(String code, String message) {
        return new AdminMedicalCatalogMutationResult(false, code, message, null, null, null);
    }
}
