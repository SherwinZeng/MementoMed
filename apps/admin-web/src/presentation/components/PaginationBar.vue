<template>
  <footer class="pagination-bar">
    <div class="pagination-bar__summary">
      共 <strong>{{ totalElements.toLocaleString('zh-CN') }}</strong> 条，
      第 {{ pageNumber }} / {{ Math.max(totalPages, 1) }} 页
    </div>
    <label class="pagination-bar__size">
      每页
      <select
        class="field-control"
        :value="pageSize"
        @change="changePageSize"
      >
        <option v-for="size in ADMIN_PAGE_SIZE_OPTIONS" :key="size" :value="size">
          {{ size }}
        </option>
      </select>
    </label>
    <div class="pagination-bar__controls">
      <button
        type="button"
        class="button-ghost"
        :disabled="pageNumber <= 1"
        aria-label="上一页"
        @click="$emit('page-change', pageNumber - 1)"
      >
        <ChevronLeft :size="17" />
      </button>
      <button
        v-for="page in visiblePages"
        :key="page"
        type="button"
        class="pagination-bar__page"
        :class="{ 'pagination-bar__page--active': page === pageNumber }"
        @click="$emit('page-change', page)"
      >
        {{ page }}
      </button>
      <button
        type="button"
        class="button-ghost"
        :disabled="pageNumber >= totalPages"
        aria-label="下一页"
        @click="$emit('page-change', pageNumber + 1)"
      >
        <ChevronRight :size="17" />
      </button>
    </div>
  </footer>
</template>

<script setup lang="ts">
import { ChevronLeft, ChevronRight } from '@lucide/vue';
import { computed } from 'vue';

import {
  ADMIN_PAGE_SIZE_OPTIONS,
  type AdminPageSize,
} from '@/domain/shared/pagination';

const props = defineProps<{
  pageNumber: number;
  pageSize: AdminPageSize;
  totalElements: number;
  totalPages: number;
}>();

const emit = defineEmits<{
  'page-change': [pageNumber: number];
  'page-size-change': [pageSize: AdminPageSize];
}>();

const visiblePages = computed(() => {
  const start = Math.max(
    1,
    Math.min(props.pageNumber - 2, Math.max(props.totalPages - 4, 1)),
  );
  const end = Math.min(props.totalPages, start + 4);
  return Array.from({ length: Math.max(end - start + 1, 0) }, (_, index) =>
    start + index,
  );
});

function changePageSize(event: Event): void {
  const value = Number((event.target as HTMLSelectElement).value);
  if (ADMIN_PAGE_SIZE_OPTIONS.includes(value as AdminPageSize)) {
    emit('page-size-change', value as AdminPageSize);
  }
}
</script>

<style scoped>
.pagination-bar {
  display: flex;
  min-height: 66px;
  align-items: center;
  gap: 20px;
  padding: 11px 14px;
  border-top: 1px solid var(--outline);
  color: var(--ink-muted);
  background: var(--paper-soft);
  font-size: 13px;
}

.pagination-bar__summary {
  margin-right: auto;
}

.pagination-bar__summary strong {
  color: var(--ink);
}

.pagination-bar__size,
.pagination-bar__controls {
  display: flex;
  align-items: center;
  gap: 7px;
}

.pagination-bar__size .field-control {
  min-height: 34px;
  padding: 0 28px 0 9px;
}

.pagination-bar__controls .button-ghost {
  min-width: 34px;
  min-height: 34px;
  padding: 0;
}

.pagination-bar__controls button:disabled {
  cursor: not-allowed;
  opacity: 0.35;
}

.pagination-bar__page {
  width: 34px;
  height: 34px;
  border: 1px solid transparent;
  border-radius: 8px;
  color: var(--ink-secondary);
  background: transparent;
  font-size: 13px;
  font-weight: 900;
}

.pagination-bar__page:hover,
.pagination-bar__page--active {
  border-color: var(--clinical-teal-border);
  color: var(--clinical-teal);
  background: var(--clinical-teal-soft);
}
</style>
