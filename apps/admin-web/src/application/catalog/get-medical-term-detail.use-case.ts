import type {
  MedicalTermDetail,
  MedicalTermId,
} from '@/domain/catalog/entities/medical-term';
import type { MedicalCatalogRepository } from '@/domain/catalog/repositories/medical-catalog.repository';

/**
 * Loads every canonical, speech-profile, and clinical-context field for one medical term.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
export class GetMedicalTermDetailUseCase {
  public constructor(private readonly repository: MedicalCatalogRepository) {}

  public execute(termId: MedicalTermId): Promise<MedicalTermDetail> {
    return this.repository.findMedicalTermDetail(termId);
  }
}
