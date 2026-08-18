import type { MedicalDepartment } from '@/domain/catalog/entities/medical-department';
import type { MedicalCatalogRepository } from '@/domain/catalog/repositories/medical-catalog.repository';

export interface CatalogDashboardSnapshot {
  readonly canonicalTermCount: number;
  readonly departmentCount: number;
  readonly enabledDepartmentCount: number;
  readonly contextCount: number;
  readonly departments: readonly MedicalDepartment[];
}

/**
 * Aggregates the lightweight medical catalog measures required by the administration dashboard.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
export class LoadCatalogDashboardUseCase {
  public constructor(private readonly repository: MedicalCatalogRepository) {}

  public async execute(): Promise<CatalogDashboardSnapshot> {
    const [termPage, departmentPage] = await Promise.all([
      this.repository.findMedicalTerms({ pageNumber: 1, pageSize: 10 }),
      this.repository.findMedicalDepartments({ pageNumber: 1, pageSize: 100 }),
    ]);

    return {
      canonicalTermCount: termPage.totalElements,
      departmentCount: departmentPage.totalElements,
      enabledDepartmentCount: departmentPage.items.filter(
        (department) => department.enabled,
      ).length,
      contextCount: departmentPage.items.reduce(
        (total, department) => total + department.contextCount,
        0,
      ),
      departments: departmentPage.items,
    };
  }
}
