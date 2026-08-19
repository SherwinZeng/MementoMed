<template>
  <section class="home-page">
    <div class="home-hero">
      <div class="home-hero__copy">
        <div class="home-hero__badge">
          <Sparkles :size="15" />
          MEMENTO MED COMMAND CENTER
        </div>
        <h1>欢迎回来，铭铭</h1>
        <p>从一个清晰入口管理医学内容、AI 能力、语音资产与服务治理。</p>

        <div class="home-hero__actions">
          <ElButton type="primary" size="large" @click="openTerms">
            进入医学内容
            <ArrowRight :size="16" />
          </ElButton>
          <ElButton size="large" @click="loadDashboard">
            <RefreshCw :size="16" />
            刷新数据
          </ElButton>
        </div>

        <div class="home-hero__status">
          <span>Gateway 在线</span>
          <span>Admin 在线</span>
          <span>Workflow 在线</span>
        </div>
      </div>

      <div class="mingming-stage" aria-label="铭铭医生动画">
        <MingmingPortrait class="mingming-stage__mascot" variant="stage" alt="铭铭医生" />
        <div class="mingming-stage__message">系统运行正常</div>
      </div>
    </div>

    <div class="home-modules">
      <article
        v-for="module in modules"
        :key="module.title"
        class="home-module"
        :class="{ 'home-module--available': module.available }"
        @click="module.action?.()"
      >
        <div class="home-module__icon">
          <component :is="module.icon" :size="21" />
        </div>
        <div>
          <span>{{ module.eyebrow }}</span>
          <strong>{{ module.title }}</strong>
        </div>
        <div class="home-module__value">
          <template v-if="module.value !== null">
            <strong>{{ module.value.toLocaleString('zh-CN') }}</strong>
            <small>{{ module.unit }}</small>
          </template>
          <small v-else>即将接入</small>
        </div>
        <ArrowUpRight v-if="module.available" :size="17" class="home-module__arrow" />
      </article>
    </div>
  </section>
</template>

<script setup lang="ts">
import {
  ArrowRight,
  ArrowUpRight,
  AudioLines,
  BookOpenText,
  Bot,
  RefreshCw,
  ShieldCheck,
  Sparkles,
} from '@lucide/vue';
import { computed, onMounted, shallowRef } from 'vue';
import { useRouter } from 'vue-router';

import type { CatalogDashboardSnapshot } from '@/application/catalog/load-catalog-dashboard.use-case';
import { useAdminContainer } from '@/bootstrap/admin-container';
import MingmingPortrait from '@/presentation/components/MingmingPortrait.vue';
import {
  toQueryFailure,
  type AsyncQueryState,
} from '@/presentation/stores/async-query-state';

const router = useRouter();
const { loadCatalogDashboard } = useAdminContainer();
const state = shallowRef<AsyncQueryState<CatalogDashboardSnapshot>>({ status: 'idle' });

const modules = computed(() => {
  const data = state.value.status === 'success' ? state.value.data : null;
  return [
    {
      eyebrow: 'MEDICAL CONTENT',
      title: '医学内容',
      icon: BookOpenText,
      value: data?.canonicalTermCount ?? 0,
      unit: '规范词条',
      available: true,
      action: openTerms,
    },
    {
      eyebrow: 'AI CAPABILITY',
      title: 'AI 能力',
      icon: Bot,
      value: null,
      unit: '',
      available: false,
      action: undefined,
    },
    {
      eyebrow: 'SPEECH ASSET',
      title: '语音与资产',
      icon: AudioLines,
      value: null,
      unit: '',
      available: false,
      action: undefined,
    },
    {
      eyebrow: 'GOVERNANCE',
      title: '系统治理',
      icon: ShieldCheck,
      value: data?.enabledDepartmentCount ?? 0,
      unit: '启用科室',
      available: false,
      action: undefined,
    },
  ] as const;
});

async function loadDashboard(): Promise<void> {
  state.value = { status: 'loading' };
  try {
    state.value = {
      status: 'success',
      data: await loadCatalogDashboard.execute(),
    };
  } catch (error) {
    state.value = { status: 'error', error: toQueryFailure(error) };
  }
}

function openTerms(): void {
  void router.push({ name: 'medical-terms' });
}

