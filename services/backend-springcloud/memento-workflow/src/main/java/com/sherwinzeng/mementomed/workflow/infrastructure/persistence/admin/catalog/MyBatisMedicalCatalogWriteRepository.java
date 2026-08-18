package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.admin.catalog;

import java.util.Objects;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import com.sherwinzeng.mementomed.workflow.application.admin.catalog.MedicalCatalogConflictException;
import com.sherwinzeng.mementomed.workflow.application.admin.catalog.MedicalCatalogWriteRepository;
import com.sherwinzeng.mementomed.workflow.domain.catalog.CanonicalMedicalTermDefinition;
import com.sherwinzeng.mementomed.workflow.domain.catalog.MedicalDepartmentDefinition;
import com.sherwinzeng.mementomed.workflow.domain.catalog.MedicalTermContextDefinition;

/**
 * MyBatis implementation of transactional medical catalog administration writes.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class MyBatisMedicalCatalogWriteRepository implements MedicalCatalogWriteRepository {
    private final MedicalCatalogMutationMapper mapper;

    public MyBatisMedicalCatalogWriteRepository(MedicalCatalogMutationMapper mapper) {
        this.mapper = Objects.requireNonNull(mapper, "mapper must not be null");
    }

    @Override
    public long createTerm(CanonicalMedicalTermDefinition definition) {
        try {
            MedicalTermMutationEntity entity = new MedicalTermMutationEntity();
            entity.setEnglishTerm(definition.englishTerm());
            entity.setNormalizedEnglish(definition.normalizedEnglish());
            entity.setEnabled(definition.enabled());
            mapper.insertTerm(entity);
            long termId = Objects.requireNonNull(entity.getTermId(), "generated termId must not be null");
            synchronizeSpeechProfile(termId, definition);
            return termId;
        } catch (DataIntegrityViolationException exception) {
            throw new MedicalCatalogConflictException(
                    "The canonical English term already exists.", exception);
        }
    }

    @Override
    public boolean updateTerm(long termId, CanonicalMedicalTermDefinition definition) {
        try {
            int changed = mapper.updateTerm(
                    termId,
                    definition.englishTerm(),
                    definition.normalizedEnglish(),
                    definition.enabled());
            if (changed > 0) {
                synchronizeSpeechProfile(termId, definition);
            }
            return changed > 0;
        } catch (DataIntegrityViolationException exception) {
            throw new MedicalCatalogConflictException(
                    "The canonical English term already exists.", exception);
        }
    }

    @Override
    public boolean deactivateTerm(long termId) {
        return mapper.deactivateTerm(termId) > 0;
    }

    @Override
    public boolean activateTerm(long termId) {
        return mapper.activateTerm(termId) > 0;
    }

    @Override
    public long createContext(MedicalTermContextDefinition definition) {
        try {
            MedicalTermContextMutationEntity entity = toContextEntity(definition);
            mapper.insertContext(entity);
            return Objects.requireNonNull(entity.getContextId(), "generated contextId must not be null");
        } catch (DataIntegrityViolationException exception) {
            throw new MedicalCatalogConflictException(
                    "The canonical term already has a context in this medical department, or a referenced record is invalid.",
                    exception);
        }
    }

    @Override
    public boolean updateContext(long contextId, MedicalTermContextDefinition definition) {
        try {
            return mapper.updateContext(contextId, toContextEntity(definition)) > 0;
        } catch (DataIntegrityViolationException exception) {
            throw new MedicalCatalogConflictException(
                    "The canonical term already has a context in this medical department, or a referenced record is invalid.",
                    exception);
        }
    }

    @Override
    public boolean deactivateContext(long contextId) {
        return mapper.deactivateContext(contextId) > 0;
    }

    @Override
    public boolean activateContext(long contextId) {
        return mapper.activateContext(contextId) > 0;
    }

    @Override
    public void createDepartment(MedicalDepartmentDefinition definition) {
        try {
            mapper.insertDepartment(
                    definition.departmentCode(),
                    definition.chineseName(),
                    definition.englishName(),
                    definition.displayOrder(),
                    definition.enabled());
        } catch (DataIntegrityViolationException exception) {
            throw new MedicalCatalogConflictException(
                    "The department code or display order already exists.", exception);
        }
    }

    @Override
    public boolean updateDepartment(String departmentCode, MedicalDepartmentDefinition definition) {
        try {
            return mapper.updateDepartment(
                    departmentCode,
                    definition.chineseName(),
                    definition.englishName(),
                    definition.displayOrder(),
                    definition.enabled()) > 0;
        } catch (DataIntegrityViolationException exception) {
            throw new MedicalCatalogConflictException(
                    "The department display order already exists.", exception);
        }
    }

    @Override
    public boolean deactivateDepartment(String departmentCode) {
        return mapper.deactivateDepartment(departmentCode) > 0;
    }

    @Override
    public boolean activateDepartment(String departmentCode) {
        return mapper.activateDepartment(departmentCode) > 0;
    }

    private void synchronizeSpeechProfile(long termId, CanonicalMedicalTermDefinition definition) {
        if (definition.speechText().equals(definition.englishTerm())) {
            mapper.deleteSpeechProfile(termId);
        } else {
            mapper.upsertSpeechProfile(termId, definition.speechText());
        }
    }

    private MedicalTermContextMutationEntity toContextEntity(MedicalTermContextDefinition definition) {
        MedicalTermContextMutationEntity entity = new MedicalTermContextMutationEntity();
        entity.setTermId(definition.termId());
        entity.setDepartmentCode(definition.departmentCode());
        entity.setEnglishTerm(definition.englishTerm());
        entity.setAbbreviation(definition.abbreviation());
        entity.setChineseTranslation(definition.chineseTranslation());
        entity.setChineseDefinition(definition.chineseDefinition());
        entity.setMedicalSystem(definition.medicalSystem());
        entity.setTermTypeCode(definition.termTypeCode());
        entity.setDifferentiation(definition.differentiation());
        entity.setClinicalExample(definition.clinicalExample());
        entity.setClinicalExampleTranslation(definition.clinicalExampleTranslation());
        entity.setKeyPoints(definition.keyPoints());
        entity.setClinicalTip(definition.clinicalTip());
        entity.setSourceReference(definition.sourceReference());
        entity.setPronunciation(definition.pronunciation());
        entity.setDifficultyCode(definition.difficultyCode());
        entity.setCompoundTerm(definition.compoundTerm());
        entity.setEnabled(definition.enabled());
        return entity;
    }
}
