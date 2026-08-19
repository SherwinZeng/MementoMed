<template>
  <main class="login-page medical-grid">
    <section class="login-page__panel surface-card">
      <div class="login-page__brand-column">
        <MingmingBrand />
        <div class="login-page__message">
          <p class="eyebrow">MEMENTO MED COMMAND CENTER</p>
          <h1>一个入口，管理整个<br /><span>Memento Med</span></h1>
          <p class="login-page__description">
            统一承载医学内容、用户与权限、AI 能力、语音资产和服务运行管理。
            当前已接入医学词库，后续能力沿同一管理架构持续扩展。
          </p>
          <div class="login-page__scope" aria-label="综合管理能力">
            <span>医学内容</span>
            <span>用户与权限</span>
            <span>AI 与语音</span>
            <span>服务治理</span>
          </div>
        </div>
        <div class="login-page__route">
          <span>Admin Web</span>
          <i></i>
          <span>Gateway</span>
          <i></i>
          <span>Services</span>
          <i></i>
          <span>Data</span>
        </div>
        <div class="login-page__doctor-stage" aria-hidden="true">
          <MingmingPortrait class="login-page__doctor" variant="stage" alt="" />
        </div>
      </div>

      <form class="login-page__form" @submit.prevent="authenticate">
        <div class="login-page__form-heading">
          <div class="login-page__lock"><ShieldCheck :size="24" /></div>
          <div>
            <p class="eyebrow">ADMIN SESSION</p>
            <h2>验证管理身份</h2>
          </div>
        </div>

        <p class="login-page__hint">
          只有网关白名单内的来源才能提交管理凭据。网关验证身份证凭据和密语后，
          Identity 才会签发客户端类型为 <strong>ADMIN</strong> 的访问令牌。
        </p>

        <section class="login-page__token-request" aria-labelledby="admin-token-request-title">
          <div class="login-page__section-heading">
            <div>
              <p class="eyebrow">GATEWAY ALLOWLIST</p>
              <h3 id="admin-token-request-title">获取管理 Token</h3>
            </div>
            <span>双凭据校验</span>
          </div>

          <label class="field-label">
            身份证号
            <div class="login-page__credential-field">
              <CreditCard :size="17" />
              <input
                v-model="identityCredential"
                class="field-control"
                type="text"
                inputmode="text"
                maxlength="18"
                autocomplete="off"
                spellcheck="false"
                placeholder="请输入 18 位身份证号"
                :disabled="tokenRequesting || submitting"
                @keydown.enter.prevent="requestAdminToken"
              />
            </div>
          </label>

          <label class="field-label">
            管理端密语
            <div class="login-page__credential-field">
              <LockKeyhole :size="17" />
              <input
                v-model="passphrase"
                class="field-control"
                type="password"
                autocomplete="off"
                spellcheck="false"
                placeholder="请输入管理端密语"
                :disabled="tokenRequesting || submitting"
                @keydown.enter.prevent="requestAdminToken"
              />
            </div>
          </label>

          <div class="login-page__feedback" aria-live="polite">
            <div
              v-if="tokenErrorMessage || errorMessage"
              class="login-page__error"
              role="alert"
            >
              <CircleAlert :size="17" />
              <span>{{ tokenErrorMessage || errorMessage }}</span>
            </div>
            <div v-else-if="tokenIssued" class="login-page__success" role="status">
              <ShieldCheck :size="17" />
              <span>Token 已安全写入，可以进入管理平台。</span>
            </div>
            <div v-else class="login-page__feedback-idle">
              <LockKeyhole :size="15" />
              <span>凭据只在 Gateway 内校验，不会进入业务服务。</span>
            </div>
          </div>

          <button
            type="button"
            class="button-ghost login-page__request-token"
            :disabled="
              tokenRequesting ||
              submitting ||
              identityCredential.trim().length === 0 ||
              passphrase.length === 0
            "
            @click="requestAdminToken"
          >
            <LoaderCircle v-if="tokenRequesting" class="login-page__spinner" :size="17" />
            <KeyRound v-else :size="17" />
            {{ tokenRequesting ? '网关正在验证凭据' : '通过网关获取 Token' }}
          </button>
        </section>

        <label class="field-label">
          管理访问令牌（只读）
          <div class="login-page__token-field">
            <KeyRound :size="17" />
            <input
              v-model="accessToken"
              class="field-control"
              type="password"
              readonly
              autocomplete="off"
              spellcheck="false"
              placeholder="凭据验证成功后自动写入"
              @copy.prevent
              @cut.prevent
              @contextmenu.prevent
            />
          </div>
        </label>

        <button
          type="submit"
          class="button-primary login-page__submit"
          :disabled="submitting || accessToken.trim().length === 0"
        >
          <LoaderCircle v-if="submitting" class="login-page__spinner" :size="18" />
          <LogIn v-else :size="18" />
          {{ submitting ? '正在验证 Admin 查询链路' : '进入 Memento Med 管理平台' }}
        </button>

        <div class="login-page__security-note">
          <LockKeyhole :size="16" />
          <p>
            前端不会发送或伪造 <span>X-Memento-Client-Type</span>；该可信身份头只能由
            Gateway 验证 Token 后注入。
          </p>
        </div>
      </form>
    </section>
  </main>
