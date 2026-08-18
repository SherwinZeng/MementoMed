import type { MedicalDepartmentQuery } from '@/domain/catalog/entities/catalog-query';
import type { MedicalDepartment } from '@/domain/catalog/entities/medical-department';
import type { MedicalCatalogRepository } from '@/domain/catalog/repositories/medical-catalog.repository';
import type { Page } from '@/domain/shared/pagination';

/**
 * Queries the curated medical department taxonomy and vocabulary coverage.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
export class ListMedicalDepartmentsUseCase {
  public constructor(private readonly repository: MedicalCatalogRepository) {}

  public execute(
    query: MedicalDepartmentQuery,
  ): Promise<Page<MedicalDepartment>> {
    return this.repository.findMedicalDepartments(query);
  }
}
