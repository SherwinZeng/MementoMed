<template>
  <ElContainer class="admin-shell">
    <ElAside class="admin-sidebar" width="var(--sidebar-width)">
      <MingmingBrand compact />

      <ElMenu
        class="admin-menu"
        :default-active="route.path"
        :default-openeds="['medical-content']"
        router
      >
        <ElMenuItem index="/">
          <ElIcon><Home /></ElIcon>
          <span>首页</span>
        </ElMenuItem>

        <ElSubMenu index="medical-content">
          <template #title>
            <ElIcon><BookOpenText /></ElIcon>
            <span>医学内容</span>
          </template>
          <ElMenuItem index="/medical-terms">
            <span>规范医学词条</span>
          </ElMenuItem>
          <ElMenuItem index="/medical-departments">
            <span>医学科室词库</span>
          </ElMenuItem>
        </ElSubMenu>

        <ElSubMenu index="learning-content">
          <template #title>
            <ElIcon><GraduationCap /></ElIcon>
            <span>教学与学习</span>
          </template>
          <ElMenuItem index="learning-plans" disabled>学习计划</ElMenuItem>
          <ElMenuItem index="memory-strategies" disabled>记忆策略</ElMenuItem>
        </ElSubMenu>

        <ElSubMenu index="ai-capabilities">
          <template #title>
            <ElIcon><Bot /></ElIcon>
            <span>AI 能力</span>
          </template>
          <ElMenuItem index="agent-runtime" disabled>Agent 运行</ElMenuItem>
          <ElMenuItem index="clinical-assistant" disabled>智能客服</ElMenuItem>
        </ElSubMenu>

        <ElSubMenu index="speech-assets">
          <template #title>
            <ElIcon><AudioLines /></ElIcon>
            <span>语音与资产</span>
          </template>
          <ElMenuItem index="speech-releases" disabled>语音发布</ElMenuItem>
          <ElMenuItem index="audio-assets" disabled>音频资产</ElMenuItem>
        </ElSubMenu>

        <ElSubMenu index="access-control">
          <template #title>
            <ElIcon><Users /></ElIcon>
            <span>用户与权限</span>
          </template>
          <ElMenuItem index="users" disabled>用户管理</ElMenuItem>
          <ElMenuItem index="permissions" disabled>权限策略</ElMenuItem>
        </ElSubMenu>

        <ElSubMenu index="system-governance">
          <template #title>
            <ElIcon><Settings2 /></ElIcon>
            <span>系统治理</span>
          </template>
          <ElMenuItem index="services" disabled>服务状态</ElMenuItem>
          <ElMenuItem index="audit" disabled>审计记录</ElMenuItem>
        </ElSubMenu>
      </ElMenu>

      <div class="admin-sidebar__mascot" aria-label="铭铭医学内容管理员">
        <MingmingPortrait variant="stage" alt="铭铭医学内容管理员" />
        <div>
          <strong>Mingming</strong>
          <span>医学内容管理员</span>
        </div>
      </div>

      <div class="admin-sidebar__footer">
        <div class="admin-session-status">
          <span></span>
          <div>
            <strong>铭铭管理员</strong>
            <small>ADMIN · 在线</small>
          </div>
        </div>
        <ElButton text class="admin-logout" @click="logout">
          <LogOut :size="15" />
          退出
        </ElButton>
      </div>
    </ElAside>

    <ElContainer class="admin-workspace">
      <ElHeader class="admin-topbar" height="58px">
        <div class="admin-topbar__breadcrumb">
          <span>{{ currentSection }}</span>
          <ChevronRight :size="14" />
          <strong>{{ route.meta.title }}</strong>
        </div>
        <div class="admin-topbar__right">
          <div class="admin-topbar__actions" aria-label="平台辅助入口">
            <ElPopover
              trigger="hover"
              placement="bottom-end"
              :width="390"
              :show-after="160"
              popper-class="admin-help-popover"
            >
              <template #reference>
                <ElButton text>
                  <CircleHelp :size="15" />
                  帮助中心
                </ElButton>
              </template>
              <section class="token-help" aria-label="管理 Token 获取步骤">
                <header>
                  <div><KeyRound :size="18" /></div>
                  <span>
                    <strong>如何获取管理 Token</strong>
                    <small>Gateway 白名单与双凭据校验</small>
                  </span>
                </header>
                <ol>
                  <li>
                    <span>1</span>
                    <p><strong>确认网关白名单</strong><small>当前访问来源必须已配置在 Gateway 的管理凭据白名单中。</small></p>
                  </li>
                  <li>
                    <span>2</span>
                    <p><strong>填写身份证号与管理密语</strong><small>在登录页提交两项凭据，前端不会保存或复制密语。</small></p>
                  </li>
                  <li>
                    <span>3</span>
                    <p><strong>由 Gateway 完成校验</strong><small>Gateway 验证来源和凭据后，Identity 才会签发 ADMIN Token。</small></p>
                  </li>
                  <li>
                    <span>4</span>
                    <p><strong>Token 自动写入</strong><small>签发成功后 Token 会直接进入只读框，再点击进入管理平台。</small></p>
                  </li>
                </ol>
              </section>
            </ElPopover>
            <ElButton text>
              <Bell :size="15" />
              消息
            </ElButton>
          </div>
          <div class="admin-topbar__identity">
            <div>
              <strong>铭铭</strong>
              <span>综合管理平台</span>
            </div>
            <div class="admin-topbar__avatar">
              <MingmingPortrait variant="avatar" alt="铭铭医生" />
            </div>
          </div>
        </div>
      </ElHeader>

      <ElMain class="admin-content">
        <RouterView />
      </ElMain>
    </ElContainer>
  </ElContainer>
