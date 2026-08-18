<template>
  <section class="catalog-page">
    <header class="catalog-page__heading">
      <div>
        <h1>规范医学词条</h1>
        <p>管理平台内的标准化医学词条、Canonical English 与 Speech Text。</p>
        <div class="catalog-page__summary">
          <span>规范词条 <strong>{{ currentTotal.toLocaleString('zh-CN') }}</strong></span>
          <span>涉及科室 <strong>{{ departmentOptions.length }}</strong></span>
          <span>当前页语境 <strong>{{ currentPageContextCount.toLocaleString('zh-CN') }}</strong></span>
        </div>
      </div>
      <ElButton type="primary" @click="openCreateTerm">
        <Plus :size="16" />
        新增词条
      </ElButton>
    </header>

    <ElCard class="catalog-filter-card" shadow="never">
      <ElForm class="catalog-filters" inline @submit.prevent="applyFilters">
        <ElFormItem>
          <ElInput
            v-model="filters.keyword"
            clearable
            maxlength="255"
            placeholder="搜索 Canonical English / Speech Text"
            @clear="applyFilters"
            @keyup.enter="applyFilters"
          >
            <template #prefix><Search :size="15" /></template>
          </ElInput>
        </ElFormItem>
        <ElFormItem>
          <ElSelect
            v-model="filters.departmentCode"
            clearable
            filterable
            placeholder="全部科室"
            @change="applyFilters"
          >
            <ElOption
              v-for="department in departmentOptions"
              :key="department.code"
              :label="`${department.chineseName} · ${department.englishName}`"
              :value="department.code"
            />
          </ElSelect>
        </ElFormItem>
        <ElFormItem>
          <ElSelect v-model="filters.enabled" @change="applyFilters">
            <ElOption label="全部状态" value="ALL" />
            <ElOption label="已启用" value="ENABLED" />
            <ElOption label="已停用" value="DISABLED" />
          </ElSelect>
        </ElFormItem>
        <ElFormItem class="catalog-filters__actions">
          <ElButton @click="resetFilters">
            <RotateCcw :size="15" />
            重置
          </ElButton>
          <ElButton type="primary" native-type="submit">
            <Search :size="15" />
            查询
          </ElButton>
        </ElFormItem>
      </ElForm>
    </ElCard>

    <div class="catalog-table-region">
      <ElSkeleton v-if="state.status === 'idle' || state.status === 'loading'" :rows="8" animated />

      <ElResult
        v-else-if="state.status === 'error'"
        icon="error"
        :title="state.error.title"
        :sub-title="state.error.description"
      >
        <template #extra>
          <ElButton type="primary" @click="loadTerms">重新加载</ElButton>
        </template>
      </ElResult>

      <ElEmpty v-else-if="state.data.items.length === 0" description="没有匹配的规范词条" />

      <ElTable
        v-else
        :data="state.data.items"
        :row-class-name="termRowClassName"
        class="catalog-table"
      >
        <ElTableColumn label="词条编号" width="116">
          <template #default="scope">
            <span class="term-id">MED-{{ String(scope.row.id).padStart(8, '0') }}</span>
          </template>
        </ElTableColumn>
        <ElTableColumn prop="englishTerm" label="规范英文" min-width="165" show-overflow-tooltip>
          <template #default="scope">
            <div class="term-name">
              <strong>{{ scope.row.englishTerm }}</strong>
              <small v-if="scope.row.normalizedEnglish !== scope.row.englishTerm">
                {{ scope.row.normalizedEnglish }}
              </small>
            </div>
          </template>
        </ElTableColumn>
        <ElTableColumn prop="speechText" label="发音文本" min-width="150" show-overflow-tooltip>
          <template #default="scope">
            <div class="speech-value">
              <span>{{ scope.row.speechText }}</span>
              <ElTag v-if="speechTextAdjusted(scope.row)" type="warning" size="small" effect="plain">
                已修正
              </ElTag>
            </div>
          </template>
        </ElTableColumn>
        <ElTableColumn label="科室" min-width="136">
          <template #default="scope">
            <div class="department-tags">
              <ElTag
                v-for="code in scope.row.departmentCodes.slice(0, 2)"
                :key="code"
                size="small"
                effect="plain"
              >
                {{ departmentName(code) }}
              </ElTag>
              <ElTag v-if="scope.row.departmentCount > 2" size="small" effect="plain">
                +{{ scope.row.departmentCount - 2 }}
              </ElTag>
            </div>
          </template>
        </ElTableColumn>
        <ElTableColumn prop="contextCount" label="语境数量" width="78" align="center">
          <template #default="scope">
            <span class="context-count">{{ scope.row.contextCount }}</span>
          </template>
        </ElTableColumn>
        <ElTableColumn label="状态" width="66" align="center">
          <template #default="scope">
            <ElTag :type="scope.row.enabled ? 'success' : 'danger'" size="small" effect="plain" round>
              {{ scope.row.enabled ? '启用' : '停用' }}
            </ElTag>
          </template>
        </ElTableColumn>
        <ElTableColumn label="更新时间" width="124">
          <template #default="scope">{{ formatAdminDateTime(scope.row.updatedAt) }}</template>
        </ElTableColumn>
        <ElTableColumn label="操作" width="172" align="center" fixed="right">
          <template #default="scope">
            <div class="row-actions">
              <ElButton link type="primary" @click="openTermDetail(scope.row)">查看</ElButton>
              <ElButton link type="primary" @click="openEditTerm(scope.row)">编辑</ElButton>
              <ElButton
                v-if="scope.row.enabled"
                link
                type="danger"
                @click="deactivateTerm(scope.row)"
              >停用</ElButton>
              <ElButton
                v-else
                link
                type="success"
                @click="activateTerm(scope.row)"
              >启用</ElButton>
            </div>
          </template>
        </ElTableColumn>
      </ElTable>
      <footer v-if="state.status === 'success'" class="catalog-pagination">
        <span>共 {{ state.data.totalElements.toLocaleString('zh-CN') }} 条</span>
        <ElPagination
          background
          :current-page="state.data.pageNumber"
          :page-size="filters.pageSize"
          :page-sizes="ADMIN_PAGE_SIZE_OPTIONS"
          :total="state.data.totalElements"
          layout="sizes, prev, pager, next"
          @current-change="changePage"
          @size-change="changePageSize"
        />
      </footer>
    </div>

    <ElDrawer
      v-model="detailVisible"
      class="term-detail-drawer"
      size="min(580px, 52vw)"
      :modal="false"
      :close-on-click-modal="false"
      destroy-on-close
      append-to-body
    >
      <template #header>
        <div class="term-detail__header">
          <div>
            <span>CANONICAL TERM {{ selectedTermId ? `#${selectedTermId}` : '' }}</span>
            <h2>{{ detailTitle }}</h2>
          </div>
          <ElTag v-if="detailState.status === 'success'" :type="detailState.data.enabled ? 'success' : 'danger'" round>
            {{ detailState.data.enabled ? '已启用' : '已停用' }}
          </ElTag>
        </div>
      </template>

      <ElSkeleton
        v-if="detailState.status === 'idle' || detailState.status === 'loading'"
        :rows="10"
        animated
      />
      <ElResult
        v-else-if="detailState.status === 'error'"
        icon="error"
        :title="detailState.error.title"
        :sub-title="detailState.error.description"
      />

      <ElTabs v-else v-model="detailTab" class="term-detail-tabs">
        <ElTabPane label="规范字段" name="canonical">
          <div class="detail-section-heading">
            <span>edu_medical_term</span>
            <strong>规范词条字段</strong>
          </div>
          <dl class="detail-field-grid detail-field-grid--canonical">
            <DetailField label="Term ID" :value="detailState.data.id" mono />
            <DetailField label="规范英文" :value="detailState.data.englishTerm" />
            <DetailField label="Normalized English" :value="detailState.data.normalizedEnglish" mono />
            <DetailField label="Enabled" :value="booleanLabel(detailState.data.enabled)" />
            <DetailField label="Deleted" :value="booleanLabel(detailState.data.deleted)" />
            <DetailField label="科室数量" :value="detailState.data.departmentCount" />
            <DetailField label="语境数量" :value="detailState.data.contextCount" />
            <DetailField label="创建时间" :value="formatAdminDateTime(detailState.data.createdAt)" />
            <DetailField label="更新时间" :value="formatAdminDateTime(detailState.data.updatedAt)" />
            <DetailField
              class="detail-field--wide"
              label="Department codes"
              :value="detailState.data.departmentCodes.join(' · ') || '—'"
              mono
            />
          </dl>

          <div class="detail-section-heading detail-section-heading--speech">
            <span>edu_medical_term_speech_profile</span>
            <strong>发音配置字段</strong>
          </div>
          <dl class="detail-field-grid detail-field-grid--speech">
            <DetailField label="Term ID" :value="detailState.data.id" mono />
            <DetailField class="detail-field--wide" label="Speech text" :value="detailState.data.speechText" mono />
            <DetailField label="Profile source" :value="nullableText(detailState.data.speechProfileSource)" mono />
            <DetailField label="Revision" :value="nullableText(detailState.data.speechProfileRevision)" mono />
            <DetailField label="Profile created at" :value="nullableDate(detailState.data.speechProfileCreatedAt)" />
            <DetailField label="Profile updated at" :value="nullableDate(detailState.data.speechProfileUpdatedAt)" />
          </dl>
        </ElTabPane>

        <ElTabPane :label="`科室语境 ${detailState.data.contextCount}`" name="contexts">
          <div class="context-command-bar">
            <ElButton type="primary" size="small" @click="openCreateContext">
              <Plus :size="14" />
              新增语境
            </ElButton>
            <template v-if="selectedContext">
              <ElButton size="small" @click="openEditContext">编辑语境</ElButton>
              <ElButton
                v-if="selectedContext.enabled"
                size="small"
                type="danger"
                plain
                @click="deactivateContext"
              >停用语境</ElButton>
              <ElButton
                v-else
                size="small"
                type="success"
                plain
                @click="activateContext"
              >启用语境</ElButton>
            </template>
          </div>
          <template v-if="selectedContext">
            <div class="context-toolbar">
              <ElSelect v-model="selectedContextId" class="context-selector">
                <ElOption
                  v-for="context in detailState.data.contexts"
                  :key="context.id"
                  :label="`${context.departmentChineseName} · ${context.departmentEnglishName}`"
                  :value="context.id"
                />
              </ElSelect>
              <ElRadioGroup v-model="contextSection" size="small">
                <ElRadioButton value="identity">基础字段</ElRadioButton>
                <ElRadioButton value="clinical">临床内容</ElRadioButton>
                <ElRadioButton value="audit">来源与状态</ElRadioButton>
              </ElRadioGroup>
            </div>

            <dl v-if="contextSection === 'identity'" class="detail-field-grid detail-field-grid--context">
              <DetailField label="Context ID" :value="selectedContext.id" mono />
              <DetailField label="Term ID" :value="selectedContext.termId" mono />
              <DetailField label="Department code" :value="selectedContext.departmentCode" mono />
              <DetailField label="科室中文名" :value="selectedContext.departmentChineseName" />
              <DetailField label="科室英文名" :value="selectedContext.departmentEnglishName" />
              <DetailField label="English term" :value="selectedContext.englishTerm" />
              <DetailField label="Abbreviation" :value="nullableText(selectedContext.abbreviation)" />
              <DetailField label="中文释义" :value="selectedContext.chineseTranslation" />
              <DetailField label="Medical system" :value="selectedContext.medicalSystem" />
              <DetailField label="Term type code" :value="selectedContext.termTypeCode" mono />
              <DetailField label="Pronunciation" :value="selectedContext.pronunciation" mono />
              <DetailField label="Difficulty code" :value="selectedContext.difficultyCode" mono />
              <DetailField label="Compound term" :value="booleanLabel(selectedContext.compoundTerm)" />
            </dl>

            <dl v-else-if="contextSection === 'clinical'" class="clinical-field-grid">
              <DetailField label="中文临床定义" :value="selectedContext.chineseDefinition" />
              <DetailField label="鉴别要点" :value="selectedContext.differentiation" />
              <DetailField label="Clinical example" :value="selectedContext.clinicalExample" />
              <DetailField label="例句翻译" :value="selectedContext.clinicalExampleTranslation" />
              <DetailField label="Key points" :value="selectedContext.keyPoints" />
              <DetailField label="Clinical tip" :value="selectedContext.clinicalTip" />
            </dl>

            <dl v-else class="detail-field-grid detail-field-grid--audit">
              <DetailField class="detail-field--wide" label="Source reference" :value="selectedContext.sourceReference" />
              <DetailField label="Enabled" :value="booleanLabel(selectedContext.enabled)" />
              <DetailField label="Deleted" :value="booleanLabel(selectedContext.deleted)" />
              <DetailField label="创建时间" :value="formatAdminDateTime(selectedContext.createdAt)" />
              <DetailField label="更新时间" :value="formatAdminDateTime(selectedContext.updatedAt)" />
            </dl>
          </template>
          <ElEmpty v-else description="该规范词条没有科室语境" />
        </ElTabPane>
      </ElTabs>
    </ElDrawer>

    <ElDialog
      v-model="termFormVisible"
      :title="termFormMode === 'create' ? '新增规范医学词条' : '编辑规范医学词条'"
      width="560px"
      destroy-on-close
      append-to-body
    >
      <ElForm label-position="top" class="mutation-form" @submit.prevent="saveTerm">
        <ElFormItem label="Canonical English" required>
          <ElInput
            v-model="termForm.englishTerm"
            maxlength="255"
            placeholder="例如 myocardial infarction"
            @blur="synchronizeDefaultSpeechText"
          />
        </ElFormItem>
        <ElFormItem label="Speech Text" required>
          <ElInput
            v-model="termForm.speechText"
            maxlength="1024"
            placeholder="提交给 TTS 的准确发音文本"
          />
        </ElFormItem>
        <ElFormItem label="状态">
          <ElSwitch v-model="termForm.enabled" active-text="启用" inactive-text="停用" />
        </ElFormItem>
      </ElForm>
      <template #footer>
        <ElButton @click="termFormVisible = false">取消</ElButton>
        <ElButton type="primary" :loading="mutationPending" @click="saveTerm">保存</ElButton>
      </template>
    </ElDialog>

    <ElDialog
      v-model="contextFormVisible"
      :title="contextFormMode === 'create' ? '新增科室词库语境' : '编辑科室词库语境'"
      width="min(1080px, calc(100vw - 48px))"
      class="context-mutation-dialog"
      destroy-on-close
      append-to-body
    >
      <ElForm label-position="top" class="context-mutation-form" @submit.prevent="saveContext">
        <ElFormItem label="医学科室" required>
          <ElSelect v-model="contextForm.departmentCode" filterable placeholder="选择医学科室">
            <ElOption
              v-for="department in departmentOptions"
              :key="department.code"
              :label="`${department.chineseName} · ${department.englishName}`"
              :value="department.code"
            />
          </ElSelect>
        </ElFormItem>
        <ElFormItem label="English term" required>
          <ElInput v-model="contextForm.englishTerm" maxlength="255" />
        </ElFormItem>
        <ElFormItem label="Abbreviation">
          <ElInput v-model="contextForm.abbreviation" maxlength="255" />
        </ElFormItem>
        <ElFormItem label="中文释义" required>
          <ElInput v-model="contextForm.chineseTranslation" maxlength="255" />
        </ElFormItem>
        <ElFormItem label="Medical system" required>
          <ElInput v-model="contextForm.medicalSystem" maxlength="64" />
        </ElFormItem>
        <ElFormItem label="Term type code" required>
          <ElInput v-model="contextForm.termTypeCode" maxlength="32" />
        </ElFormItem>
        <ElFormItem label="Pronunciation" required>
          <ElInput v-model="contextForm.pronunciation" maxlength="255" />
        </ElFormItem>
        <ElFormItem label="Difficulty code" required>
          <ElInput v-model="contextForm.difficultyCode" maxlength="32" />
        </ElFormItem>
        <ElFormItem label="Source reference" required>
          <ElInput v-model="contextForm.sourceReference" maxlength="255" />
        </ElFormItem>
        <ElFormItem label="中文临床定义" required>
          <ElInput v-model="contextForm.chineseDefinition" type="textarea" :rows="2" maxlength="1024" />
        </ElFormItem>
        <ElFormItem label="鉴别要点" required>
          <ElInput v-model="contextForm.differentiation" type="textarea" :rows="2" maxlength="2048" />
        </ElFormItem>
        <ElFormItem label="Clinical example" required>
          <ElInput v-model="contextForm.clinicalExample" type="textarea" :rows="2" maxlength="2048" />
        </ElFormItem>
        <ElFormItem label="例句翻译" required>
          <ElInput v-model="contextForm.clinicalExampleTranslation" type="textarea" :rows="2" maxlength="2048" />
        </ElFormItem>
        <ElFormItem label="Key points" required>
          <ElInput v-model="contextForm.keyPoints" type="textarea" :rows="2" maxlength="1024" />
        </ElFormItem>
        <ElFormItem label="Clinical tip" required>
          <ElInput v-model="contextForm.clinicalTip" type="textarea" :rows="2" maxlength="2048" />
        </ElFormItem>
        <ElFormItem label="状态设置" class="context-form-switches">
          <ElCheckbox v-model="contextForm.compoundTerm">复合医学词组</ElCheckbox>
          <ElCheckbox v-model="contextForm.enabled">启用</ElCheckbox>
        </ElFormItem>
      </ElForm>
      <template #footer>
        <ElButton @click="contextFormVisible = false">取消</ElButton>
        <ElButton type="primary" :loading="mutationPending" @click="saveContext">保存语境</ElButton>
      </template>
    </ElDialog>
  </section>
