<template>
  <div class="mingming-brand" :class="{ 'mingming-brand--compact': compact }">
    <div class="mingming-brand__portrait">
      <MingmingPortrait variant="badge" alt="Memento Med 铭铭医生" />
    </div>
    <div>
      <p class="mingming-brand__name">Memento Med</p>
      <p class="mingming-brand__caption">综合管理平台</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import MingmingPortrait from '@/presentation/components/MingmingPortrait.vue';

withDefaults(defineProps<{ compact?: boolean }>(), { compact: false });
</script>

<style scoped>
.mingming-brand {
  display: flex;
  align-items: center;
  gap: 12px;
}

.mingming-brand__portrait {
  width: 52px;
  height: 52px;
  flex: 0 0 auto;
}

.mingming-brand__name,
.mingming-brand__caption {
  margin: 0;
}

.mingming-brand__name {
  color: var(--ink);
  font-size: 18px;
  font-weight: 900;
  letter-spacing: -0.02em;
}

.mingming-brand__caption {
  margin-top: 2px;
  color: var(--ink-muted);
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.08em;
}

.mingming-brand--compact .mingming-brand__portrait {
  width: 42px;
  height: 42px;
  border-radius: 11px;
}
</style>
