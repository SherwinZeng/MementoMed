import type { DeepReadonly } from '@/core/types/type-toolkit';

import type { DepartmentCode } from './medical-term';

/**
 * Represents one curated medical department and its current vocabulary coverage.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
export interface MedicalDepartment {
  readonly code: DepartmentCode;
  readonly chineseName: string;
  readonly englishName: string;
  readonly displayOrder: number;
  readonly enabled: boolean;
  readonly canonicalTermCount: number;
  readonly contextCount: number;
  readonly createdAt: string;
  readonly updatedAt: string;
}

export type ReadonlyMedicalDepartment = DeepReadonly<MedicalDepartment>;

export interface MedicalDepartmentDraft {
  readonly code: DepartmentCode;
  readonly chineseName: string;
  readonly englishName: string;
  readonly displayOrder: number;
  readonly enabled: boolean;
}