</template>

<script setup lang="ts">
import { Plus, RotateCcw, Search } from '@lucide/vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { computed, defineComponent, h, onMounted, reactive, ref, shallowRef } from 'vue';

import { useAdminContainer } from '@/bootstrap/admin-container';
import type { EnabledFilter } from '@/domain/catalog/entities/catalog-query';
import type { ReadonlyMedicalDepartment } from '@/domain/catalog/entities/medical-department';
import {
  departmentCode,
  type DepartmentCode,
  type MedicalTerm,
  type MedicalTermContext,
  type MedicalTermContextId,
  type MedicalTermDetail,
  type MedicalTermId,
  type ReadonlyMedicalTerm,
} from '@/domain/catalog/entities/medical-term';
import {
  ADMIN_PAGE_SIZE_OPTIONS,
  type AdminPageSize,
  type Page,
} from '@/domain/shared/pagination';
import { formatAdminDateTime } from '@/presentation/formatters/date-time';
import {
  toQueryFailure,
  type AsyncQueryState,
} from '@/presentation/stores/async-query-state';

const DetailField = defineComponent({
  name: 'DetailField',
  inheritAttrs: false,
  props: {
    label: { type: String, required: true },
    value: { type: [String, Number], required: true },
    mono: { type: Boolean, default: false },
  },
  setup(props, { attrs }) {
    return () =>
      h('div', { ...attrs, class: ['detail-field', attrs.class] }, [
        h('dt', props.label),
        h('dd', { class: props.mono ? 'mono' : undefined, title: String(props.value) }, String(props.value)),
      ]);
  },
});

