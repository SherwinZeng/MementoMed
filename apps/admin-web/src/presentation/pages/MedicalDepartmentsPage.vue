<template>
  <section class="department-page">
    <header class="department-page__heading">
      <div>
        <h1>医学科室词库</h1>
        <p>查看科室覆盖、规范词条规模与科室临床语境。</p>
      </div>
      <div class="department-heading-actions">
        <ElTag type="primary" effect="plain" round>
          {{ currentTotal.toLocaleString('zh-CN') }} 个科室
        </ElTag>
        <ElButton type="primary" @click="openCreateDepartment">
          <Plus :size="16" />
          新增科室词库
        </ElButton>
      </div>
    </header>

    <ElCard class="department-filter-card" shadow="never">
      <ElForm class="department-filters" inline @submit.prevent="applyFilters">
        <ElFormItem>
          <ElInput
            v-model="filters.keyword"
            clearable
            maxlength="255"
            placeholder="输入中文名、英文名或编码"
            @clear="applyFilters"
            @keyup.enter="applyFilters"
          >
            <template #prefix><Search :size="15" /></template>
          </ElInput>
        </ElFormItem>
        <ElFormItem>
          <ElSelect v-model="filters.enabled" @change="applyFilters">
            <ElOption label="全部状态" value="ALL" />
            <ElOption label="已启用" value="ENABLED" />
            <ElOption label="已停用" value="DISABLED" />
          </ElSelect>
        </ElFormItem>
        <ElFormItem class="department-filters__actions">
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

    <div class="department-table-region">
      <ElSkeleton v-if="state.status === 'idle' || state.status === 'loading'" :rows="8" animated />
      <ElResult
        v-else-if="state.status === 'error'"
        icon="error"
        :title="state.error.title"
        :sub-title="state.error.description"
      >
        <template #extra>
          <ElButton type="primary" @click="loadDepartments">重新加载</ElButton>
        </template>
      </ElResult>
      <ElEmpty v-else-if="state.data.items.length === 0" description="没有匹配的医学科室" />

      <ElTable
        v-else
        :data="state.data.items"
        :row-class-name="departmentRowClassName"
        class="department-table"
      >
        <ElTableColumn prop="displayOrder" label="顺序" width="74" align="center">
          <template #default="scope">
            <span class="department-order">{{ scope.row.displayOrder }}</span>
          </template>
        </ElTableColumn>
        <ElTableColumn label="医学科室" min-width="260">
          <template #default="scope">
            <div class="department-name">
              <div><Stethoscope :size="16" /></div>
              <span>
                <strong>{{ scope.row.chineseName }}</strong>
                <small>{{ scope.row.englishName }}</small>
              </span>
            </div>
          </template>
        </ElTableColumn>
        <ElTableColumn prop="code" label="科室编码" min-width="210" show-overflow-tooltip>
          <template #default="scope"><span class="department-code">{{ scope.row.code }}</span></template>
        </ElTableColumn>
        <ElTableColumn prop="canonicalTermCount" label="规范词条" width="130" align="right">
          <template #default="scope">
            <span class="department-measure">
              <strong>{{ scope.row.canonicalTermCount.toLocaleString('zh-CN') }}</strong>
              <small>TERMS</small>
            </span>
          </template>
        </ElTableColumn>
        <ElTableColumn prop="contextCount" label="科室语境" width="130" align="right">
          <template #default="scope">
            <span class="department-measure">
              <strong>{{ scope.row.contextCount.toLocaleString('zh-CN') }}</strong>
              <small>CONTEXTS</small>
            </span>
          </template>
        </ElTableColumn>
        <ElTableColumn label="状态" width="90" align="center">
          <template #default="scope">
            <ElTag :type="scope.row.enabled ? 'success' : 'danger'" size="small" effect="plain" round>
              {{ scope.row.enabled ? '启用' : '停用' }}
            </ElTag>
          </template>
        </ElTableColumn>
        <ElTableColumn label="更新时间" width="152">
          <template #default="scope">{{ formatAdminDateTime(scope.row.updatedAt) }}</template>
        </ElTableColumn>
        <ElTableColumn label="操作" width="116" align="center" fixed="right">
          <template #default="scope">
            <div class="department-row-actions">
              <ElButton link type="primary" @click="openEditDepartment(scope.row)">编辑</ElButton>
              <ElButton
                v-if="scope.row.enabled"
                link
                type="danger"
                @click="deactivateDepartment(scope.row)"
              >停用</ElButton>
              <ElButton
                v-else
                link
                type="success"
                @click="activateDepartment(scope.row)"
              >启用</ElButton>
            </div>
          </template>
        </ElTableColumn>
      </ElTable>
    </div>

    <footer v-if="state.status === 'success'" class="department-pagination">
      <span>共 {{ state.data.totalElements.toLocaleString('zh-CN') }} 个科室</span>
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

    <ElDialog
      v-model="departmentFormVisible"
      :title="departmentFormMode === 'create' ? '新增医学科室词库' : '编辑医学科室词库'"
      width="620px"
      destroy-on-close
      append-to-body
    >
      <ElForm label-position="top" class="department-mutation-form" @submit.prevent="saveDepartment">
        <ElFormItem label="Department code" required>
          <ElInput
            v-model="departmentForm.code"
            maxlength="64"
            placeholder="例如 cardiovascular_medicine"
            :disabled="departmentFormMode === 'edit'"
          />
        </ElFormItem>
        <ElFormItem label="显示顺序" required>
          <ElInputNumber v-model="departmentForm.displayOrder" :min="1" :max="9999" controls-position="right" />
        </ElFormItem>
        <ElFormItem label="科室中文名" required>
          <ElInput v-model="departmentForm.chineseName" maxlength="64" />
        </ElFormItem>
        <ElFormItem label="Department English name" required>
          <ElInput v-model="departmentForm.englishName" maxlength="128" />
        </ElFormItem>
        <ElFormItem label="状态">
          <ElSwitch v-model="departmentForm.enabled" active-text="启用" inactive-text="停用" />
        </ElFormItem>
      </ElForm>
      <template #footer>
        <ElButton @click="departmentFormVisible = false">取消</ElButton>
        <ElButton type="primary" :loading="mutationPending" @click="saveDepartment">保存</ElButton>
      </template>
    </ElDialog>
  </section>
