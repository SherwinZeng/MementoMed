package com.sherwinzeng.mementomed.admin.infrastructure.workflow;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.apache.dubbo.rpc.RpcException;
import org.springframework.stereotype.Component;

import com.sherwinzeng.mementomed.admin.application.catalog.AdminCatalogPage;
import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalCatalogConflictException;
import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalCatalogGateway;
import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalCatalogItemNotFoundException;
import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalDepartmentCommand;
import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalDepartmentView;
import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalTermCommand;
import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalTermContextCommand;
import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalTermContextView;
import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalTermDetailView;
import com.sherwinzeng.mementomed.admin.application.catalog.AdminMedicalTermView;
import com.sherwinzeng.mementomed.admin.application.catalog.AdminWorkflowUnavailableException;
import com.sherwinzeng.mementomed.common.logging.MementoLogContext;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalCatalogRpcService;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalCatalogMutationResult;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalDepartmentMutationCommand;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalDepartmentPageQuery;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalDepartmentPageResult;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalDepartmentSummary;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalTermPageQuery;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalTermPageResult;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalTermSummary;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalTermContextDetail;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalTermDetail;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalTermContextMutationCommand;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminMedicalTermMutationCommand;
import com.sherwinzeng.mementomed.workflow.contract.admin.catalog.AdminWorkflowRpcContract;

