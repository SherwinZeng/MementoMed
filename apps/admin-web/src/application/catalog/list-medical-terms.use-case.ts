import type { MedicalTermQuery } from '@/domain/catalog/entities/catalog-query';
import type { MedicalTerm } from '@/domain/catalog/entities/medical-term';
import type { MedicalCatalogRepository } from '@/domain/catalog/repositories/medical-catalog.repository';
import type { Page } from '@/domain/shared/pagination';

/**
 * Queries canonical medical terms while preserving global term deduplication.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
export class ListMedicalTermsUseCase {
  public constructor(private readonly repository: MedicalCatalogRepository) {}

  public execute(query: MedicalTermQuery): Promise<Page<MedicalTerm>> {
    return this.repository.findMedicalTerms(query);
  }
}
