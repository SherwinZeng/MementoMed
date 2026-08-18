<template>
  <span class="status-pill" :class="`status-pill--${tone}`">
    <span class="status-pill__dot" aria-hidden="true"></span>
    <slot>{{ label }}</slot>
  </span>
</template>

<script setup lang="ts">
withDefaults(
  defineProps<{
    label?: string;
    tone?: 'danger' | 'neutral' | 'success' | 'warning';
  }>(),
  { label: '', tone: 'neutral' },
);
</script>

<style scoped>
.status-pill {
  display: inline-flex;
  min-height: 27px;
  align-items: center;
  gap: 7px;
  padding: 0 9px;
  border: 1px solid var(--outline);
  border-radius: 999px;
  color: var(--ink-secondary);
  background: rgba(127, 155, 162, 0.08);
  font-size: 13px;
  font-weight: 900;
  white-space: nowrap;
}

.status-pill__dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: currentColor;
}

.status-pill--success {
  border-color: rgba(87, 213, 163, 0.25);
  color: var(--success);
  background: rgba(87, 213, 163, 0.08);
}

.status-pill--warning {
  border-color: rgba(247, 199, 107, 0.26);
  color: var(--warning);
  background: rgba(247, 199, 107, 0.08);
}

.status-pill--danger {
  border-color: rgba(255, 139, 137, 0.26);
  color: var(--danger);
  background: rgba(255, 139, 137, 0.08);
}
</style>
