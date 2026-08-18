import type { MedicalDepartmentQuery, MedicalTermQuery } from '../entities/catalog-query';
import type { MedicalDepartment, MedicalDepartmentDraft } from '../entities/medical-department';
import type {
  MedicalTerm,
  MedicalTermContext,
  MedicalTermContextDraft,
  MedicalTermContextId,
  MedicalTermDetail,
  MedicalTermDraft,
  MedicalTermId,
  DepartmentCode,
} from '../entities/medical-term';
import type { Page } from '@/domain/shared/pagination';

/**
 * Defines the provider-neutral query port for canonical medical vocabulary administration.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
export interface MedicalCatalogRepository {
  findMedicalTerms(query: MedicalTermQuery): Promise<Page<MedicalTerm>>;
  findMedicalTermDetail(termId: MedicalTermId): Promise<MedicalTermDetail>;
  findMedicalDepartments(
    query: MedicalDepartmentQuery,
  ): Promise<Page<MedicalDepartment>>;
  createMedicalTerm(draft: MedicalTermDraft): Promise<MedicalTermDetail>;
  updateMedicalTerm(
    termId: MedicalTermId,
    draft: MedicalTermDraft,
  ): Promise<MedicalTermDetail>;
  deactivateMedicalTerm(termId: MedicalTermId): Promise<void>;
  activateMedicalTerm(termId: MedicalTermId): Promise<void>;
  createMedicalTermContext(
    draft: MedicalTermContextDraft,
  ): Promise<MedicalTermContext>;
  updateMedicalTermContext(
    contextId: MedicalTermContextId,
    draft: MedicalTermContextDraft,
  ): Promise<MedicalTermContext>;
  deactivateMedicalTermContext(contextId: MedicalTermContextId): Promise<void>;
  activateMedicalTermContext(contextId: MedicalTermContextId): Promise<void>;
  createMedicalDepartment(
    draft: MedicalDepartmentDraft,
  ): Promise<MedicalDepartment>;
  updateMedicalDepartment(
    departmentCode: DepartmentCode,
    draft: MedicalDepartmentDraft,
  ): Promise<MedicalDepartment>;
  deactivateMedicalDepartment(departmentCode: DepartmentCode): Promise<void>;
  activateMedicalDepartment(departmentCode: DepartmentCode): Promise<void>;
}