const {
  getMedicalTermDetail,
  listMedicalTerms,
  listMedicalDepartments,
  manageMedicalCatalog,
} = useAdminContainer();
const state = shallowRef<AsyncQueryState<Page<MedicalTerm>>>({ status: 'idle' });
const detailState = shallowRef<AsyncQueryState<MedicalTermDetail>>({ status: 'idle' });
const departmentOptions = ref<readonly ReadonlyMedicalDepartment[]>([]);
const detailVisible = ref(false);
const detailTab = ref<'canonical' | 'contexts'>('canonical');
const contextSection = ref<'identity' | 'clinical' | 'audit'>('identity');
const selectedTermId = ref<MedicalTermId | null>(null);
const selectedContextId = ref<MedicalTermContextId | null>(null);
const termFormVisible = ref(false);
const termFormMode = ref<'create' | 'edit'>('create');
const editingTermId = ref<MedicalTermId | null>(null);
const contextFormVisible = ref(false);
const contextFormMode = ref<'create' | 'edit'>('create');
const editingContextId = ref<MedicalTermContextId | null>(null);
const mutationPending = ref(false);
const pageNumber = ref(1);
let latestRequest = 0;

const termForm = reactive({
  englishTerm: '',
  speechText: '',
  enabled: true,
});

const contextForm = reactive({
  departmentCode: '',
  englishTerm: '',
  abbreviation: '',
  chineseTranslation: '',
  chineseDefinition: '',
  medicalSystem: '',
  termTypeCode: 'disease',
  differentiation: '',
  clinicalExample: '',
  clinicalExampleTranslation: '',
  keyPoints: '',
  clinicalTip: '',
  sourceReference: '',
  pronunciation: '',
  difficultyCode: 'clinical',
  compoundTerm: false,
  enabled: true,
});

