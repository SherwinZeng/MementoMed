<template>
  <div class="feedback surface-card" :class="`feedback--${state}`">
    <component :is="icon" :size="25" stroke-width="1.9" aria-hidden="true" />
    <div>
      <strong>{{ title }}</strong>
      <p>{{ description }}</p>
      <p v-if="traceId" class="feedback__trace mono">Trace: {{ traceId }}</p>
    </div>
    <button
      v-if="state === 'error' && retryable"
      type="button"
      class="button-secondary"
      @click="$emit('retry')"
    >
      <RefreshCw :size="15" />
      重新加载
    </button>
  </div>
</template>

<script setup lang="ts">
import { AlertTriangle, Database, LoaderCircle, RefreshCw } from '@lucide/vue';
import { computed } from 'vue';

const props = withDefaults(
  defineProps<{
    state: 'empty' | 'error' | 'loading';
    title: string;
    description: string;
    retryable?: boolean;
    traceId?: string | undefined;
  }>(),
  { retryable: true },
);

defineEmits<{ retry: [] }>();

const icon = computed(() => {
  if (props.state === 'loading') return LoaderCircle;
  if (props.state === 'empty') return Database;
  return AlertTriangle;
});
</script>

<style scoped>
.feedback {
  display: flex;
  min-height: 124px;
  align-items: center;
  gap: 15px;
  padding: 22px;
  color: var(--ink-secondary);
}

.feedback--loading > svg {
  animation: rotate 900ms linear infinite;
}

.feedback--error > svg {
  color: var(--danger);
}

.feedback > div {
  min-width: 0;
  flex: 1;
}

.feedback strong {
  color: var(--ink);
  font-size: 16px;
}

.feedback p {
  margin: 5px 0 0;
  color: var(--ink-muted);
  font-size: 14px;
}

.feedback__trace {
  color: var(--clinical-teal) !important;
}

@keyframes rotate {
  to {
    transform: rotate(360deg);
  }
}
</style>
