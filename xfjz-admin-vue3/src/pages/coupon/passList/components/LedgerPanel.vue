<!-- 次卡持有台账（S3-A5）：谁持有什么卡、用了几次、额度是否对得上 -->
<template>
  <div class="ledger-panel">
    <!-- 搜索区 -->
    <base-search-form
      :fields="searchFields"
      label-width="60px"
      @search="onSearch"
      @reset="onReset"
    />
    <!-- end -->
    <!-- 表格 -->
    <base-table-list
      :columns="columns"
      :list-data="listData"
      :pagination="pagination"
      :loading="loading"
      :with-sort="false"
      row-key="id"
      empty-text="暂无发放记录"
      @on-page-change="onPageChange"
    >
      <template #discountRate="{ row }">
        <span>{{ formatDiscount(row.discountRate) }}</span>
      </template>
      <template #freeVisitFee="{ row }">
        <span>{{ row.freeVisitFee === 1 ? '免上门费' : '不免' }}</span>
      </template>
      <template #expireTime="{ row }">
        <span>{{ formatTime(row.expireTime) }}</span>
      </template>
      <template #createTime="{ row }">
        <span>{{ formatTime(row.createTime) }}</span>
      </template>
      <template #status="{ row }">
        <t-tag :theme="statusTheme(row.status)" variant="light">
          {{ statusLabel(row.status) }}
        </t-tag>
      </template>
      <template #abnormal="{ row }">
        <t-tag v-if="row.abnormal" theme="danger" variant="light"
          >额度不一致</t-tag
        >
      </template>
      <template #op="{ row }">
        <t-link theme="primary" @click="openRecords(row)">流水</t-link>
      </template>
    </base-table-list>
    <!-- end -->
    <!-- 核销/回退流水 -->
    <t-dialog
      :visible="recordsVisible"
      :header="`核销流水 - ${currentRow.templateName || ''}`"
      width="760px"
      :footer="false"
      @close="recordsVisible = false"
    >
      <p class="text-muted records-tip">
        用户次卡 {{ currentRow.id }}：共 {{ currentRow.totalCount }} 次，已用
        {{ currentRow.usedCount }} 次；回退表示订单取消后已返还次数
      </p>
      <base-table-list
        :columns="recordColumns"
        :list-data="recordList"
        :loading="recordLoading"
        :with-sort="false"
        row-key="id"
        min-height="auto"
        empty-text="暂无核销记录"
      >
        <template #ordersId="{ row }">
          <span class="num-text">{{ row.ordersId }}</span>
        </template>
        <template #discountAmount="{ row }">
          <span class="num-text">{{ formatAmount(row.discountAmount) }}</span>
        </template>
        <template #freeVisitFeeAmount="{ row }">
          <span class="num-text">{{
            formatAmount(row.freeVisitFeeAmount)
          }}</span>
        </template>
        <template #isRollback="{ row }">
          <t-tag
            :theme="row.isRollback === 1 ? 'default' : 'success'"
            variant="light"
          >
            {{ row.isRollback === 1 ? '已回退' : '已核销' }}
          </t-tag>
        </template>
        <template #createTime="{ row }">
          <span>{{ formatTime(row.createTime) }}</span>
        </template>
      </base-table-list>
    </t-dialog>
    <!-- end -->
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import { getPassLedger, getPassRecords, getPassTemplateList } from '@/api/pass'
import BaseSearchForm from '@/components/baseSearchForm/index.vue'
import BaseTableList from '@/components/baseTableList/index.vue'

const listData = ref<any[]>([])
const loading = ref(false)
const templateOptions = ref<{ label: string; value: number | string }[]>([])
const searchData = ref<{
  userId: string
  templateId: string
  status: number | undefined
}>({
  userId: '',
  templateId: '',
  status: undefined
})
const pagination = ref({ current: 1, pageSize: 10, total: 0 })

const STATUS_OPTIONS = [
  { label: '可用', value: 0 },
  { label: '已用完', value: 1 },
  { label: '已过期', value: 2 },
  { label: '已作废', value: 3 }
]

const searchFields = ref<any[]>([
  {
    key: 'userId',
    label: '用户id',
    type: 'input',
    inputType: 'number',
    placeholder: '按用户id筛选'
  },
  {
    key: 'templateId',
    label: '模板',
    type: 'select',
    options: templateOptions.value,
    placeholder: '全部模板'
  },
  {
    key: 'status',
    label: '状态',
    type: 'select',
    options: STATUS_OPTIONS,
    placeholder: '全部状态'
  }
])