const filters = reactive<{
  keyword: string;
  departmentCode: string;
  enabled: EnabledFilter;
  pageSize: AdminPageSize;
}>({
  keyword: '',
  departmentCode: '',
  enabled: 'ALL',
  pageSize: 8,
});

const departmentNames = computed(
  () =>
    new Map<string, string>(
      departmentOptions.value.map((department) => [
        department.code,
        department.chineseName,
      ]),
    ),
);

const currentTotal = computed(() =>
  state.value.status === 'success' ? state.value.data.totalElements : 0,
);

const currentPageContextCount = computed(() =>
  state.value.status === 'success'
    ? state.value.data.items.reduce((total, term) => total + term.contextCount, 0)
    : 0,
);

const detailTitle = computed(() =>
  detailState.value.status === 'success'
    ? detailState.value.data.englishTerm
    : '正在读取词条详情',
);

const selectedContext = computed(() => {
  if (detailState.value.status !== 'success') return null;
  return (
    detailState.value.data.contexts.find(
      (context) => context.id === selectedContextId.value,
    ) ?? detailState.value.data.contexts[0] ?? null
  );
});

async function loadTerms(): Promise<void> {
  const request = ++latestRequest;
  state.value = { status: 'loading' };
  try {
    const data = await listMedicalTerms.execute({
      pageNumber: pageNumber.value,
      pageSize: filters.pageSize,
      ...(filters.keyword.trim() ? { keyword: filters.keyword.trim() } : {}),
      ...(filters.departmentCode
        ? { departmentCode: departmentCode(filters.departmentCode) }
        : {}),
      ...(filters.enabled === 'ALL'
        ? {}
        : { enabled: filters.enabled === 'ENABLED' }),
    });
    if (request === latestRequest) {
      state.value = { status: 'success', data };
    }
  } catch (error) {
    if (request === latestRequest) {
      state.value = { status: 'error', error: toQueryFailure(error) };
    }
  }
}

async function loadDepartmentOptions(): Promise<void> {
  try {
    const page = await listMedicalDepartments.execute({
      pageNumber: 1,
      pageSize: 50,
      enabled: true,
    });
    departmentOptions.value = page.items;
  } catch {
    departmentOptions.value = [];
  }
}

async function openTermDetail(term: ReadonlyMedicalTerm): Promise<void> {
  selectedTermId.value = term.id;
  selectedContextId.value = null;
  detailTab.value = 'canonical';
  contextSection.value = 'identity';
  detailVisible.value = true;
  detailState.value = { status: 'loading' };
  try {
    const data = await getMedicalTermDetail.execute(term.id);
    detailState.value = { status: 'success', data };
    selectedContextId.value = data.contexts[0]?.id ?? null;
  } catch (error) {
    detailState.value = { status: 'error', error: toQueryFailure(error) };
  }
}

async function reloadOpenTermDetail(): Promise<void> {
  if (selectedTermId.value === null) return;
  detailState.value = { status: 'loading' };
  try {
    const data = await getMedicalTermDetail.execute(selectedTermId.value);
    detailState.value = { status: 'success', data };
    selectedContextId.value = data.contexts.some(
      (context) => context.id === selectedContextId.value,
    )
      ? selectedContextId.value
      : data.contexts[0]?.id ?? null;
  } catch (error) {
    detailState.value = { status: 'error', error: toQueryFailure(error) };
  }
}

function openCreateTerm(): void {
  termFormMode.value = 'create';
  editingTermId.value = null;
  termForm.englishTerm = '';
  termForm.speechText = '';
  termForm.enabled = true;
  termFormVisible.value = true;
}

function openEditTerm(term: ReadonlyMedicalTerm): void {
  termFormMode.value = 'edit';
  editingTermId.value = term.id;
  termForm.englishTerm = term.englishTerm;
  termForm.speechText = term.speechText;
  termForm.enabled = term.enabled;
  termFormVisible.value = true;
}

function synchronizeDefaultSpeechText(): void {
  if (termForm.speechText.trim().length === 0) {
    termForm.speechText = termForm.englishTerm.trim();
  }
}

async function saveTerm(): Promise<void> {
  synchronizeDefaultSpeechText();
  if (termForm.englishTerm.trim().length === 0 || termForm.speechText.trim().length === 0) {
    ElMessage.warning('Canonical English 和 Speech Text 不能为空。');
    return;
  }
  mutationPending.value = true;
  try {
    const draft = {
      englishTerm: termForm.englishTerm.trim(),
      speechText: termForm.speechText.trim(),
      enabled: termForm.enabled,
    };
    const detail = termFormMode.value === 'create'
      ? await manageMedicalCatalog.createTerm(draft)
      : await manageMedicalCatalog.updateTerm(
          requireEditingTermId(),
          draft,
        );
    termFormVisible.value = false;
    selectedTermId.value = detail.id;
    detailState.value = { status: 'success', data: detail };
    selectedContextId.value = detail.contexts[0]?.id ?? null;
    await loadTerms();
    ElMessage.success(termFormMode.value === 'create' ? '规范词条已创建。' : '规范词条已更新。');
  } catch (error) {
    ElMessage.error(toQueryFailure(error).description);
  } finally {
    mutationPending.value = false;
  }
}

async function deactivateTerm(term: ReadonlyMedicalTerm): Promise<void> {
  try {
    await ElMessageBox.confirm(
      `确认停用 “${term.englishTerm}” 吗？数据和学习历史会保留。`,
      '停用规范医学词条',
      { confirmButtonText: '确认停用', cancelButtonText: '取消', type: 'warning' },
    );
    await manageMedicalCatalog.deactivateTerm(term.id);
    await loadTerms();
    if (selectedTermId.value === term.id) {
      await reloadOpenTermDetail();
    }
    ElMessage.success('规范词条已停用。');
  } catch (error) {
    if (error === 'cancel' || error === 'close') return;
    ElMessage.error(toQueryFailure(error).description);
  }
}

async function activateTerm(term: ReadonlyMedicalTerm): Promise<void> {
  try {
    await manageMedicalCatalog.activateTerm(term.id);
    await loadTerms();
    if (selectedTermId.value === term.id) {
      await reloadOpenTermDetail();
    }
    ElMessage.success('规范词条已启用。');
  } catch (error) {
    ElMessage.error(toQueryFailure(error).description);
  }
}

function openCreateContext(): void {
  if (detailState.value.status !== 'success') return;
  contextFormMode.value = 'create';
  editingContextId.value = null;
  resetContextForm(detailState.value.data.englishTerm);
  contextFormVisible.value = true;
}

function openEditContext(): void {
  if (selectedContext.value === null) return;
  contextFormMode.value = 'edit';
  editingContextId.value = selectedContext.value.id;
  fillContextForm(selectedContext.value);
  contextFormVisible.value = true;
}

