package com.sherwinzeng.mementomed.workflow.application.admin.catalog;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sherwinzeng.mementomed.common.logging.MementoLogContext;
import com.sherwinzeng.mementomed.workflow.application.datasource.WorkflowDataSource;
import com.sherwinzeng.mementomed.workflow.domain.catalog.CanonicalMedicalTermDefinition;
import com.sherwinzeng.mementomed.workflow.domain.catalog.MedicalDepartmentDefinition;
import com.sherwinzeng.mementomed.workflow.domain.catalog.MedicalTermContextDefinition;

/**
 * Coordinates validated administration mutations against the Medical Education data source.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Service
@WorkflowDataSource("medicalEducation")
@Transactional
public class AdminMedicalCatalogMutationApplicationService {
    private final MedicalCatalogWriteRepository writeRepository;
    private final MedicalCatalogReadRepository readRepository;

    public AdminMedicalCatalogMutationApplicationService(
            MedicalCatalogWriteRepository writeRepository,
            MedicalCatalogReadRepository readRepository
    ) {
        this.writeRepository = Objects.requireNonNull(writeRepository, "writeRepository must not be null");
        this.readRepository = Objects.requireNonNull(readRepository, "readRepository must not be null");
    }

    public MedicalTermCatalogDetail createTerm(CanonicalMedicalTermDefinition definition) {
        long startedAt = System.nanoTime();
        long termId = writeRepository.createTerm(Objects.requireNonNull(definition, "definition must not be null"));
        MedicalTermCatalogDetail detail = requireTerm(termId);
        log.info("{} Created canonical medical term. termId={}, normalizedEnglish={}, enabled={}, durationMs={}",
                MementoLogContext.LOG_TITLE,
                termId,
                definition.normalizedEnglish(),
                definition.enabled(),
                elapsedMillis(startedAt));
        return detail;
    }

    public MedicalTermCatalogDetail updateTerm(long termId, CanonicalMedicalTermDefinition definition) {
        requirePositive(termId, "termId");
        long startedAt = System.nanoTime();
        if (!writeRepository.updateTerm(termId, Objects.requireNonNull(definition, "definition must not be null"))) {
            throw new MedicalCatalogItemNotFoundException("Canonical medical term " + termId + " does not exist.");
        }
        MedicalTermCatalogDetail detail = requireTerm(termId);
        log.info("{} Updated canonical medical term. termId={}, normalizedEnglish={}, enabled={}, durationMs={}",
                MementoLogContext.LOG_TITLE,
                termId,
                definition.normalizedEnglish(),
                definition.enabled(),
                elapsedMillis(startedAt));
        return detail;
    }

    public void deactivateTerm(long termId) {
        requirePositive(termId, "termId");
        long startedAt = System.nanoTime();
        if (!writeRepository.deactivateTerm(termId)) {
            throw new MedicalCatalogItemNotFoundException("Canonical medical term " + termId + " does not exist.");
        }
        log.info("{} Deactivated canonical medical term without physical deletion. termId={}, durationMs={}",
                MementoLogContext.LOG_TITLE, termId, elapsedMillis(startedAt));
    }

    public void activateTerm(long termId) {
        requirePositive(termId, "termId");
        long startedAt = System.nanoTime();
        if (!writeRepository.activateTerm(termId)) {
            throw new MedicalCatalogItemNotFoundException("Canonical medical term " + termId + " does not exist.");
        }
        log.info("{} Reactivated canonical medical term. termId={}, durationMs={}",
                MementoLogContext.LOG_TITLE, termId, elapsedMillis(startedAt));
    }

    public MedicalTermContextItem createContext(MedicalTermContextDefinition definition) {
        long startedAt = System.nanoTime();
        requireTerm(definition.termId());
        requireDepartment(definition.departmentCode());
        long contextId = writeRepository.createContext(definition);
        MedicalTermContextItem context = requireContext(contextId);
        log.info("{} Created department-specific medical vocabulary context. contextId={}, termId={}, "
                        + "departmentCode={}, enabled={}, durationMs={}",
                MementoLogContext.LOG_TITLE,
                contextId,
                definition.termId(),
                definition.departmentCode(),
                definition.enabled(),
                elapsedMillis(startedAt));
        return context;
    }

    public MedicalTermContextItem updateContext(long contextId, MedicalTermContextDefinition definition) {
        requirePositive(contextId, "contextId");
        long startedAt = System.nanoTime();
        MedicalTermContextItem current = requireContext(contextId);
        if (!current.termId().equals(definition.termId())) {
            throw new IllegalArgumentException("termId cannot change after a clinical context is created");
        }
        requireDepartment(definition.departmentCode());
        if (!writeRepository.updateContext(contextId, definition)) {
            throw new MedicalCatalogItemNotFoundException("Medical vocabulary context " + contextId + " does not exist.");
        }
        MedicalTermContextItem context = requireContext(contextId);
        log.info("{} Updated department-specific medical vocabulary context. contextId={}, termId={}, "
                        + "departmentCode={}, enabled={}, durationMs={}",
                MementoLogContext.LOG_TITLE,
                contextId,
                definition.termId(),
                definition.departmentCode(),
                definition.enabled(),
                elapsedMillis(startedAt));
        return context;
    }

    public void deactivateContext(long contextId) {
        requirePositive(contextId, "contextId");
        long startedAt = System.nanoTime();
        if (!writeRepository.deactivateContext(contextId)) {
            throw new MedicalCatalogItemNotFoundException("Medical vocabulary context " + contextId + " does not exist.");
        }
        log.info("{} Deactivated medical vocabulary context without physical deletion. contextId={}, durationMs={}",
                MementoLogContext.LOG_TITLE, contextId, elapsedMillis(startedAt));
    }

    public void activateContext(long contextId) {
        requirePositive(contextId, "contextId");
        long startedAt = System.nanoTime();
        if (!writeRepository.activateContext(contextId)) {
            throw new MedicalCatalogItemNotFoundException("Medical vocabulary context " + contextId + " does not exist.");
        }
        log.info("{} Reactivated medical vocabulary context. contextId={}, durationMs={}",
                MementoLogContext.LOG_TITLE, contextId, elapsedMillis(startedAt));
    }

    public MedicalDepartmentCatalogItem createDepartment(MedicalDepartmentDefinition definition) {
        long startedAt = System.nanoTime();
        writeRepository.createDepartment(Objects.requireNonNull(definition, "definition must not be null"));
        MedicalDepartmentCatalogItem department = requireDepartment(definition.departmentCode());
        log.info("{} Created medical department vocabulary boundary. departmentCode={}, displayOrder={}, "
                        + "enabled={}, durationMs={}",
                MementoLogContext.LOG_TITLE,
                definition.departmentCode(),
                definition.displayOrder(),
                definition.enabled(),
                elapsedMillis(startedAt));
        return department;
    }

    public MedicalDepartmentCatalogItem updateDepartment(
            String departmentCode,
            MedicalDepartmentDefinition definition
    ) {
        String normalizedCode = requireCode(departmentCode);
        if (!normalizedCode.equals(definition.departmentCode())) {
            throw new IllegalArgumentException("departmentCode cannot change after creation");
        }
        long startedAt = System.nanoTime();
        if (!writeRepository.updateDepartment(normalizedCode, definition)) {
            throw new MedicalCatalogItemNotFoundException(
                    "Medical department " + normalizedCode + " does not exist.");
        }
        MedicalDepartmentCatalogItem department = requireDepartment(normalizedCode);
        log.info("{} Updated medical department vocabulary boundary. departmentCode={}, displayOrder={}, "
                        + "enabled={}, durationMs={}",
                MementoLogContext.LOG_TITLE,
                normalizedCode,
                definition.displayOrder(),
                definition.enabled(),
                elapsedMillis(startedAt));
        return department;
    }

    public void deactivateDepartment(String departmentCode) {
        String normalizedCode = requireCode(departmentCode);
        long startedAt = System.nanoTime();
        if (!writeRepository.deactivateDepartment(normalizedCode)) {
            throw new MedicalCatalogItemNotFoundException(
                    "Medical department " + normalizedCode + " does not exist.");
        }
        log.info("{} Deactivated medical department without physical deletion. departmentCode={}, durationMs={}",
                MementoLogContext.LOG_TITLE, normalizedCode, elapsedMillis(startedAt));
    }

    public void activateDepartment(String departmentCode) {
        String normalizedCode = requireCode(departmentCode);
        long startedAt = System.nanoTime();
        if (!writeRepository.activateDepartment(normalizedCode)) {
            throw new MedicalCatalogItemNotFoundException(
                    "Medical department " + normalizedCode + " does not exist.");
        }
        log.info("{} Reactivated medical department. departmentCode={}, durationMs={}",
                MementoLogContext.LOG_TITLE, normalizedCode, elapsedMillis(startedAt));
    }

    private MedicalTermCatalogDetail requireTerm(long termId) {
        return readRepository.findTermDetail(termId).orElseThrow(
                () -> new MedicalCatalogItemNotFoundException(
                        "Canonical medical term " + termId + " does not exist."));
    }

    private MedicalTermContextItem requireContext(long contextId) {
        return readRepository.findContext(contextId).orElseThrow(
                () -> new MedicalCatalogItemNotFoundException(
                        "Medical vocabulary context " + contextId + " does not exist."));
    }

    private MedicalDepartmentCatalogItem requireDepartment(String departmentCode) {
        return readRepository.findDepartment(requireCode(departmentCode)).orElseThrow(
                () -> new MedicalCatalogItemNotFoundException(
                        "Medical department " + departmentCode + " does not exist."));
    }

    private String requireCode(String departmentCode) {
        Objects.requireNonNull(departmentCode, "departmentCode must not be null");
        String normalized = departmentCode.strip().toLowerCase();
        if (normalized.isBlank() || normalized.length() > 64) {
            throw new IllegalArgumentException("departmentCode must contain between 1 and 64 characters");
        }
        return normalized;
    }

    private void requirePositive(long value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be positive");
        }
    }

    private long elapsedMillis(long startedAt) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt);
    }
}