</template>

<script setup lang="ts">
import {
  AudioLines,
  Bell,
  BookOpenText,
  Bot,
  ChevronRight,
  CircleHelp,
  GraduationCap,
  Home,
  KeyRound,
  LogOut,
  Settings2,
  Users,
} from '@lucide/vue';
import { computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';

import { useAdminContainer } from '@/bootstrap/admin-container';
import MingmingBrand from '@/presentation/components/MingmingBrand.vue';
import MingmingPortrait from '@/presentation/components/MingmingPortrait.vue';

const route = useRoute();
const router = useRouter();
const { session } = useAdminContainer();

const currentSection = computed(() =>
  route.path.startsWith('/medical-') ? '医学内容' : '综合管理平台',
);

async function logout(): Promise<void> {
  session.disconnect();
  await router.replace({ name: 'login' });
}
</script>

<style scoped>
.admin-shell {
  width: 100%;
  height: 100dvh;
  overflow: hidden;
  background: var(--paper);
}

.admin-sidebar {
  display: flex;
  height: 100%;
  flex-direction: column;
  overflow: hidden;
  padding: 20px 14px 14px;
  border-right: 1px solid #e6c7c4;
  background: #f2d5d3;
}

.admin-menu {
  flex: 1 1 auto;
  min-height: 0;
  margin-top: 24px;
  padding-right: 4px;
  overflow-x: hidden;
  overflow-y: auto;
  border-right: 0;
  background: transparent;
  scrollbar-color: rgba(169, 68, 80, 0.38) transparent;
  scrollbar-gutter: stable;
  scrollbar-width: thin;
}

.admin-menu::-webkit-scrollbar {
  width: 6px;
}

.admin-menu::-webkit-scrollbar-thumb {
  border-radius: 999px;
  background: rgba(169, 68, 80, 0.34);
}

.admin-menu::-webkit-scrollbar-track {
  background: transparent;
}

.admin-menu :deep(.el-menu) {
  background: transparent;
}

.admin-menu :deep(.el-menu-item),
.admin-menu :deep(.el-sub-menu__title) {
  height: 40px;
  margin: 1px 0;
  padding: 0 11px !important;
  border-radius: 8px;
  color: #674b4b;
  background: transparent;
  font-size: 14px;
  font-weight: 700;
  line-height: 40px;
  transition: color 150ms ease, background 150ms ease;
}

.admin-menu :deep(.el-menu-item:hover),
.admin-menu :deep(.el-sub-menu__title:hover) {
  color: var(--clinical-teal-strong);
  background: rgba(255, 255, 255, 0.34);
}

.admin-menu :deep(.el-menu-item.is-active) {
  color: #8f3d47;
  background: #ebbbb9;
  font-weight: 900;
}

.admin-menu :deep(.el-menu-item > .el-icon),
.admin-menu :deep(.el-sub-menu__title > .el-icon) {
  width: 18px;
  margin-right: 10px;
  color: #805f5d;
}

.admin-menu :deep(.el-sub-menu .el-menu-item) {
  min-width: 0;
  width: calc(100% - 22px);
  height: 34px;
  margin-left: 22px;
  padding: 0 12px 0 20px !important;
  font-size: 13px;
  line-height: 34px;
}

.admin-menu :deep(.el-menu-item.is-disabled) {
  opacity: 0.42;
}

.admin-sidebar__mascot {
  display: none;
  flex: 0 0 auto;
  margin-top: auto;
}

.admin-sidebar__mascot > :first-child {
  width: 100%;
  height: 184px;
  border-radius: 14px;
}

.admin-sidebar__mascot > div {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 9px 3px 3px;
}

.admin-sidebar__mascot strong,
.admin-sidebar__mascot span {
  display: block;
}

.admin-sidebar__mascot strong {
  color: var(--ink);
  font-size: 13px;
}

.admin-sidebar__mascot span {
  color: var(--ink-muted);
  font-size: 11px;
}

.admin-sidebar__footer {
  display: flex;
  flex: 0 0 auto;
  align-items: center;
  justify-content: space-between;
  margin-top: auto;
  padding: 12px 2px 0;
  border-top: 1px solid rgba(134, 87, 87, 0.17);
}

.admin-session-status {
  display: flex;
  align-items: center;
  gap: 9px;
}

.admin-session-status > span {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--success);
}

