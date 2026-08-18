<template>
  <header class="page-header">
    <div>
      <p class="eyebrow">{{ eyebrow }}</p>
      <h1>{{ title }}</h1>
      <p v-if="description" class="page-header__description">{{ description }}</p>
    </div>
    <div v-if="$slots.actions" class="page-header__actions">
      <slot name="actions" />
    </div>
  </header>
</template>

<script setup lang="ts">
defineProps<{
  eyebrow: string;
  title: string;
  description?: string;
}>();
</script>

<style scoped>
.page-header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 30px;
  margin-bottom: 24px;
}

.page-header h1 {
  margin: 7px 0 0;
  color: var(--ink);
  font-size: 31px;
  font-weight: 900;
  letter-spacing: -0.035em;
  line-height: 1.15;
}

.page-header__description {
  max-width: 760px;
  margin: 9px 0 0;
  color: var(--ink-secondary);
  font-size: 14px;
}

.page-header__actions {
  display: flex;
  align-items: center;
  gap: 10px;
}
</style>