</template>

<script setup lang="ts">
import {
  CircleAlert,
  CreditCard,
  KeyRound,
  LoaderCircle,
  LockKeyhole,
  LogIn,
  ShieldCheck,
} from '@lucide/vue';
import { ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';

import { useAdminContainer } from '@/bootstrap/admin-container';
import MingmingBrand from '@/presentation/components/MingmingBrand.vue';
import MingmingPortrait from '@/presentation/components/MingmingPortrait.vue';
import { toQueryFailure } from '@/presentation/stores/async-query-state';

const route = useRoute();
const router = useRouter();
const { session, acquireAdminToken, loadCatalogDashboard } = useAdminContainer();

const identityCredential = ref('');
const passphrase = ref('');
const accessToken = ref('');
const tokenRequesting = ref(false);
const tokenIssued = ref(false);
const tokenErrorMessage = ref('');
const submitting = ref(false);
const errorMessage = ref('');

async function requestAdminToken(): Promise<void> {
  tokenErrorMessage.value = '';
  errorMessage.value = '';
  tokenIssued.value = false;
  accessToken.value = '';
  tokenRequesting.value = true;
  let clearPassphrase = false;
  try {
    const issuedToken = await acquireAdminToken.execute({
      identityCredential: identityCredential.value,
      passphrase: passphrase.value,
    });
    accessToken.value = issuedToken.accessToken;
    tokenIssued.value = true;
    clearPassphrase = true;
  } catch (error) {
    const failure = toQueryFailure(error);
    tokenErrorMessage.value = failure.description;
    clearPassphrase = failure.requiresAuthentication;
  } finally {
    if (clearPassphrase) {
      passphrase.value = '';
    }
    tokenRequesting.value = false;
  }
}

async function authenticate(): Promise<void> {
  errorMessage.value = '';
  submitting.value = true;
  try {
    session.connect(accessToken.value);
    await loadCatalogDashboard.execute();
    const redirect =
      typeof route.query.redirect === 'string' && route.query.redirect.startsWith('/')
        ? route.query.redirect
        : '/';
    await router.replace(redirect);
  } catch (error) {
    session.disconnect();
    errorMessage.value = toQueryFailure(error).description;
  } finally {
    submitting.value = false;
  }
}
</script>

<style scoped>
.login-page {
  display: grid;
  width: 100%;
  height: 100vh;
  height: 100dvh;
  min-height: 0;
  overflow: hidden;
  place-items: center;
  padding: clamp(18px, 4vh, 40px) 48px;
}

.login-page__panel {
  display: grid;
  width: min(1050px, calc(100vw - 96px));
  height: min(760px, 100%);
  min-height: 0;
  overflow: hidden;
  grid-template-columns: 1.08fr 0.92fr;
}

.login-page__brand-column {
  position: relative;
  padding: 34px;
  overflow: hidden;
  border-right: 1px solid var(--outline);
  background: var(--paper-deep);
}

.login-page__message {
  position: relative;
  z-index: 2;
  max-width: 480px;
  margin-top: 70px;
}

.login-page__message h1 {
  margin: 10px 0 16px;
  color: var(--ink);
  font-size: 40px;
  font-weight: 900;
  letter-spacing: -0.045em;
  line-height: 1.22;
}

.login-page__message h1 span {
  color: var(--clinical-teal);
  font-size: 0.88em;
  letter-spacing: -0.03em;
}

.login-page__description {
  max-width: 430px;
  margin: 0;
  color: var(--ink-secondary);
  font-size: 15px;
  line-height: 1.8;
}

.login-page__scope {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 24px;
}

.login-page__scope span {
  padding: 7px 10px;
  border: 1px solid rgba(80, 212, 222, 0.14);
  border-radius: 999px;
  color: var(--ink-secondary);
  background: rgba(80, 212, 222, 0.045);
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.04em;
}

.login-page__route {
  position: absolute;
  bottom: 37px;
  left: 34px;
  z-index: 2;
  display: flex;
  align-items: center;
  gap: 9px;
}

.login-page__route span {
  color: var(--ink-muted);
  font-size: 10px;
  font-weight: 900;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.login-page__route i {
  width: 18px;
  height: 1px;
  background: var(--clinical-teal-border);
}

.login-page__doctor-stage {
  position: absolute;
  right: 22px;
  bottom: -14px;
  z-index: 1;
  width: 210px;
  height: 250px;
  pointer-events: none;
  transform: rotate(1.5deg);
}

.login-page__doctor {
  width: 100%;
  height: 100%;
}

.login-page__form {
  display: flex;
  min-height: 0;
  flex-direction: column;
  justify-content: center;
  overflow: hidden;
  padding: 42px 48px;
  background: var(--paper-raised);
}

.login-page__form-heading {
  display: flex;
  align-items: center;
  gap: 14px;
}

.login-page__form-heading h2 {
  margin: 5px 0 0;
  font-size: 25px;
  font-weight: 900;
  letter-spacing: -0.03em;
}

.login-page__lock {
  display: grid;
  width: 52px;
  height: 52px;
  place-items: center;
  border: 1px solid var(--clinical-teal-border);
  border-radius: 13px;
  color: var(--clinical-teal);
  background: var(--clinical-teal-soft);
}

.login-page__hint {
  margin: 22px 0 18px;
  color: var(--ink-secondary);
  font-size: 14px;
  line-height: 1.7;
}

.login-page__hint strong {
  color: var(--clinical-teal);
}

.login-page__token-field {
  position: relative;
  display: flex;
  align-items: center;
}

.login-page__token-field > svg {
  position: absolute;
  left: 13px;
  z-index: 1;
  color: var(--ink-muted);
}

.login-page__token-field input {
  width: 100%;
  height: 48px;
  padding: 0 14px 0 40px;
}

.login-page__token-field input[readonly] {
  cursor: default;
  user-select: none;
}

.login-page__token-request {
  display: grid;
  gap: 10px;
  margin-bottom: 14px;
  padding: 14px;
  border: 1px solid var(--outline);
  border-radius: 12px;
  background: var(--paper-deep);
}

.login-page__section-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.login-page__section-heading h3 {
  margin: 3px 0 0;
  font-size: 16px;
}

.login-page__section-heading > span {
  padding: 5px 8px;
  border: 1px solid var(--clinical-teal-border);
  border-radius: 999px;
  color: var(--clinical-teal);
  background: var(--clinical-teal-soft);
  font-size: 11px;
  font-weight: 900;
}

.login-page__credential-field {
  position: relative;
  display: flex;
  align-items: center;
}

.login-page__credential-field > svg {
  position: absolute;
  left: 13px;
  color: var(--ink-muted);
}

.login-page__credential-field input {
  width: 100%;
  height: 43px;
  padding: 0 12px 0 40px;
}

.login-page__request-token {
  width: 100%;
  min-height: 42px;
  border: 1px solid var(--clinical-teal-border);
  color: var(--clinical-teal);
  background: var(--clinical-teal-soft);
}

.login-page__request-token:disabled {
  cursor: not-allowed;
  opacity: 0.5;
}

.login-page__feedback {
  display: grid;
  min-height: 36px;
  align-items: stretch;
}

.login-page__error {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 8px 10px;
  border: 1px solid rgba(255, 139, 137, 0.24);
  border-radius: 8px;
  color: var(--danger);
  background: rgba(255, 139, 137, 0.07);
  font-size: 13px;
}

.login-page__feedback-idle {
  display: flex;
  min-height: 36px;
  align-items: center;
  gap: 8px;
  padding: 0 10px;
  border: 1px dashed rgba(127, 155, 162, 0.16);
  border-radius: 8px;
  color: var(--ink-muted);
  font-size: 12px;
}

.login-page__feedback-idle svg {
  flex: 0 0 auto;
}

.login-page__success {
  display: flex;
  align-items: center;
  gap: 9px;
  padding: 8px 10px;
  border: 1px solid var(--clinical-teal-border);
  border-radius: 8px;
  color: var(--clinical-teal);
  background: var(--clinical-teal-soft);
  font-size: 13px;
}

.login-page__submit {
  width: 100%;
  height: 49px;
  margin-top: 14px;
}

.login-page__submit:disabled {
  border-color: var(--outline);
  cursor: not-allowed;
  color: var(--ink-muted);
  background: var(--paper-deep);
  opacity: 1;
  transform: none;
}

.login-page__submit:disabled:hover {
  border-color: var(--outline);
  background: var(--paper-deep);
  transform: none;
}

.login-page__spinner {
  animation: rotate 900ms linear infinite;
}

.login-page__security-note {
  display: flex;
  align-items: flex-start;
  gap: 9px;
  margin-top: 14px;
  color: var(--ink-muted);
}

.login-page__security-note svg {
  flex: 0 0 auto;
  margin-top: 2px;
}

.login-page__security-note p {
  margin: 0;
  font-size: 12px;
  line-height: 1.65;
}

.login-page__security-note span {
  color: var(--clinical-teal);
}

@keyframes rotate {
  to {
    transform: rotate(360deg);
  }
}

@media (max-height: 900px) {
  .login-page {
    padding-block: 18px;
  }

  .login-page__brand-column {
    padding: 28px;
  }

  .login-page__message {
    margin-top: 42px;
  }

  .login-page__message h1 {
    font-size: 35px;
  }

  .login-page__scope {
    margin-top: 18px;
  }

  .login-page__route {
    bottom: 25px;
    left: 28px;
  }

  .login-page__doctor-stage {
    right: 18px;
    width: 188px;
    height: 220px;
  }

  .login-page__form {
    justify-content: flex-start;
    padding: 20px 40px;
  }

  .login-page__hint {
    margin: 16px 0 13px;
  }

  .login-page__token-request {
    gap: 9px;
    margin-bottom: 13px;
    padding: 13px;
  }

  .login-page__credential-field input {
    height: 40px;
  }

  .login-page__security-note {
    margin-top: 14px;
  }
}

.login-page {
  background: #fff7f5 url('/assets/brand/mingming_blush_floral.png') center / cover no-repeat;
}

.login-page__panel {
  border-color: #e7c7c3;
  background: var(--paper-raised);
  box-shadow: 0 28px 80px rgba(112, 65, 66, 0.15);
}

.login-page__brand-column {
  border-right-color: #e7c7c3;
  background: #f2d5d3 url('/assets/brand/mingming_blush_floral.png') center / cover no-repeat;
}

.login-page__message h1 {
  color: var(--ink);
}

.login-page__description,
.login-page__scope span {
  color: var(--ink-secondary);
}

.login-page__scope span {
  border-color: rgba(169, 68, 80, 0.14);
  background: rgba(255, 255, 255, 0.42);
}

.login-page__route i {
  background: rgba(169, 68, 80, 0.24);
}

.login-page__form {
  background: var(--paper-raised);
}

.login-page__lock {
  border-color: var(--clinical-teal-border);
  color: var(--clinical-teal);
  background: var(--clinical-teal-soft);
}

.login-page__token-request {
  border-color: var(--outline);
  background: #fff9f7;
}

.login-page__feedback-idle {
  border-color: var(--outline);
  color: var(--ink-muted);
}

.login-page__request-token {
  border-color: var(--clinical-teal-border);
  color: var(--clinical-teal);
  background: var(--clinical-teal-soft);
}

.login-page__submit:disabled,
.login-page__submit:disabled:hover {
  border-color: var(--outline);
  color: var(--ink-muted);
  background: #f7eeeb;
}

@media (max-height: 760px) {
  .login-page {
    padding-block: 12px;
  }

  .login-page__form {
    padding: 14px 36px;
  }

  .login-page__lock {
    width: 46px;
    height: 46px;
  }

  .login-page__hint {
    margin: 10px 0 8px;
  }

  .login-page__token-request {
    gap: 7px;
    margin-bottom: 8px;
    padding: 10px;
  }

  .login-page__credential-field input {
    height: 38px;
  }

  .login-page__request-token {
    min-height: 38px;
  }

  .login-page__feedback {
    min-height: 32px;
  }

  .login-page__submit {
    height: 44px;
    margin-top: 8px;
  }

  .login-page__security-note {
    margin-top: 8px;
  }
}
</style>