async function saveContext(): Promise<void> {
  if (selectedTermId.value === null || !contextFormComplete()) {
    ElMessage.warning('请完整填写所有必填的医学语境字段。');
    return;
  }
  mutationPending.value = true;
  try {
    const draft = {
      termId: selectedTermId.value,
      departmentCode: departmentCode(contextForm.departmentCode),
      englishTerm: contextForm.englishTerm.trim(),
      abbreviation: contextForm.abbreviation.trim() || null,
      chineseTranslation: contextForm.chineseTranslation.trim(),
      chineseDefinition: contextForm.chineseDefinition.trim(),
      medicalSystem: contextForm.medicalSystem.trim(),
      termTypeCode: contextForm.termTypeCode.trim(),
      differentiation: contextForm.differentiation.trim(),
      clinicalExample: contextForm.clinicalExample.trim(),
      clinicalExampleTranslation: contextForm.clinicalExampleTranslation.trim(),
      keyPoints: contextForm.keyPoints.trim(),
      clinicalTip: contextForm.clinicalTip.trim(),
      sourceReference: contextForm.sourceReference.trim(),
      pronunciation: contextForm.pronunciation.trim(),
      difficultyCode: contextForm.difficultyCode.trim(),
      compoundTerm: contextForm.compoundTerm,
      enabled: contextForm.enabled,
    };
    const context = contextFormMode.value === 'create'
      ? await manageMedicalCatalog.createContext(draft)
      : await manageMedicalCatalog.updateContext(requireEditingContextId(), draft);
    selectedContextId.value = context.id;
    contextFormVisible.value = false;
    await Promise.all([reloadOpenTermDetail(), loadTerms()]);
    ElMessage.success(contextFormMode.value === 'create' ? '科室词库语境已创建。' : '科室词库语境已更新。');
  } catch (error) {
    ElMessage.error(toQueryFailure(error).description);
  } finally {
    mutationPending.value = false;
  }
}

async function deactivateContext(): Promise<void> {
  if (selectedContext.value === null) return;
  try {
    await ElMessageBox.confirm(
      `确认停用 ${selectedContext.value.departmentChineseName} 的该条语境吗？`,
      '停用科室词库语境',
      { confirmButtonText: '确认停用', cancelButtonText: '取消', type: 'warning' },
    );
    await manageMedicalCatalog.deactivateContext(selectedContext.value.id);
    await Promise.all([reloadOpenTermDetail(), loadTerms()]);
    ElMessage.success('科室词库语境已停用。');
  } catch (error) {
    if (error === 'cancel' || error === 'close') return;
    ElMessage.error(toQueryFailure(error).description);
  }
}

async function activateContext(): Promise<void> {
  if (selectedContext.value === null) return;
  try {
    await manageMedicalCatalog.activateContext(selectedContext.value.id);
    await Promise.all([reloadOpenTermDetail(), loadTerms()]);
    ElMessage.success('科室词库语境已启用。');
  } catch (error) {
    ElMessage.error(toQueryFailure(error).description);
  }
}

function resetContextForm(englishTerm: string): void {
  contextForm.departmentCode = '';
  contextForm.englishTerm = englishTerm;
  contextForm.abbreviation = '';
  contextForm.chineseTranslation = '';
  contextForm.chineseDefinition = '';
  contextForm.medicalSystem = '';
  contextForm.termTypeCode = 'disease';
  contextForm.differentiation = '';
  contextForm.clinicalExample = '';
  contextForm.clinicalExampleTranslation = '';
  contextForm.keyPoints = '';
  contextForm.clinicalTip = '';
  contextForm.sourceReference = '';
  contextForm.pronunciation = '';
  contextForm.difficultyCode = 'clinical';
  contextForm.compoundTerm = false;
  contextForm.enabled = true;
}

function fillContextForm(context: MedicalTermContext): void {
  contextForm.departmentCode = context.departmentCode;
  contextForm.englishTerm = context.englishTerm;
  contextForm.abbreviation = context.abbreviation ?? '';
  contextForm.chineseTranslation = context.chineseTranslation;
  contextForm.chineseDefinition = context.chineseDefinition;
  contextForm.medicalSystem = context.medicalSystem;
  contextForm.termTypeCode = context.termTypeCode;
  contextForm.differentiation = context.differentiation;
  contextForm.clinicalExample = context.clinicalExample;
  contextForm.clinicalExampleTranslation = context.clinicalExampleTranslation;
  contextForm.keyPoints = context.keyPoints;
  contextForm.clinicalTip = context.clinicalTip;
  contextForm.sourceReference = context.sourceReference;
  contextForm.pronunciation = context.pronunciation;
  contextForm.difficultyCode = context.difficultyCode;
  contextForm.compoundTerm = context.compoundTerm;
  contextForm.enabled = context.enabled;
}

function contextFormComplete(): boolean {
  return [
    contextForm.departmentCode,
    contextForm.englishTerm,
    contextForm.chineseTranslation,
    contextForm.chineseDefinition,
    contextForm.medicalSystem,
    contextForm.termTypeCode,
    contextForm.differentiation,
    contextForm.clinicalExample,
    contextForm.clinicalExampleTranslation,
    contextForm.keyPoints,
    contextForm.clinicalTip,
    contextForm.sourceReference,
    contextForm.pronunciation,
    contextForm.difficultyCode,
  ].every((value) => value.trim().length > 0);
}

function requireEditingTermId(): MedicalTermId {
  if (editingTermId.value === null) {
    throw new Error('The canonical medical term edit target is missing.');
  }
  return editingTermId.value;
}

function requireEditingContextId(): MedicalTermContextId {
  if (editingContextId.value === null) {
    throw new Error('The medical vocabulary context edit target is missing.');
  }
  return editingContextId.value;
}

function applyFilters(): void {
  pageNumber.value = 1;
  void loadTerms();
}

function resetFilters(): void {
  filters.keyword = '';
  filters.departmentCode = '';
  filters.enabled = 'ALL';
  pageNumber.value = 1;
  void loadTerms();
}

function changePage(nextPage: number): void {
  pageNumber.value = nextPage;
  void loadTerms();
}

function changePageSize(pageSize: number): void {
  if (!ADMIN_PAGE_SIZE_OPTIONS.includes(pageSize as AdminPageSize)) return;
  filters.pageSize = pageSize as AdminPageSize;
  pageNumber.value = 1;
  void loadTerms();
}

function departmentName(code: DepartmentCode): string {
  return departmentNames.value.get(code) ?? code;
}

function speechTextAdjusted(term: ReadonlyMedicalTerm): boolean {
  return term.speechText.trim().toLowerCase() !== term.normalizedEnglish.trim().toLowerCase();
}

function termRowClassName({ row }: { readonly row: ReadonlyMedicalTerm }): string {
  return [
    row.id === selectedTermId.value ? 'is-selected-term' : '',
    row.enabled ? '' : 'is-disabled-term',
  ].filter(Boolean).join(' ');
}

function booleanLabel(value: boolean): string {
  return value ? 'true' : 'false';
}

function nullableText(value: string | number | null): string | number {
  return value ?? '—';
}

function nullableDate(value: string | null): string {
  return value === null ? '—' : formatAdminDateTime(value);
}

onMounted(() => {
  void Promise.all([loadTerms(), loadDepartmentOptions()]);
});
</script>

<style scoped>
.catalog-page {
  display: flex;
  height: 100%;
  min-height: 0;
  flex-direction: column;
  gap: 12px;
  overflow: hidden;
}