/**
 * Dubbo Triple client adapter for the Workflow-owned administration medical catalog.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Component
public class DubboAdminMedicalCatalogGateway implements AdminMedicalCatalogGateway {
    @DubboReference(
            group = AdminWorkflowRpcContract.GROUP,
            version = AdminWorkflowRpcContract.VERSION,
            protocol = AdminWorkflowRpcContract.PROTOCOL,
            timeout = 5000,
            retries = 0,
            check = true
    )
    private AdminMedicalCatalogRpcService medicalCatalogRpcService;

    @Override
    public AdminCatalogPage<AdminMedicalTermView> queryTerms(
            int pageNumber,
            int pageSize,
            String keyword,
            String departmentCode,
            Boolean enabled
    ) {
        try {
            AdminMedicalTermPageResult result = Objects.requireNonNull(
                    medicalCatalogRpcService.queryTerms(new AdminMedicalTermPageQuery(
                            pageNumber,
                            pageSize,
                            keyword,
                            departmentCode,
                            enabled)),
                    "Workflow term page result must not be null");
            List<AdminMedicalTermView> items = safeTermItems(result).stream()
                    .map(this::toTermView)
                    .toList();
            return new AdminCatalogPage<>(
                    items,
                    result.getPageNumber(),
                    result.getPageSize(),
                    result.getTotalElements(),
                    result.getTotalPages());
        } catch (RpcException | IllegalStateException | NullPointerException exception) {
            log.error("{} Workflow canonical medical term query failed. pageNumber={}, pageSize={}, "
                            + "departmentCode={}, enabled={}",
                    MementoLogContext.LOG_TITLE,
                    pageNumber,
                    pageSize,
                    departmentCode,
                    enabled,
                    exception);
            throw new AdminWorkflowUnavailableException(
                    "The internal medical catalog workflow is temporarily unavailable.", exception);
        }
    }

    @Override
    public Optional<AdminMedicalTermDetailView> findTermDetail(long termId) {
        try {
            AdminMedicalTermDetail detail = medicalCatalogRpcService.findTermDetail(termId);
            return detail == null ? Optional.empty() : Optional.of(toTermDetailView(detail));
        } catch (RpcException | IllegalStateException | NullPointerException exception) {
            log.error("{} Workflow canonical medical term detail query failed. termId={}",
                    MementoLogContext.LOG_TITLE,
                    termId,
                    exception);
            throw new AdminWorkflowUnavailableException(
                    "The internal medical catalog workflow is temporarily unavailable.", exception);
        }
    }

    @Override
    public AdminCatalogPage<AdminMedicalDepartmentView> queryDepartments(
            int pageNumber,
            int pageSize,
            String keyword,
            Boolean enabled
    ) {
        try {
            AdminMedicalDepartmentPageResult result = Objects.requireNonNull(
                    medicalCatalogRpcService.queryDepartments(new AdminMedicalDepartmentPageQuery(
                            pageNumber,
                            pageSize,
                            keyword,
                            enabled)),
                    "Workflow department page result must not be null");
            List<AdminMedicalDepartmentView> items = safeDepartmentItems(result).stream()
                    .map(this::toDepartmentView)
                    .toList();
            return new AdminCatalogPage<>(
                    items,
                    result.getPageNumber(),
                    result.getPageSize(),
                    result.getTotalElements(),
                    result.getTotalPages());
        } catch (RpcException | IllegalStateException | NullPointerException exception) {
            log.error("{} Workflow medical department query failed. pageNumber={}, pageSize={}, enabled={}",
                    MementoLogContext.LOG_TITLE,
                    pageNumber,
                    pageSize,
                    enabled,
                    exception);
            throw new AdminWorkflowUnavailableException(
                    "The internal medical catalog workflow is temporarily unavailable.", exception);
        }
    }

    @Override
    public AdminMedicalTermDetailView createTerm(AdminMedicalTermCommand command) {
        AdminMedicalCatalogMutationResult result = executeMutation(
                "create canonical medical term",
                () -> medicalCatalogRpcService.createTerm(toRpcCommand(command)));
        return toTermDetailView(requireSuccessful(result).getTerm());
    }

    @Override
    public AdminMedicalTermDetailView updateTerm(long termId, AdminMedicalTermCommand command) {
        AdminMedicalCatalogMutationResult result = executeMutation(
                "update canonical medical term",
                () -> medicalCatalogRpcService.updateTerm(termId, toRpcCommand(command)));
        return toTermDetailView(requireSuccessful(result).getTerm());
    }

    @Override
    public void deactivateTerm(long termId) {
        requireSuccessful(executeMutation(
                "deactivate canonical medical term",
                () -> medicalCatalogRpcService.deactivateTerm(termId)));
    }

    @Override
    public void activateTerm(long termId) {
        requireSuccessful(executeMutation(
                "activate canonical medical term",
                () -> medicalCatalogRpcService.activateTerm(termId)));
    }

    @Override
    public AdminMedicalTermContextView createContext(AdminMedicalTermContextCommand command) {
        AdminMedicalCatalogMutationResult result = executeMutation(
                "create medical vocabulary context",
                () -> medicalCatalogRpcService.createTermContext(toRpcCommand(command)));
        return toContextView(requireSuccessful(result).getContext());
    }

    @Override
    public AdminMedicalTermContextView updateContext(
            long contextId,
            AdminMedicalTermContextCommand command
    ) {
        AdminMedicalCatalogMutationResult result = executeMutation(
                "update medical vocabulary context",
                () -> medicalCatalogRpcService.updateTermContext(contextId, toRpcCommand(command)));
        return toContextView(requireSuccessful(result).getContext());
    }

    @Override
    public void deactivateContext(long contextId) {
        requireSuccessful(executeMutation(
                "deactivate medical vocabulary context",
                () -> medicalCatalogRpcService.deactivateTermContext(contextId)));
    }

    @Override
    public void activateContext(long contextId) {
        requireSuccessful(executeMutation(
                "activate medical vocabulary context",
                () -> medicalCatalogRpcService.activateTermContext(contextId)));
    }

    @Override
    public AdminMedicalDepartmentView createDepartment(AdminMedicalDepartmentCommand command) {
        AdminMedicalCatalogMutationResult result = executeMutation(
                "create medical department",
                () -> medicalCatalogRpcService.createDepartment(toRpcCommand(command)));
        return toDepartmentView(requireSuccessful(result).getDepartment());
    }

    @Override
    public AdminMedicalDepartmentView updateDepartment(
            String departmentCode,
            AdminMedicalDepartmentCommand command
    ) {
        AdminMedicalCatalogMutationResult result = executeMutation(
                "update medical department",
                () -> medicalCatalogRpcService.updateDepartment(departmentCode, toRpcCommand(command)));
        return toDepartmentView(requireSuccessful(result).getDepartment());
    }

    @Override
    public void deactivateDepartment(String departmentCode) {
        requireSuccessful(executeMutation(
                "deactivate medical department",
                () -> medicalCatalogRpcService.deactivateDepartment(departmentCode)));
    }

    @Override
    public void activateDepartment(String departmentCode) {
        requireSuccessful(executeMutation(
                "activate medical department",
                () -> medicalCatalogRpcService.activateDepartment(departmentCode)));
    }

    private List<AdminMedicalTermSummary> safeTermItems(AdminMedicalTermPageResult result) {
        return result.getItems() == null ? List.of() : result.getItems();
    }

    private List<AdminMedicalDepartmentSummary> safeDepartmentItems(AdminMedicalDepartmentPageResult result) {
        return result.getItems() == null ? List.of() : result.getItems();
    }

    private AdminMedicalTermView toTermView(AdminMedicalTermSummary summary) {
        Objects.requireNonNull(summary, "Workflow term summary must not be null");
        return new AdminMedicalTermView(
                summary.getTermId(),
                summary.getEnglishTerm(),
                summary.getNormalizedEnglish(),
                summary.getSpeechText(),
                Boolean.TRUE.equals(summary.getEnabled()),
                valueOrZero(summary.getContextCount()),
                valueOrZero(summary.getDepartmentCount()),
                summary.getDepartmentCodes() == null ? List.of() : summary.getDepartmentCodes(),
                summary.getCreatedAt(),
                summary.getUpdatedAt());
    }

    private AdminMedicalTermDetailView toTermDetailView(AdminMedicalTermDetail detail) {
        Objects.requireNonNull(detail.getContexts(), "Workflow term contexts must not be null");
        return new AdminMedicalTermDetailView(
                detail.getTermId(),
                detail.getEnglishTerm(),
                detail.getNormalizedEnglish(),
                Boolean.TRUE.equals(detail.getEnabled()),
                Boolean.TRUE.equals(detail.getDeleted()),
                detail.getSpeechText(),
                detail.getSpeechProfileSource(),
                detail.getSpeechProfileRevision(),
                detail.getSpeechProfileCreatedAt(),
                detail.getSpeechProfileUpdatedAt(),
                valueOrZero(detail.getContextCount()),
                valueOrZero(detail.getDepartmentCount()),
                detail.getDepartmentCodes() == null ? List.of() : detail.getDepartmentCodes(),
                detail.getContexts().stream().map(this::toContextView).toList(),
                detail.getCreatedAt(),
                detail.getUpdatedAt());
    }

    private AdminMedicalTermContextView toContextView(AdminMedicalTermContextDetail context) {
        Objects.requireNonNull(context, "Workflow term context must not be null");
        return new AdminMedicalTermContextView(
                context.getContextId(),
                context.getTermId(),
                context.getDepartmentCode(),
                context.getDepartmentChineseName(),
                context.getDepartmentEnglishName(),
                context.getEnglishTerm(),
                context.getAbbreviation(),
                context.getChineseTranslation(),
                context.getChineseDefinition(),
                context.getMedicalSystem(),
                context.getTermTypeCode(),
                context.getDifferentiation(),
                context.getClinicalExample(),
                context.getClinicalExampleTranslation(),
                context.getKeyPoints(),
                context.getClinicalTip(),
                context.getSourceReference(),
                context.getPronunciation(),
                context.getDifficultyCode(),
                Boolean.TRUE.equals(context.getCompoundTerm()),
                Boolean.TRUE.equals(context.getEnabled()),
                Boolean.TRUE.equals(context.getDeleted()),
                context.getCreatedAt(),
                context.getUpdatedAt());
    }

    private AdminMedicalDepartmentView toDepartmentView(AdminMedicalDepartmentSummary summary) {
        Objects.requireNonNull(summary, "Workflow department summary must not be null");
        return new AdminMedicalDepartmentView(
                summary.getDepartmentCode(),
                summary.getChineseName(),
                summary.getEnglishName(),
                valueOrZero(summary.getDisplayOrder()),
                Boolean.TRUE.equals(summary.getEnabled()),
                valueOrZero(summary.getCanonicalTermCount()),
                valueOrZero(summary.getContextCount()),
                summary.getCreatedAt(),
                summary.getUpdatedAt());
    }

    private int valueOrZero(Integer value) {
        return value == null ? 0 : value;
    }

    private AdminMedicalTermMutationCommand toRpcCommand(AdminMedicalTermCommand command) {
        return new AdminMedicalTermMutationCommand(
                command.englishTerm(), command.speechText(), command.enabled());
    }

    private AdminMedicalDepartmentMutationCommand toRpcCommand(AdminMedicalDepartmentCommand command) {
        return new AdminMedicalDepartmentMutationCommand(
                command.departmentCode(),
                command.chineseName(),
                command.englishName(),
                command.displayOrder(),
                command.enabled());
    }

    private AdminMedicalTermContextMutationCommand toRpcCommand(AdminMedicalTermContextCommand command) {
        return new AdminMedicalTermContextMutationCommand(
                command.termId(),
                command.departmentCode(),
                command.englishTerm(),
                command.abbreviation(),
                command.chineseTranslation(),
                command.chineseDefinition(),
                command.medicalSystem(),
                command.termTypeCode(),
                command.differentiation(),
                command.clinicalExample(),
                command.clinicalExampleTranslation(),
                command.keyPoints(),
                command.clinicalTip(),
                command.sourceReference(),
                command.pronunciation(),
                command.difficultyCode(),
                command.compoundTerm(),
                command.enabled());
    }

    private AdminMedicalCatalogMutationResult executeMutation(
            String operation,
            Supplier<AdminMedicalCatalogMutationResult> invocation
    ) {
        try {
            return Objects.requireNonNull(invocation.get(), "Workflow mutation result must not be null");
        } catch (RpcException | IllegalStateException | NullPointerException exception) {
            log.error("{} Workflow medical catalog mutation transport failed. operation={}",
                    MementoLogContext.LOG_TITLE, operation, exception);
            throw new AdminWorkflowUnavailableException(
                    "The internal medical catalog workflow is temporarily unavailable.", exception);
        }
    }

    private AdminMedicalCatalogMutationResult requireSuccessful(AdminMedicalCatalogMutationResult result) {
        if (result.isSuccessful()) {
            return result;
        }
        String message = result.getMessage() == null
                ? "The medical catalog mutation could not be completed."
                : result.getMessage();
        switch (result.getCode() == null ? "INTERNAL_ERROR" : result.getCode()) {
            case "NOT_FOUND" -> throw new AdminMedicalCatalogItemNotFoundException(message);
            case "CONFLICT" -> throw new AdminMedicalCatalogConflictException(message);
            case "INVALID_ARGUMENT" -> throw new IllegalArgumentException(message);
            default -> throw new AdminWorkflowUnavailableException(message, null);
        }
    }
}
