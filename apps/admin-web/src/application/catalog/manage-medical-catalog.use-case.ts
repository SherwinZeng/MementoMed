import type {
  MedicalDepartment,
  MedicalDepartmentDraft,
} from '@/domain/catalog/entities/medical-department';
import type {
  DepartmentCode,
  MedicalTermContext,
  MedicalTermContextDraft,
  MedicalTermContextId,
  MedicalTermDetail,
  MedicalTermDraft,
  MedicalTermId,
} from '@/domain/catalog/entities/medical-term';
import type { MedicalCatalogRepository } from '@/domain/catalog/repositories/medical-catalog.repository';

/**
 * Coordinates canonical term, clinical vocabulary, and department administration mutations.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
export class ManageMedicalCatalogUseCase {
  public constructor(private readonly repository: MedicalCatalogRepository) {}

  public createTerm(draft: MedicalTermDraft): Promise<MedicalTermDetail> {
    return this.repository.createMedicalTerm(draft);
  }

  public updateTerm(
    termId: MedicalTermId,
    draft: MedicalTermDraft,
  ): Promise<MedicalTermDetail> {
    return this.repository.updateMedicalTerm(termId, draft);
  }

  public deactivateTerm(termId: MedicalTermId): Promise<void> {
    return this.repository.deactivateMedicalTerm(termId);
  }

  public activateTerm(termId: MedicalTermId): Promise<void> {
    return this.repository.activateMedicalTerm(termId);
  }

  public createContext(
    draft: MedicalTermContextDraft,
  ): Promise<MedicalTermContext> {
    return this.repository.createMedicalTermContext(draft);
  }

  public updateContext(
    contextId: MedicalTermContextId,
    draft: MedicalTermContextDraft,
  ): Promise<MedicalTermContext> {
    return this.repository.updateMedicalTermContext(contextId, draft);
  }

  public deactivateContext(contextId: MedicalTermContextId): Promise<void> {
    return this.repository.deactivateMedicalTermContext(contextId);
  }

  public activateContext(contextId: MedicalTermContextId): Promise<void> {
    return this.repository.activateMedicalTermContext(contextId);
  }

  public createDepartment(
    draft: MedicalDepartmentDraft,
  ): Promise<MedicalDepartment> {
    return this.repository.createMedicalDepartment(draft);
  }

  public updateDepartment(
    code: DepartmentCode,
    draft: MedicalDepartmentDraft,
  ): Promise<MedicalDepartment> {
    return this.repository.updateMedicalDepartment(code, draft);
  }

  public deactivateDepartment(code: DepartmentCode): Promise<void> {
    return this.repository.deactivateMedicalDepartment(code);
  }

  public activateDepartment(code: DepartmentCode): Promise<void> {
    return this.repository.activateMedicalDepartment(code);
  }
}
