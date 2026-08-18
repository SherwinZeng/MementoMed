import { describe, expect, expectTypeOf, it } from 'vitest';

import type {
  Brand,
  DeepReadonly,
  RequireAtLeastOne,
  SerializableQuery,
} from '@/core/types/type-toolkit';

describe('administration type toolkit', () => {
  it('keeps branded identifiers and recursive read models distinct', () => {
    type TermId = Brand<number, 'MedicalTermId'>;
    type DepartmentCode = Brand<string, 'DepartmentCode'>;
    type ReadModel = DeepReadonly<{
      id: TermId;
      departments: { code: DepartmentCode }[];
    }>;

    expectTypeOf<TermId>().not.toEqualTypeOf<number>();
    expectTypeOf<DepartmentCode>().not.toEqualTypeOf<string>();
    expectTypeOf<ReadModel['departments']>().toEqualTypeOf<
      readonly { readonly code: DepartmentCode }[]
    >();
    expect(true).toBe(true);
  });

  it('derives mutually constrained filters and serializable query shapes', () => {
    type Selection = RequireAtLeastOne<{
      termId?: number;
      departmentCode?: string;
    }>;
    type Query = SerializableQuery<{
      pageNumber: number;
      pageSize: number;
      keyword?: string;
      enabled?: boolean;
    }>;

    expectTypeOf<{ termId: number }>().toMatchTypeOf<Selection>();
    expectTypeOf<{
      pageNumber: number;
      pageSize: number;
      enabled?: boolean;
    }>().toMatchTypeOf<Query>();
    expect(true).toBe(true);
  });
});
