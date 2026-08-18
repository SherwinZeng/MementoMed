import type { DeepReadonly } from '@/core/types/type-toolkit';

export const ADMIN_PAGE_SIZE_OPTIONS = [8, 10, 12, 20, 50, 100] as const;

export type AdminPageSize = (typeof ADMIN_PAGE_SIZE_OPTIONS)[number];

export interface PageRequest {
  readonly pageNumber: number;
  readonly pageSize: AdminPageSize;
}

export interface Page<Item> {
  readonly items: readonly DeepReadonly<Item>[];
  readonly pageNumber: number;
  readonly pageSize: number;
  readonly totalElements: number;
  readonly totalPages: number;
}

export function clampPageNumber(pageNumber: number, totalPages: number): number {
  if (!Number.isFinite(pageNumber) || pageNumber < 1) {
    return 1;
  }
  return Math.min(Math.trunc(pageNumber), Math.max(totalPages, 1));
}