</template>

<script setup lang="ts">
import { Plus, RotateCcw, Search, Stethoscope } from '@lucide/vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { computed, onMounted, reactive, ref, shallowRef } from 'vue';

import { useAdminContainer } from '@/bootstrap/admin-container';
import type { EnabledFilter } from '@/domain/catalog/entities/catalog-query';
import type { MedicalDepartment } from '@/domain/catalog/entities/medical-department';
import { departmentCode, type DepartmentCode } from '@/domain/catalog/entities/medical-term';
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

const { listMedicalDepartments, manageMedicalCatalog } = useAdminContainer();
const state = shallowRef<AsyncQueryState<Page<MedicalDepartment>>>({ status: 'idle' });
const pageNumber = ref(1);
const departmentFormVisible = ref(false);
const departmentFormMode = ref<'create' | 'edit'>('create');
const editingDepartmentCode = ref<DepartmentCode | null>(null);
const mutationPending = ref(false);
let latestRequest = 0;

const departmentForm = reactive({
  code: '',
  chineseName: '',
  englishName: '',
  displayOrder: 1,
  enabled: true,
});

const filters = reactive<{
  keyword: string;
  enabled: EnabledFilter;
  pageSize: AdminPageSize;
}>({ keyword: '', enabled: 'ALL', pageSize: 8 });

const currentTotal = computed(() =>
  state.value.status === 'success' ? state.value.data.totalElements : 0,
);