const columns = [
  { colKey: 'userId', title: '用户id', width: 130 },
  { colKey: 'templateName', title: '模板', minWidth: 160, ellipsis: true },
  { colKey: 'totalCount', title: '总次数', width: 80 },
  { colKey: 'usedCount', title: '已用', width: 70 },
  { colKey: 'remainCount', title: '剩余', width: 70 },
  { colKey: 'discountRate', title: '折扣率', width: 100, cell: 'discountRate' },
  { colKey: 'freeVisitFee', title: '上门费', width: 90, cell: 'freeVisitFee' },
  { colKey: 'status', title: '状态', width: 90, cell: 'status' },
  { colKey: 'abnormal', title: '校验', width: 100, cell: 'abnormal' },
  { colKey: 'expireTime', title: '到期时间', width: 170, cell: 'expireTime' },
  { colKey: 'op', title: '操作', width: 90, fixed: 'right', cell: 'op' }
]

const recordColumns = [
  { colKey: 'ordersId', title: '订单号', width: 190, cell: 'ordersId' },
  {
    colKey: 'discountAmount',
    title: '折扣抵扣(元)',
    width: 120,
    cell: 'discountAmount'
  },
  {
    colKey: 'freeVisitFeeAmount',
    title: '免上门费(元)',
    width: 120,
    cell: 'freeVisitFeeAmount'
  },
  { colKey: 'isRollback', title: '类型', width: 90, cell: 'isRollback' },
  { colKey: 'createTime', title: '发生时间', width: 170, cell: 'createTime' }
]

const recordsVisible = ref(false)
const recordLoading = ref(false)
const recordList = ref<any[]>([])
const currentRow = ref<any>({})

function formatDiscount(rate: number | undefined) {
  if (rate == null) return '—'
  return `${(Number(rate) * 10).toFixed(2)} 折`
}

function formatAmount(amount?: number | string) {
  if (amount === undefined || amount === null || amount === '') return '—'
  return Number(amount).toFixed(2)
}

function formatTime(time?: string) {
  if (!time) return '—'
  return String(time).replace('T', ' ').slice(0, 19)
}

const STATUS_MAP: Record<number, string> = {
  0: '可用',
  1: '已用完',
  2: '已过期',
  3: '已作废'
}

function statusLabel(status?: number) {
  if (status === undefined || status === null) return '—'
  return STATUS_MAP[status] || '未知'
}

function statusTheme(status?: number) {
  if (status === 0) return 'success'
  if (status === 1 || status === 2) return 'warning'
  return 'default'
}

function isSuccess(res: any) {
  return (res?.code ?? res?.data?.code) === 200
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getPassLedger({
      pageNo: pagination.value.current,
      pageSize: pagination.value.pageSize,
      userId: searchData.value.userId || undefined,
      templateId: searchData.value.templateId || undefined,
      status: searchData.value.status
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

async function loadTemplateOptions() {
  try {
    const res = await getPassTemplateList()
    if (isSuccess(res)) {
      templateOptions.value = (res.data || []).map((item: any) => ({
        label: item.name,
        value: item.id
      }))
      // select 的 options 是引用注入，这里重新指向保证响应式更新到 baseSearchForm
      searchFields.value = searchFields.value.map((f: any) =>
        f.key === 'templateId' ? { ...f, options: templateOptions.value } : f
      )
    }
  } catch (e) {
    console.error(e)
  }
}

function onSearch(form: any) {
  searchData.value = {
    userId: form?.userId || '',
    templateId: form?.templateId || '',
    status: form?.status
  }
  pagination.value.current = 1
  fetchData()
}

function onReset() {
  searchData.value = { userId: '', templateId: '', status: undefined }
  pagination.value.current = 1
  fetchData()
}

function onPageChange(val: any) {
  pagination.value.current = val.current
  pagination.value.pageSize = val.pageSize
  fetchData()
}

async function openRecords(row: any) {
  currentRow.value = row
  recordsVisible.value = true
  recordList.value = []
  recordLoading.value = true
  try {
    const res = await getPassRecords(row.id)
    if (isSuccess(res)) {
      recordList.value = res.data || []
    } else {
      MessagePlugin.error(res?.msg || '查询失败')
    }
  } catch (e) {
    console.error(e)
  } finally {
    recordLoading.value = false
  }
}

loadTemplateOptions()
fetchData()
</script>

<style scoped>
.records-tip {
  margin-bottom: var(--space-4);
}
.num-text {
  font-variant-numeric: tabular-nums;
}
</style>
