<template>
  <main class="not-found medical-grid">
    <div class="surface-card">
      <div><FileQuestion :size="28" /></div>
      <p class="eyebrow">404 · NOT FOUND</p>
      <h1>这个管理页面不存在</h1>
      <p>返回首页，继续使用 Memento Med 综合管理平台。</p>
      <RouterLink :to="{ name: 'dashboard' }" class="button-primary">
        <ArrowLeft :size="16" />
        返回管理工作台
      </RouterLink>
    </div>
  </main>
</template>

<script setup lang="ts">
import { ArrowLeft, FileQuestion } from '@lucide/vue';
import { RouterLink } from 'vue-router';
</script>

<style scoped>
.not-found {
  display: grid;
  height: 100%;
  overflow: hidden;
  place-items: center;
}

.not-found > div {
  width: 460px;
  padding: 42px;
  text-align: center;
}

.not-found > div > div {
  display: grid;
  width: 58px;
  height: 58px;
  margin: 0 auto 18px;
  place-items: center;
  border-radius: 15px;
  color: var(--clinical-teal);
  background: var(--clinical-teal-soft);
}

.not-found h1 {
  margin: 9px 0 0;
  font-size: 27px;
}

.not-found > div > p:not(.eyebrow) {
  margin: 12px 0 22px;
  color: var(--ink-secondary);
}
</style>