onMounted(loadDashboard);
</script>

<style scoped>
.home-page {
  display: grid;
  height: 100%;
  min-height: 0;
  gap: 16px;
  overflow: hidden;
  grid-template-rows: minmax(0, 1fr) 136px;
}

.home-hero {
  display: grid;
  min-height: 0;
  overflow: hidden;
  border: 1px solid var(--outline);
  border-radius: 18px;
  background: var(--paper-raised);
  box-shadow: var(--shadow-card);
  grid-template-columns: minmax(430px, 1.12fr) minmax(300px, 0.88fr);
}

.home-hero__copy {
  display: flex;
  align-items: flex-start;
  justify-content: center;
  flex-direction: column;
  padding: clamp(32px, 4vw, 68px);
}

.home-hero__badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: var(--clinical-teal);
  font-size: 12px;
  font-weight: 900;
  letter-spacing: 0.12em;
}

.home-hero h1 {
  margin: 20px 0 0;
  color: var(--ink);
  font-size: clamp(38px, 4vw, 60px);
  font-weight: 900;
  letter-spacing: -0.05em;
  line-height: 1.05;
}

.home-hero__copy > p {
  max-width: 520px;
  margin: 16px 0 0;
  color: var(--ink-secondary);
  font-size: 17px;
  line-height: 1.75;
}

.home-hero__actions {
  display: flex;
  gap: 10px;
  margin-top: 30px;
}

.home-hero__status {
  display: flex;
  gap: 22px;
  margin-top: 30px;
  color: var(--ink-muted);
  font-size: 12px;
  font-weight: 800;
}

.mingming-stage {
  position: relative;
  min-height: 0;
  overflow: hidden;
  padding: 28px 28px 24px 0;
  background: #fff9f6 url('/assets/brand/mingming_blush_floral.png') center / cover no-repeat;
}

.mingming-stage__mascot {
  width: 100%;
  height: 100%;
  animation: mascot-float 4s ease-in-out infinite;
}

.mingming-stage__message {
  position: absolute;
  right: 42px;
  bottom: 38px;
  padding: 8px 12px;
  border: 1px solid #d7e7d8;
  border-radius: 999px;
  color: #4d855c;
  background: rgba(247, 253, 247, 0.92);
  font-size: 12px;
  font-weight: 800;
}

.home-modules {
  display: grid;
  min-height: 0;
  gap: 12px;
  grid-template-columns: repeat(4, minmax(0, 1fr));
}

.home-module {
  position: relative;
  display: grid;
  min-width: 0;
  align-items: center;
  gap: 11px;
  padding: 16px;
  overflow: hidden;
  border: 1px solid var(--outline);
  border-radius: 14px;
  background: var(--paper-raised);
  grid-template-columns: auto minmax(0, 1fr) auto;
  transition: 180ms ease;
}

.home-module--available {
  cursor: pointer;
}

.home-module--available:hover {
  border-color: var(--clinical-teal-border);
  background: #fff6f4;
  transform: translateY(-2px);
}

.home-module__icon {
  display: grid;
  width: 42px;
  height: 42px;
  place-items: center;
  border-radius: 12px;
  color: var(--clinical-teal);
  background: var(--clinical-teal-soft);
}

.home-module span,
.home-module strong,
.home-module small {
  display: block;
}

.home-module > div:nth-child(2) span {
  color: var(--ink-muted);
  font-size: 11px;
  font-weight: 900;
  letter-spacing: 0.08em;
}

.home-module > div:nth-child(2) strong {
  margin-top: 4px;
  color: var(--ink);
  font-size: 16px;
}

.home-module__value {
  padding-right: 8px;
  text-align: right;
}

.home-module__value strong {
  color: var(--clinical-teal);
  font-size: 20px;
}

.home-module__value small {
  color: var(--ink-muted);
  font-size: 11px;
}

.home-module__arrow {
  position: absolute;
  top: 12px;
  right: 12px;
  color: var(--clinical-teal);
  opacity: 0.48;
}

@keyframes mascot-float {
  0%,
  100% { transform: translateY(0); }
  50% { transform: translateY(-8px); }
}

@media (prefers-reduced-motion: reduce) {
  .mingming-stage__mascot {
    animation: none;
  }
}
</style>