async function loadDepartments(): Promise<void> {
  const request = ++latestRequest;
  state.value = { status: 'loading' };
  try {
    const data = await listMedicalDepartments.execute({
      pageNumber: pageNumber.value,
      pageSize: filters.pageSize,
      ...(filters.keyword.trim() ? { keyword: filters.keyword.trim() } : {}),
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

function applyFilters(): void {
  pageNumber.value = 1;
  void loadDepartments();
}

function resetFilters(): void {
  filters.keyword = '';
  filters.enabled = 'ALL';
  pageNumber.value = 1;
  void loadDepartments();
}

function changePage(nextPage: number): void {
  pageNumber.value = nextPage;
  void loadDepartments();
}

function changePageSize(pageSize: number): void {
  if (!ADMIN_PAGE_SIZE_OPTIONS.includes(pageSize as AdminPageSize)) return;
  filters.pageSize = pageSize as AdminPageSize;
  pageNumber.value = 1;
  void loadDepartments();
}

function openCreateDepartment(): void {
  departmentFormMode.value = 'create';
  editingDepartmentCode.value = null;
  departmentForm.code = '';
  departmentForm.chineseName = '';
  departmentForm.englishName = '';
  departmentForm.displayOrder = currentTotal.value + 1;
  departmentForm.enabled = true;
  departmentFormVisible.value = true;
}

function openEditDepartment(department: MedicalDepartment): void {
  departmentFormMode.value = 'edit';
  editingDepartmentCode.value = department.code;
  departmentForm.code = department.code;
  departmentForm.chineseName = department.chineseName;
  departmentForm.englishName = department.englishName;
  departmentForm.displayOrder = department.displayOrder;
  departmentForm.enabled = department.enabled;
  departmentFormVisible.value = true;
}

async function saveDepartment(): Promise<void> {
  if (
    departmentForm.code.trim().length === 0 ||
    departmentForm.chineseName.trim().length === 0 ||
    departmentForm.englishName.trim().length === 0
  ) {
    ElMessage.warning('请完整填写科室编码、中文名和英文名。');
    return;
  }
  mutationPending.value = true;
  try {
    const draft = {
      code: departmentCode(departmentForm.code),
      chineseName: departmentForm.chineseName.trim(),
      englishName: departmentForm.englishName.trim(),
      displayOrder: departmentForm.displayOrder,
      enabled: departmentForm.enabled,
    };
    if (departmentFormMode.value === 'create') {
      await manageMedicalCatalog.createDepartment(draft);
    } else {
      await manageMedicalCatalog.updateDepartment(requireEditingDepartmentCode(), draft);
    }
    departmentFormVisible.value = false;
    await loadDepartments();
    ElMessage.success(departmentFormMode.value === 'create' ? '医学科室词库已创建。' : '医学科室词库已更新。');
  } catch (error) {
    ElMessage.error(toQueryFailure(error).description);
  } finally {
    mutationPending.value = false;
  }
}

async function deactivateDepartment(department: MedicalDepartment): Promise<void> {
  try {
    await ElMessageBox.confirm(
      `确认停用 “${department.chineseName}” 吗？科室词汇关系不会被删除。`,
      '停用医学科室词库',
      { confirmButtonText: '确认停用', cancelButtonText: '取消', type: 'warning' },
    );
    await manageMedicalCatalog.deactivateDepartment(department.code);
    await loadDepartments();
    ElMessage.success('医学科室词库已停用。');
  } catch (error) {
    if (error === 'cancel' || error === 'close') return;
    ElMessage.error(toQueryFailure(error).description);
  }
}

async function activateDepartment(department: MedicalDepartment): Promise<void> {
  try {
    await manageMedicalCatalog.activateDepartment(department.code);
    await loadDepartments();
    ElMessage.success('医学科室词库已启用。');
  } catch (error) {
    ElMessage.error(toQueryFailure(error).description);
  }
}

function departmentRowClassName({ row }: { readonly row: MedicalDepartment }): string {
  return row.enabled ? '' : 'is-disabled-department';
}

function requireEditingDepartmentCode(): DepartmentCode {
  if (editingDepartmentCode.value === null) {
    throw new Error('The medical department edit target is missing.');
  }
  return editingDepartmentCode.value;
}

onMounted(loadDepartments);
</script>

<style scoped>
.department-page {
  display: flex;
  height: 100%;
  min-height: 0;
  flex-direction: column;
  gap: 12px;
  overflow: hidden;
}

.department-page__heading {
  display: flex;
  flex: 0 0 42px;
  align-items: center;
  justify-content: space-between;
}

.department-page__heading span,
.department-page__heading h1 {
  margin: 0;
}

.department-page__heading > div > span {
  color: var(--clinical-teal);
  font-size: 8px;
  font-weight: 900;
  letter-spacing: 0.12em;
}

.department-page__heading h1 {
  margin-top: 2px;
  font-size: 20px;
}

.department-filter-card {
  flex: 0 0 auto;
  border-color: var(--outline);
  background: rgba(20, 48, 52, 0.9);
}

.department-filter-card :deep(.el-card__body) {
  padding: 11px 13px 1px;
}

.department-filters {
  display: grid;
  align-items: end;
  gap: 10px;
  grid-template-columns: minmax(330px, 1fr) 150px auto;
}

.department-filters :deep(.el-form-item) {
  display: grid;
  margin: 0 0 10px;
}

.department-filters :deep(.el-form-item__label) {
  height: 20px;
  justify-content: flex-start;
  padding: 0;
  color: var(--ink-muted);
  font-size: 10px;
  line-height: 20px;
}

.department-filters :deep(.el-input),
.department-filters :deep(.el-select) {
  width: 100%;
}

.department-filters__actions :deep(.el-form-item__content) {
  display: flex;
  flex-wrap: nowrap;
}

.department-table-region {
  min-height: 0;
  flex: 1 1 auto;
  overflow: hidden;
  border: 1px solid rgba(49, 80, 86, 0.72);
  border-radius: 15px;
  background: var(--paper-raised);
}

.department-table {
  height: 100%;
  padding: 0 8px;
  --el-table-bg-color: transparent;
  --el-table-border-color: transparent;
  --el-table-header-bg-color: transparent;
  --el-table-header-text-color: var(--ink-muted);
  --el-table-row-hover-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
}

.department-table :deep(.el-table__inner-wrapper::before) {
  display: none;
}

.department-table :deep(.el-table__header-wrapper) {
  margin: 0 -8px 2px;
  padding: 0 8px;
  border-bottom: 1px solid rgba(49, 80, 86, 0.68);
  background: rgba(20, 48, 52, 0.62);
}

.department-table :deep(.el-table__header .el-table__cell) {
  height: 42px;
  border-bottom: 0;
  background: transparent;
}

.department-table :deep(.el-table__header .cell) {
  font-size: 9px;
  font-weight: 900;
  letter-spacing: 0.07em;
  text-transform: uppercase;
}

.department-table :deep(.el-table__body) {
  border-collapse: separate;
  border-spacing: 0 6px;
}

.department-table :deep(.el-table__cell) {
  padding: 6px 0;
  border-bottom: 0;
}

.department-table :deep(.el-table__body td.el-table__cell) {
  border-top: 1px solid rgba(49, 80, 86, 0.58);
  border-bottom: 1px solid rgba(49, 80, 86, 0.58);
  background: var(--paper-raised);
  transition: 160ms ease;
}

.department-table :deep(.el-table__body td.el-table__cell:first-child) {
  border-left: 1px solid rgba(49, 80, 86, 0.58);
  border-radius: 11px 0 0 11px;
  box-shadow: inset 3px 0 0 rgba(80, 212, 222, 0.22);
}

.department-table :deep(.el-table__body td.el-table__cell:last-child) {
  border-right: 1px solid rgba(49, 80, 86, 0.58);
  border-radius: 0 11px 11px 0;
}

.department-table :deep(.el-table__body tr:hover td.el-table__cell) {
  border-color: rgba(80, 212, 222, 0.35);
  background: #fff3f1;
}

.department-table :deep(.cell) {
  font-size: 11px;
}

.department-order {
  display: inline-grid;
  width: 28px;
  height: 28px;
  place-items: center;
  border: 1px solid var(--clinical-teal-border);
  border-radius: 50%;
  color: #09282d;
  background: var(--clinical-teal);
  font-weight: 900;
  box-shadow: 0 5px 12px rgba(80, 212, 222, 0.18);
}

.department-name {
  display: flex;
  align-items: center;
  gap: 10px;
}

.department-name > div {
  display: grid;
  width: 34px;
  height: 34px;
  flex: 0 0 auto;
  place-items: center;
  border: 1px solid rgba(80, 212, 222, 0.18);
  border-radius: 10px;
  color: var(--clinical-teal);
  background: var(--clinical-teal-soft);
}

.department-name strong,
.department-name small {
  display: block;
}

.department-name strong {
  color: var(--ink);
  font-size: 12px;
}

.department-name small {
  color: var(--ink-muted);
  font-size: 9px;
}

.department-code {
  color: var(--ink-muted);
  font-family: 'SFMono-Regular', Consolas, monospace;
  font-size: 10px;
}

.department-measure {
  display: inline-flex;
  min-width: 78px;
  align-items: baseline;
  justify-content: flex-end;
  gap: 5px;
  padding: 5px 7px;
  border: 1px solid rgba(80, 212, 222, 0.12);
  border-radius: 8px;
  background: rgba(80, 212, 222, 0.045);
}

.department-measure strong {
  color: var(--clinical-teal);
  font-size: 13px;
}

.department-measure small {
  color: var(--ink-muted);
  font-size: 7px;
  font-weight: 900;
  letter-spacing: 0.05em;
}

.department-pagination {
  display: flex;
  flex: 0 0 36px;
  align-items: center;
  justify-content: space-between;
  color: var(--ink-muted);
  font-size: 10px;
}

@media (max-height: 760px) {
  .department-table :deep(.el-table__cell) {
    padding: 5px 0;
  }
}

.department-page {
  gap: 14px;
}

.department-page__heading {
  flex: 0 0 auto;
  align-items: flex-start;
}

.department-page__heading h1 {
  color: var(--ink);
  font-size: 30px;
  font-weight: 900;
  letter-spacing: -0.035em;
  line-height: 1.1;
}

.department-page__heading p {
  margin: 8px 0 0;
  color: var(--ink-secondary);
  font-size: 14px;
}

.department-filter-card {
  border-color: var(--outline);
  background: var(--paper-raised);
}

.department-filter-card :deep(.el-card__body) {
  padding: 10px 12px;
}

.department-filters {
  grid-template-columns: minmax(330px, 1fr) 160px auto;
}

.department-filters :deep(.el-form-item) {
  margin: 0;
}

.department-filters :deep(.el-input__wrapper),
.department-filters :deep(.el-select__wrapper) {
  min-height: 38px;
  box-shadow: 0 0 0 1px var(--outline) inset;
}

.department-table-region {
  border-color: var(--outline);
  border-radius: 12px;
  background: var(--paper-raised);
  box-shadow: 0 10px 32px rgba(112, 65, 66, 0.055);
}

.department-table {
  padding: 0;
  --el-table-bg-color: var(--paper-raised);
  --el-table-border-color: var(--outline);
  --el-table-header-bg-color: #fffaf7;
  --el-table-header-text-color: var(--ink-secondary);
  --el-table-row-hover-bg-color: #fff3f1;
  --el-table-tr-bg-color: var(--paper-raised);
}

.department-table :deep(.el-table__header-wrapper) {
  margin: 0;
  padding: 0;
  border-bottom: 1px solid var(--outline);
  background: #fffaf7;
}

.department-table :deep(.el-table__header .el-table__cell) {
  height: 44px;
  background: #fffaf7;
}

.department-table :deep(.el-table__header .cell) {
  color: var(--ink-secondary);
  font-size: 13px;
  letter-spacing: 0;
  text-transform: none;
}

.department-table :deep(.el-table__body) {
  border-collapse: collapse;
  border-spacing: 0;
}

.department-table :deep(.el-table__cell) {
  height: 51px;
  padding: 5px 0;
}

.department-table :deep(.el-table__body td.el-table__cell),
.department-table :deep(.el-table__body td.el-table__cell:first-child),
.department-table :deep(.el-table__body td.el-table__cell:last-child) {
  border: 0;
  border-bottom: 1px solid #f0dfdb;
  border-radius: 0;
  background: var(--paper-raised);
  box-shadow: none;
}

.department-table :deep(.el-table__body tr:hover td.el-table__cell) {
  border-color: #f0dfdb;
  background: #fff3f1;
}

.department-table :deep(.cell) {
  color: var(--ink-secondary);
  font-size: 15px;
  line-height: 1.45;
}

.department-order {
  width: 30px;
  height: 30px;
  border-color: #efc7c7;
  color: var(--clinical-teal-strong);
  background: #fff0ef;
  box-shadow: none;
}

.department-name > div {
  width: 38px;
  height: 38px;
  border-color: #efd1d0;
  color: var(--clinical-teal);
  background: #fff0ef;
}

.department-name strong {
  color: var(--ink);
  font-size: 16px;
}

.department-name small {
  font-size: 12px;
}

.department-code {
  color: var(--ink-muted);
  font-size: 13px;
}

.department-measure {
  border: 0;
  background: transparent;
}

.department-measure strong {
  color: var(--ink);
  font-size: 16px;
}

.department-measure small {
  font-size: 10px;
}

.department-pagination {
  color: var(--ink-muted);
  font-size: 13px;
}

.department-table :deep(.el-table__inner-wrapper) {
  display: flex;
  height: 100%;
  min-height: 0;
  flex-direction: column;
}

.department-table :deep(.el-table__header-wrapper) {
  flex: 0 0 auto;
}

.department-table :deep(.el-table__body-wrapper) {
  min-height: 0;
  flex: 1 1 auto;
}

.department-table :deep(.el-table__body-wrapper .el-scrollbar),
.department-table :deep(.el-table__body-wrapper .el-scrollbar__wrap),
.department-table :deep(.el-table__body-wrapper .el-scrollbar__view),
.department-table :deep(.el-table__body),
.department-table :deep(.el-table__body tbody) {
  height: 100%;
}

@media (max-height: 760px) {
  .department-page__heading p {
    display: none;
  }

  .department-table :deep(.el-table__cell) {
    height: 42px;
    padding: 1px 0;
  }
}

.department-heading-actions,
.department-row-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  white-space: nowrap;
}

.department-row-actions {
  justify-content: center;
}

.department-row-actions :deep(.el-button) {
  min-width: 32px;
  margin: 0;
  padding: 0;
  overflow: visible;
  font-size: 13px;
  text-overflow: clip;
}

.department-table :deep(.el-table__body tr.is-disabled-department td.el-table__cell) {
  border-color: #efb7b7;
  background: #fff0f0;
}

.department-table :deep(.el-table__body tr.is-disabled-department:hover td.el-table__cell) {
  border-color: #df9098;
  background: #ffe6e7;
}

.department-table :deep(.el-table__body tr.is-disabled-department .department-order) {
  border-color: #e99ca4;
  color: #b63e4c;
  background: #ffe2e4;
}

.department-table :deep(.el-table__body tr.is-disabled-department .department-name strong),
.department-table :deep(.el-table__body tr.is-disabled-department .department-code) {
  color: #b63e4c;
}

.department-mutation-form {
  display: grid;
  gap: 0 16px;
  grid-template-columns: repeat(2, minmax(0, 1fr));
}

.department-mutation-form :deep(.el-form-item:last-child) {
  grid-column: 1 / -1;
}

.department-mutation-form :deep(.el-form-item__label) {
  color: var(--ink-secondary);
  font-size: 14px;
  font-weight: 800;
}

.department-mutation-form :deep(.el-input-number) {
  width: 100%;
}
</style>