.catalog-page__heading {
  display: flex;
  flex: 0 0 42px;
  align-items: center;
  justify-content: space-between;
}

.catalog-page__heading span,
.catalog-page__heading h1 {
  margin: 0;
}

.catalog-page__heading > div > span {
  color: var(--clinical-teal);
  font-size: 8px;
  font-weight: 900;
  letter-spacing: 0.12em;
}

.catalog-page__heading h1 {
  margin-top: 2px;
  font-size: 20px;
}

.catalog-filter-card {
  flex: 0 0 auto;
  border-color: var(--outline);
  background: rgba(20, 48, 52, 0.9);
}

.catalog-filter-card :deep(.el-card__body) {
  padding: 11px 13px 1px;
}

.catalog-filters {
  display: grid;
  align-items: end;
  gap: 10px;
  grid-template-columns: minmax(190px, 1fr) minmax(230px, 1.15fr) 130px auto;
}

.catalog-filters :deep(.el-form-item) {
  display: grid;
  margin: 0 0 10px;
}

.catalog-filters :deep(.el-form-item__label) {
  height: 20px;
  justify-content: flex-start;
  padding: 0;
  color: var(--ink-muted);
  font-size: 10px;
  line-height: 20px;
}

.catalog-filters :deep(.el-select),
.catalog-filters :deep(.el-input) {
  width: 100%;
}

.catalog-filters__actions :deep(.el-form-item__content) {
  display: flex;
  flex-wrap: nowrap;
}

.catalog-table-region {
  min-height: 0;
  flex: 1 1 auto;
  overflow: hidden;
  border: 1px solid rgba(49, 80, 86, 0.72);
  border-radius: 15px;
  background: var(--paper-raised);
}

.catalog-table {
  height: 100%;
  padding: 0 8px;
  --el-table-bg-color: transparent;
  --el-table-border-color: transparent;
  --el-table-header-bg-color: transparent;
  --el-table-header-text-color: var(--ink-muted);
  --el-table-row-hover-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
}

.catalog-table :deep(.el-table__inner-wrapper::before) {
  display: none;
}

.catalog-table :deep(.el-table__header-wrapper) {
  margin: 0 -8px 2px;
  padding: 0 8px;
  border-bottom: 1px solid rgba(49, 80, 86, 0.68);
  background: rgba(20, 48, 52, 0.62);
}

.catalog-table :deep(.el-table__header .el-table__cell) {
  height: 42px;
  border-bottom: 0;
  background: transparent;
}

.catalog-table :deep(.el-table__header .cell) {
  font-size: 9px;
  font-weight: 900;
  letter-spacing: 0.07em;
  text-transform: uppercase;
}

.catalog-table :deep(.el-table__body) {
  border-collapse: separate;
  border-spacing: 0 6px;
}

.catalog-table :deep(.el-table__cell) {
  padding: 6px 0;
  border-bottom: 0;
}

.catalog-table :deep(.el-table__body td.el-table__cell) {
  border-top: 1px solid rgba(49, 80, 86, 0.58);
  border-bottom: 1px solid rgba(49, 80, 86, 0.58);
  background: var(--paper-raised);
  transition: 160ms ease;
}

.catalog-table :deep(.el-table__body td.el-table__cell:first-child) {
  border-left: 1px solid rgba(49, 80, 86, 0.58);
  border-radius: 11px 0 0 11px;
  box-shadow: inset 3px 0 0 rgba(80, 212, 222, 0.22);
}

.catalog-table :deep(.el-table__body td.el-table__cell:last-child) {
  border-right: 1px solid rgba(49, 80, 86, 0.58);
  border-radius: 0 11px 11px 0;
}

.catalog-table :deep(.el-table__body tr:hover td.el-table__cell) {
  border-color: rgba(80, 212, 222, 0.35);
  background: #fff3f1;
}

.catalog-table :deep(.cell) {
  font-size: 11px;
}

.term-id {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  color: var(--clinical-teal);
  font-family: 'SFMono-Regular', Consolas, monospace;
  font-weight: 800;
}

.term-name strong,
.term-name small {
  display: block;
}

.term-name strong {
  color: var(--ink);
  font-size: 12px;
}