.admin-session-status strong,
.admin-session-status small {
  display: block;
}

.admin-session-status strong {
  color: var(--ink);
  font-size: 12px;
}

.admin-session-status small {
  margin-top: 1px;
  color: var(--ink-muted);
  font-size: 10px;
  letter-spacing: 0.05em;
}

.admin-logout {
  padding: 5px 8px;
  color: var(--ink-muted);
  font-size: 12px;
}

.admin-workspace {
  min-width: 0;
  min-height: 0;
  overflow: hidden;
}

.admin-topbar {
  display: flex;
  flex: 0 0 58px;
  align-items: center;
  justify-content: space-between;
  padding: 0 26px;
  border-bottom: 1px solid var(--outline);
  background: rgba(255, 253, 251, 0.96);
}

.admin-topbar__breadcrumb {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--ink-muted);
  font-size: 13px;
}

.admin-topbar__breadcrumb strong {
  color: var(--ink-secondary);
  font-weight: 800;
}

.admin-topbar__right,
.admin-topbar__actions {
  display: flex;
  align-items: center;
}

.admin-topbar__right {
  gap: 22px;
}

.admin-topbar__actions {
  gap: 2px;
}

.admin-topbar__actions :deep(.el-button) {
  gap: 6px;
  color: var(--ink-secondary);
  font-size: 12px;
}

.admin-topbar__identity {
  display: flex;
  align-items: center;
  gap: 9px;
  text-align: right;
}

.admin-topbar__identity strong,
.admin-topbar__identity span {
  display: block;
}

.admin-topbar__identity strong {
  color: var(--ink);
  font-size: 13px;
}

.admin-topbar__identity span {
  color: var(--ink-muted);
  font-size: 10px;
}

.admin-topbar__avatar {
  width: 36px;
  height: 36px;
  flex: 0 0 auto;
}

.admin-content {
  min-height: 0;
  overflow: hidden;
  padding: 22px 26px 24px;
}

@media (min-height: 900px) {
  .admin-sidebar__mascot {
    display: block;
  }

  .admin-sidebar__footer {
    margin-top: 12px;
  }
}

@media (max-height: 760px) {
  .admin-content {
    padding-top: 13px;
    padding-bottom: 13px;
  }
}

:global(.admin-help-popover.el-popper) {
  padding: 0;
  overflow: hidden;
  border-color: #e8c8c6;
  border-radius: 14px;
  background: #fffdfb;
  box-shadow: 0 18px 48px rgba(112, 65, 66, 0.16);
}

.token-help {
  padding: 18px;
}

.token-help header,
.token-help li {
  display: flex;
  align-items: flex-start;
}

.token-help header {
  gap: 11px;
  padding-bottom: 14px;
  border-bottom: 1px solid var(--outline);
}

.token-help header > div {
  display: grid;
  width: 36px;
  height: 36px;
  flex: 0 0 auto;
  place-items: center;
  border-radius: 10px;
  color: var(--clinical-teal-strong);
  background: #fff0ef;
}

.token-help header strong,
.token-help header small,
.token-help li strong,
.token-help li small {
  display: block;
}

.token-help header strong {
  color: var(--ink);
  font-size: 16px;
}

.token-help header small {
  margin-top: 3px;
  color: var(--ink-muted);
  font-size: 12px;
}

.token-help ol {
  display: grid;
  gap: 12px;
  margin: 14px 0 0;
  padding: 0;
  list-style: none;
}

.token-help li {
  gap: 10px;
}

.token-help li > span {
  display: grid;
  width: 24px;
  height: 24px;
  flex: 0 0 auto;
  place-items: center;
  border: 1px solid #e9c1c0;
  border-radius: 50%;
  color: #a94450;
  background: #fff5f3;
  font-size: 12px;
  font-weight: 900;
}

.token-help li p {
  margin: 0;
}

.token-help li strong {
  color: var(--ink-secondary);
  font-size: 13px;
}

.token-help li small {
  margin-top: 2px;
  color: var(--ink-muted);
  font-size: 12px;
  line-height: 1.5;
}
</style>
