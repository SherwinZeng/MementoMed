import type { DepartmentCode } from './medical-term';
import type { PageRequest } from '@/domain/shared/pagination';

export type EnabledFilter = 'ALL' | 'ENABLED' | 'DISABLED';

export interface MedicalTermQuery extends PageRequest {
  readonly keyword?: string;
  readonly departmentCode?: DepartmentCode;
  readonly enabled?: boolean;
}

export interface MedicalDepartmentQuery extends PageRequest {
  readonly keyword?: string;
  readonly enabled?: boolean;
}