.term-name small {
  margin-top: 2px;
  overflow: hidden;
  color: var(--ink-muted);
  font-family: 'SFMono-Regular', Consolas, monospace;
  font-size: 8px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.speech-value {
  display: flex;
  min-width: 0;
  align-items: center;
  gap: 6px;
}

.speech-value > span {
  flex: 1 1 auto;
  min-width: 0;
  overflow: hidden;
  font-family: 'SFMono-Regular', Consolas, monospace;
  font-size: 10px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.speech-value :deep(.el-tag) {
  flex: 0 0 auto;
}

.department-tags {
  display: flex;
  min-width: 0;
  gap: 4px;
  overflow: hidden;
}

.department-tags :deep(.el-tag) {
  min-width: 0;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.context-count {
  display: inline-flex;
  min-width: 42px;
  height: 25px;
  align-items: center;
  justify-content: center;
  gap: 5px;
  border: 1px solid rgba(80, 212, 222, 0.16);
  border-radius: 8px;
  color: var(--ink-secondary);
  background: rgba(80, 212, 222, 0.06);
  font-weight: 900;
}

.context-count svg {
  color: var(--clinical-teal);
}

.row-detail-button {
  height: 28px;
  padding: 0 10px;
  border-color: rgba(80, 212, 222, 0.28);
  color: var(--clinical-teal);
  background: rgba(80, 212, 222, 0.06);
  font-size: 10px;
  font-weight: 900;
}

.row-detail-button:hover {
  border-color: var(--clinical-teal);
  color: #09282d;
  background: var(--clinical-teal);
}

.catalog-pagination {
  display: flex;
  flex: 0 0 36px;
  align-items: center;
  justify-content: space-between;
  color: var(--ink-muted);
  font-size: 10px;
}

:global(.term-detail-dialog) {
  display: flex;
  height: min(760px, calc(100dvh - 32px));
  flex-direction: column;
  margin: 16px auto !important;
  overflow: hidden;
}

:global(.term-detail-dialog .el-dialog__header) {
  flex: 0 0 auto;
  padding: 18px 22px 12px;
  border-bottom: 1px solid rgba(49, 80, 86, 0.65);
}

:global(.term-detail-dialog .el-dialog__body) {
  min-height: 0;
  flex: 1 1 auto;
  overflow: hidden;
  padding: 10px 22px 18px;
}

.term-detail__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-right: 34px;
}

.term-detail__header span,
.term-detail__header h2 {
  margin: 0;
}

.term-detail__header > div > span {
  color: var(--clinical-teal);
  font-size: 8px;
  font-weight: 900;
  letter-spacing: 0.12em;
}

.term-detail__header h2 {
  margin-top: 3px;
  font-size: 21px;
}

.term-detail-tabs {
  height: 100%;
}

.term-detail-tabs :deep(.el-tabs__content) {
  height: calc(100% - 54px);
  overflow: hidden;
}

.term-detail-tabs :deep(.el-tab-pane) {
  height: 100%;
  overflow: hidden;
}

.detail-section-heading {
  display: flex;
  align-items: baseline;
  gap: 10px;
  margin: 3px 0 8px;
}

.detail-section-heading span {
  color: var(--clinical-teal);
  font-size: 8px;
  font-weight: 900;
  letter-spacing: 0.08em;
}

.detail-section-heading strong {
  color: var(--ink);
  font-size: 13px;
}

.detail-section-heading--speech {
  margin-top: 14px;
}

.detail-field-grid,
.clinical-field-grid {
  display: grid;
  gap: 8px;
}

.detail-field-grid--canonical {
  grid-template-columns: repeat(5, minmax(0, 1fr));
}

.detail-field-grid--speech {
  grid-template-columns: repeat(4, minmax(0, 1fr));
}

.detail-field-grid--context {
  margin-top: 12px;
  grid-template-columns: repeat(4, minmax(0, 1fr));
}

.detail-field-grid--audit {
  margin-top: 12px;
  grid-template-columns: repeat(4, minmax(0, 1fr));
}

.clinical-field-grid {
  margin-top: 12px;
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

:deep(.detail-field) {
  position: relative;
  min-width: 0;
  padding: 10px 11px;
  overflow: hidden;
  border: 1px solid rgba(49, 80, 86, 0.76);
  border-radius: 11px;
  background: var(--paper-raised);
  box-shadow: inset 3px 0 0 rgba(80, 212, 222, 0.18);
}

:deep(.detail-field--wide) {
  grid-column: span 2;
}

:deep(.detail-field dt) {
  color: var(--clinical-teal);
  font-size: 8px;
  font-weight: 900;
  letter-spacing: 0.05em;
  text-transform: uppercase;
}

:deep(.detail-field dd) {
  margin: 5px 0 0;
  overflow: hidden;
  color: var(--ink);
  font-size: 11px;
  font-weight: 650;
  line-height: 1.42;
  overflow-wrap: anywhere;
}

.clinical-field-grid :deep(.detail-field) {
  min-height: 112px;
}

.context-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding-bottom: 10px;
  border-bottom: 1px solid rgba(49, 80, 86, 0.65);
}

.context-selector {
  width: min(480px, 48%);
}

@media (max-height: 760px) {
  .catalog-table :deep(.el-table__cell) {
    padding: 5px 0;
  }

  :global(.term-detail-dialog .el-dialog__header) {
    padding-top: 12px;
    padding-bottom: 8px;
  }

  :deep(.detail-field) {
    padding: 7px 9px;
  }
}

/* The medical catalogue uses one continuous editorial surface instead of card rows. */
.catalog-page {
  gap: 14px;
}

.catalog-page__heading {
  flex: 0 0 auto;
  align-items: flex-start;
}

.catalog-page__heading h1 {
  color: var(--ink);
  font-size: 30px;
  font-weight: 900;
  letter-spacing: -0.035em;
  line-height: 1.1;
}

.catalog-page__heading p {
  margin: 8px 0 0;
  color: var(--ink-secondary);
  font-size: 14px;
  font-weight: 600;
}

.catalog-page__summary {
  display: flex;
  align-items: center;
  gap: 0;
  margin-top: 14px;
  color: var(--ink-muted);
  font-size: 13px;
}

.catalog-page__summary span {
  padding: 0 18px;
  border-left: 1px solid var(--outline);
}

.catalog-page__summary span:first-child {
  padding-left: 0;
  border-left: 0;
}

.catalog-page__summary strong {
  margin-left: 6px;
  color: var(--ink);
  font-size: 14px;
}

.catalog-filter-card {
  border-color: var(--outline);
  background: var(--paper-raised);
}

.catalog-filter-card :deep(.el-card__body) {
  padding: 10px 12px;
}

.catalog-filters {
  grid-template-columns: minmax(250px, 1.25fr) minmax(200px, 0.95fr) 150px auto;
}

.catalog-filters :deep(.el-form-item) {
  margin: 0;
}

.catalog-filters :deep(.el-input__wrapper),
.catalog-filters :deep(.el-select__wrapper) {
  min-height: 38px;
  box-shadow: 0 0 0 1px var(--outline) inset;
}

.catalog-table-region {
  display: flex;
  flex-direction: column;
  border-color: var(--outline);
  border-radius: 12px;
  background: var(--paper-raised);
  box-shadow: 0 10px 32px rgba(112, 65, 66, 0.055);
}

.catalog-table {
  min-height: 0;
  flex: 1 1 auto;
  padding: 0;
  --el-table-bg-color: var(--paper-raised);
  --el-table-border-color: var(--outline);
  --el-table-header-bg-color: #fffaf7;
  --el-table-header-text-color: var(--ink-secondary);
  --el-table-row-hover-bg-color: #fff3f1;
  --el-table-tr-bg-color: var(--paper-raised);
}

.catalog-table :deep(.el-table__header-wrapper) {
  margin: 0;
  padding: 0;
  border-bottom: 1px solid var(--outline);
  background: #fffaf7;
}

.catalog-table :deep(.el-table__header .el-table__cell) {
  height: 44px;
  background: #fffaf7;
}

.catalog-table :deep(.el-table__header .cell) {
  color: var(--ink-secondary);
  font-size: 13px;
  font-weight: 900;
  letter-spacing: 0;
  text-transform: none;
}

.catalog-table :deep(.el-table__body) {
  border-collapse: collapse;
  border-spacing: 0;
}

.catalog-table :deep(.el-table__cell) {
  height: 47px;
  padding: 5px 0;
}

.catalog-table :deep(.el-table__body td.el-table__cell),
.catalog-table :deep(.el-table__body td.el-table__cell:first-child),
.catalog-table :deep(.el-table__body td.el-table__cell:last-child) {
  border: 0;
  border-bottom: 1px solid #f0dfdb;
  border-radius: 0;
  background: var(--paper-raised);
  box-shadow: none;
}

.catalog-table :deep(.el-table__body tr:hover td.el-table__cell) {
  border-color: #f0dfdb;
  background: #fff3f1;
}

.catalog-table :deep(.el-table__body tr.is-selected-term td.el-table__cell) {
  background: #fff0ef;
}

.catalog-table :deep(.cell) {
  color: var(--ink-secondary);
  font-size: 15px;
  line-height: 1.45;
}

.term-id {
  gap: 0;
  color: var(--ink-muted);
  font-size: 12px;
  font-weight: 700;
  white-space: nowrap;
}

.term-name strong {
  color: var(--ink);
  font-size: 16px;
  font-weight: 750;
}

.term-name small {
  font-size: 12px;
}

.speech-value > span {
  color: var(--ink-secondary);
  font-size: 13px;
}

.department-tags :deep(.el-tag) {
  border-color: #efd1d0;
  color: #a34e57;
  background: #fff0ef;
}

.context-count {
  min-width: 0;
  height: auto;
  border: 0;
  color: var(--ink-secondary);
  background: transparent;
  font-weight: 750;
}

.row-detail-button {
  height: 26px;
  padding: 0 4px;
  border: 0;
  color: var(--clinical-teal);
  background: transparent;
  font-size: 13px;
}

.row-detail-button:hover {
  color: var(--clinical-teal-strong);
  background: transparent;
}

.catalog-pagination {
  flex: 0 0 46px;
  padding: 0 14px;
  border-top: 1px solid var(--outline);
  background: #fffaf7;
  font-size: 13px;
}

.catalog-table :deep(.el-table__inner-wrapper) {
  display: flex;
  height: 100%;
  min-height: 0;
  flex-direction: column;
}

.catalog-table :deep(.el-table__header-wrapper) {
  flex: 0 0 auto;
}

.catalog-table :deep(.el-table__body-wrapper) {
  min-height: 0;
  flex: 1 1 auto;
}

.catalog-table :deep(.el-table__body-wrapper .el-scrollbar),
.catalog-table :deep(.el-table__body-wrapper .el-scrollbar__wrap),
.catalog-table :deep(.el-table__body-wrapper .el-scrollbar__view),
.catalog-table :deep(.el-table__body),
.catalog-table :deep(.el-table__body tbody) {
  height: 100%;
}

:global(.term-detail-drawer) {
  background: var(--paper-raised);
  box-shadow: -18px 0 54px rgba(112, 65, 66, 0.14);
}

:global(.term-detail-drawer .el-drawer__header) {
  flex: 0 0 auto;
  margin: 0;
  padding: 26px 28px 20px;
  border-bottom: 1px solid var(--outline);
}

:global(.term-detail-drawer .el-drawer__body) {
  min-height: 0;
  overflow: hidden;
  padding: 16px 28px 24px;
}

:global(.term-detail-drawer .el-drawer__close-btn) {
  font-size: 24px;
}

.term-detail__header {
  width: 100%;
  padding-right: 8px;
}

.term-detail__header > div > span {
  color: var(--ink-muted);
  font-size: 12px;
}

.term-detail__header h2 {
  margin-top: 7px;
  color: var(--ink);
  font-size: 30px;
}

.term-detail__header :deep(.el-tag) {
  height: 30px;
  padding: 0 12px;
  font-size: 14px;
}

.term-detail-tabs :deep(.el-tabs__item) {
  height: 46px;
  font-size: 16px;
  font-weight: 800;
}

.term-detail-tabs :deep(.el-tabs__content) {
  height: calc(100% - 46px);
}

.detail-field-grid,
.clinical-field-grid {
  gap: 0 16px;
}

.detail-field-grid--canonical,
.detail-field-grid--speech,
.detail-field-grid--context,
.detail-field-grid--audit {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.clinical-field-grid {
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

:deep(.detail-field--wide) {
  grid-column: 1 / -1;
}

:deep(.detail-field) {
  padding: 13px 0;
  border: 0;
  border-bottom: 1px solid #f0dfdb;
  border-radius: 0;
  background: transparent;
  box-shadow: none;
}

:deep(.detail-field dt) {
  color: var(--ink-muted);
  font-size: 12px;
  line-height: 1.35;
}

:deep(.detail-field dd) {
  margin-top: 6px;
  color: var(--ink);
  font-size: 15px;
  font-weight: 700;
  line-height: 1.5;
}

.clinical-field-grid :deep(.detail-field) {
  min-height: 0;
}

.detail-section-heading {
  margin: 4px 0 2px;
  padding-bottom: 7px;
  border-bottom: 1px solid var(--outline);
}

.detail-section-heading span {
  color: var(--clinical-teal);
  font-size: 12px;
}

.detail-section-heading strong {
  font-size: 17px;
}

.context-toolbar {
  align-items: stretch;
  flex-direction: column;
  gap: 8px;
}

.context-selector {
  width: 100%;
}

.context-selector :deep(.el-select__wrapper) {
  min-height: 42px;
  font-size: 15px;
}

.context-toolbar :deep(.el-radio-button__inner) {
  padding: 8px 15px;
  font-size: 14px;
}

@media (max-height: 760px) {
  .catalog-page {
    gap: 9px;
  }

  .catalog-page__heading p {
    display: none;
  }

  .catalog-page__summary {
    margin-top: 7px;
  }

  .catalog-table :deep(.el-table__cell) {
    height: 39px;
    padding: 2px 0;
  }

  .catalog-pagination {
    flex-basis: 42px;
  }

  :global(.term-detail-drawer .el-drawer__header) {
    padding: 8px 24px;
  }

  :global(.term-detail-drawer .el-drawer__body) {
    padding: 8px 24px 12px;
  }

  .term-detail-tabs :deep(.el-tabs__item) {
    height: 42px;
  }

  :deep(.detail-field) {
    padding: 5px 0;
  }

  .detail-section-heading {
    margin: 2px 0 0;
    padding-bottom: 4px;
  }

  .detail-field-grid--canonical,
  .detail-field-grid--speech,
  .detail-field-grid--context,
  .detail-field-grid--audit {
    grid-template-columns: repeat(4, minmax(0, 1fr));
  }

  :deep(.detail-field--wide) {
    grid-column: span 2;
  }
}

.catalog-page__heading > .el-button {
  flex: 0 0 auto;
}

.row-actions {
  display: flex;
  width: 100%;
  align-items: center;
  justify-content: center;
  gap: 12px;
  overflow: visible;
  white-space: nowrap;
}

.row-actions :deep(.el-button) {
  min-width: 32px;
  margin: 0;
  padding: 0;
  overflow: visible;
  font-size: 13px;
  text-overflow: clip;
}

.catalog-table :deep(.el-table__body tr.is-disabled-term td.el-table__cell) {
  border-color: #efb7b7;
  background: #fff0f0;
}

.catalog-table :deep(.el-table__body tr.is-disabled-term td.el-table__cell:first-child) {
  box-shadow: inset 4px 0 0 #d95763;
}

.catalog-table :deep(.el-table__body tr.is-disabled-term:hover td.el-table__cell) {
  border-color: #df9098;
  background: #ffe6e7;
}

.catalog-table :deep(.el-table__body tr.is-disabled-term .term-id),
.catalog-table :deep(.el-table__body tr.is-disabled-term .term-name strong) {
  color: #b63e4c;
}

.context-command-bar {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 8px;
  margin-bottom: 8px;
}

.mutation-form :deep(.el-form-item__label),
:global(.context-mutation-dialog .el-form-item__label) {
  color: var(--ink-secondary);
  font-size: 14px;
  font-weight: 800;
}

:global(.context-mutation-dialog) {
  max-height: calc(100dvh - 32px);
  margin: 16px auto !important;
  overflow: hidden;
}

:global(.context-mutation-dialog .el-dialog__body) {
  max-height: calc(100dvh - 168px);
  overflow-y: auto;
  padding-top: 10px;
  padding-bottom: 8px;
}

.context-mutation-form {
  display: grid;
  gap: 0 14px;
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.context-mutation-form :deep(.el-form-item) {
  min-width: 0;
  margin-bottom: 12px;
}

.context-mutation-form :deep(.el-select) {
  width: 100%;
}

.context-form-switches :deep(.el-form-item__content) {
  display: flex;
  min-height: 40px;
  align-items: center;
  gap: 18px;
}

@media (max-width: 1100px) {
  .context-mutation-form {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
</style>
