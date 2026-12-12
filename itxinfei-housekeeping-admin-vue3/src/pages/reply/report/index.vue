<!-- 评价举报处理（OP-EVL-002）：查看举报列表，隐藏评价/警告用户或驳回举报，必填处理说明 -->
<template>
  <div class="base-up-wapper bgTable min-h">
    <div class="toolbar">
      <span class="text-muted">
        处理用户举报的评价/回复；隐藏评价走逻辑删除，原始内容与操作日志保留，不做物理删除。
      </span>
    </div>

    <base-search-form
      :fields="searchFields"
      label-width="80px"
      @search="onSearch"
      @reset="onSearch"
    />

    <base-table-list
      :columns="columns"
      :list-data="listData"
      :pagination="pagination"
      :loading="loading"
      :with-sort="false"
      row-key="id"
      empty-text="暂无举报记录"
      @on-page-change="onPageChange"
    >
      <template #status="{ row }">
        <t-tag variant="light" :theme="statusTheme(row.status)">
          {{ statusLabel(row.status) }}
        </t-tag>
      </template>
      <template #scoreLevel="{ row }">
        {{ scoreLevelLabel(row.scoreLevel) }}
      </template>
      <template #createTime="{ row }">
        <span>{{ formatTime(row.createTime) }}</span>
      </template>
      <template #action="{ row }">
        <t-button
          theme="primary"
          variant="text"
          :disabled="row.status !== 0"
          @click="openHandle(row)"
        >
          处理
        </t-button>
      </template>
    </base-table-list>

    <t-dialog
      :visible="dialogVisible"
      header="处理举报"
      width="520px"
      confirm-btn="提交处理"
      @confirm="confirmHandle"
      @close="dialogVisible = false"
    >
      <t-form label-width="90px">
        <t-form-item label="被举报评价">
          <div class="report-summary">
            <div>对象：{{ currentRow.targetName || '—' }}</div>
            <div>等级：{{ scoreLevelLabel(currentRow.scoreLevel) }}</div>
            <div>内容：{{ currentRow.content || '—' }}</div>
            <div>原因：{{ reasonLabel(currentRow.reason) }}</div>
          </div>
        </t-form-item>
        <t-form-item label="处理动作">
          <t-radio-group v-model="form.action">
            <t-radio value="hide">隐藏评价并警告用户</t-radio>
            <t-radio value="reject">驳回举报</t-radio>
          </t-radio-group>
        </t-form-item>
        <t-form-item label="处理说明">
          <t-textarea
            v-model="form.remark"
            placeholder="必填，记录处理依据"
            :maxlength="500"
            :autosize="{ minRows: 3, maxRows: 6 }"
          />
        </t-form-item>
      </t-form>
    </t-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import { evaluationReportPage, evaluationReportHandle } from '@/api/evaluation'
import BaseSearchForm from '@/components/baseSearchForm/index.vue'
import BaseTableList from '@/components/baseTableList/index.vue'

const listData = ref<any[]>([])
const loading = ref(false)
const searchData = ref<Record<string, string>>({})
const pagination = ref({ current: 1, pageSize: 10, total: 0 })

const dialogVisible = ref(false)
const currentRow = ref<any>({})
const form = ref<{ action: string; remark: string }>({
  action: 'hide',
  remark: ''
})

const searchFields = computed(() => [
  {
    key: 'status',
    label: '处理状态',
    type: 'select',
    options: [
      { label: '待处理', value: 0 },
      { label: '已处理', value: 1 },
      { label: '驳回举报', value: 2 }
    ],
    placeholder: '全部状态'
  },
  {
    key: 'evaluationId',
    label: '评价ID',
    type: 'input',
    placeholder: '请输入评价id'
  }
])

const columns = [
  { colKey: 'id', title: '举报ID', width: 170 },
  { colKey: 'evaluationId', title: '评价ID', width: 160, ellipsis: true },
  { colKey: 'targetName', title: '评价对象', width: 150, ellipsis: true },
  { colKey: 'scoreLevel', title: '等级', width: 90, cell: 'scoreLevel' },
  { colKey: 'content', title: '评价内容', minWidth: 200, ellipsis: true },
  { colKey: 'reportUserId', title: '举报人ID', width: 130 },
  { colKey: 'reason', title: '举报原因', width: 120, cell: 'reason' },
  { colKey: 'status', title: '状态', width: 100, cell: 'status' },
  { colKey: 'createTime', title: '举报时间', width: 170, cell: 'createTime' },
  { colKey: 'action', title: '操作', width: 90, fixed: 'right' }
]

const STATUS_MAP: Record<number, { label: string; theme: string }> = {
  0: { label: '待处理', theme: 'warning' },
  1: { label: '已处理', theme: 'success' },
  2: { label: '驳回举报', theme: 'default' }
}

const REASON_MAP: Record<number, string> = {
  1: '违规广告',
  2: '低俗/辱骂',
  3: '恶意差评',
  4: '虚假信息',
  5: '其他'
}

function statusLabel(status?: number) {
  return STATUS_MAP[status ?? -1]?.label ?? '—'
}

function statusTheme(status?: number) {
  return STATUS_MAP[status ?? -1]?.theme ?? 'default'
}

function reasonLabel(reason?: number) {
  if (reason === undefined || reason === null) return '—'
  return REASON_MAP[reason] || `原因${reason}`
}

function scoreLevelLabel(level?: number) {
  if (level === 1) return '差评'
  if (level === 2) return '中评'
  if (level === 3) return '好评'
  return '—'
}

function formatTime(time?: string) {
  if (!time) return '—'
  return String(time).replace('T', ' ').slice(0, 19)
}

function isSuccess(res: any) {
  return (res?.code ?? res?.data?.code) === 200
}

async function fetchData() {
  loading.value = true
  try {
    const res = await evaluationReportPage({
      ...searchData.value,
      pageNo: pagination.value.current,
      pageSize: pagination.value.pageSize
    })
    if (isSuccess(res)) {
      listData.value = res.data?.list || []
      pagination.value.total = Number(res.data?.total || 0)
    } else {
      MessagePlugin.error(res?.msg || '查询失败')
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

function onSearch(form: any) {
  searchData.value = form || {}
  pagination.value.current = 1
  fetchData()
}

function onPageChange(val: any) {
  pagination.value.current = val.current
  pagination.value.pageSize = val.pageSize
  fetchData()
}

function openHandle(row: any) {
  currentRow.value = row
  form.value = { action: 'hide', remark: '' }
  dialogVisible.value = true
}

async function confirmHandle() {
  const remark = form.value.remark.trim()
  if (!remark) {
    MessagePlugin.warning('处理说明不能为空')
    return
  }
  try {
    const res = await evaluationReportHandle(currentRow.value.id, {
      action: form.value.action,
      remark
    })
    if (isSuccess(res)) {
      MessagePlugin.success('处理完成')
      dialogVisible.value = false
      fetchData()
    } else {
      MessagePlugin.error(res?.msg || '处理失败')
    }
  } catch (e) {
    console.error(e)
    MessagePlugin.error('处理失败')
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.min-h {
  min-height: 720px;
}
.toolbar {
  margin-bottom: var(--space-4);
}
.text-muted {
  color: var(--td-text-color-placeholder, var(--text-placeholder));
}
.report-summary {
  line-height: 1.8;
  color: var(--td-text-color-secondary, var(--text-secondary));
}
</style>
