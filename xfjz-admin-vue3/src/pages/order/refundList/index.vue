<!-- 退款记录（OP-REF-001）：运营端查看退款流水，失败单可手动重试，5 分钟内重复点击置灰 -->
<template>
  <div class="base-up-wapper bgTable min-h">
    <div class="toolbar">
      <span class="text-muted">
        查看各渠道退款流水；仅退款失败的单据可手动重试，重试成功后由支付回调更新最终状态。
      </span>
    </div>

    <base-search-form
      :fields="searchFields"
      label-width="90px"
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
      empty-text="暂无退款记录"
      @on-page-change="onPageChange"
    >
      <template #refundStatus="{ row }">
        <t-tag variant="light" :theme="statusTheme(row.refundStatus)">
          {{ statusLabel(row) }}
        </t-tag>
      </template>
      <template #tradingChannel="{ row }">
        {{ channelLabel(row.tradingChannel) }}
      </template>
      <template #refundAmount="{ row }">
        ¥{{ row.refundAmount ?? '—' }}
      </template>
      <template #createTime="{ row }">
        <span>{{ formatTime(row.createTime) }}</span>
      </template>
      <template #action="{ row }">
        <t-button theme="primary" variant="text" @click="openDetail(row)">
          查看
        </t-button>
        <t-button
          v-if="row.refundStatus === 3"
          theme="primary"
          variant="text"
          :disabled="!canRetry(row)"
          :loading="retryingId === row.id"
          @click="openRetry(row)"
        >
          重试{{ cooldownTip(row) }}
        </t-button>
      </template>
    </base-table-list>

    <!-- 详情弹窗 -->
    <t-dialog
      :visible="detailVisible"
      header="退款记录详情"
      width="600px"
      :footer="false"
      @close="detailVisible = false"
    >
      <div v-if="currentRow" class="detail-body">
        <div class="detail-item">
          <span class="label">退款单号</span
          ><span class="value">{{ currentRow.refundNo || '—' }}</span>
        </div>
        <div class="detail-item">
          <span class="label">交易单号</span
          ><span class="value">{{ currentRow.tradingOrderNo || '—' }}</span>
        </div>
        <div class="detail-item">
          <span class="label">业务订单号</span
          ><span class="value">{{ currentRow.productOrderNo || '—' }}</span>
        </div>
        <div class="detail-item">
          <span class="label">退款渠道</span
          ><span class="value">{{
            channelLabel(currentRow.tradingChannel)
          }}</span>
        </div>
        <div class="detail-item">
          <span class="label">退款状态</span
          ><span class="value">{{ statusLabel(currentRow) }}</span>
        </div>
        <div class="detail-item">
          <span class="label">退款金额</span
          ><span class="value">¥{{ currentRow.refundAmount ?? '—' }}</span>
        </div>
        <div class="detail-item">
          <span class="label">原订单金额</span
          ><span class="value">¥{{ currentRow.total ?? '—' }}</span>
        </div>
        <div class="detail-item">
          <span class="label">第三方退款单号</span
          ><span class="value">{{ currentRow.refundId || '—' }}</span>
        </div>
        <div class="detail-item">
          <span class="label">返回编码</span
          ><span class="value">{{ currentRow.refundCode || '—' }}</span>
        </div>
        <div class="detail-item">
          <span class="label">返回信息</span
          ><span class="value">{{ currentRow.refundMsg || '—' }}</span>
        </div>
        <div class="detail-item">
          <span class="label">备注</span
          ><span class="value">{{ currentRow.memo || '—' }}</span>
        </div>
        <div class="detail-item">
          <span class="label">创建时间</span
          ><span class="value">{{ formatTime(currentRow.createTime) }}</span>
        </div>
        <div class="detail-item">
          <span class="label">更新时间</span
          ><span class="value">{{ formatTime(currentRow.updateTime) }}</span>
        </div>
      </div>
    </t-dialog>

    <!-- 重试确认弹窗 -->
    <t-dialog
      :visible="retryVisible"
      header="重试退款"
      width="520px"
      confirm-btn="确认重试"
      @confirm="confirmRetry"
      @close="retryVisible = false"
    >
      <div v-if="retryRow" class="retry-body">
        <div class="retry-item">退款单号：{{ retryRow.refundNo || '—' }}</div>
        <div class="retry-item">
          交易单号：{{ retryRow.tradingOrderNo || '—' }}
        </div>
        <div class="retry-item">
          退款金额：¥{{ retryRow.refundAmount ?? '—' }}
        </div>
        <div class="retry-item">失败原因：{{ retryRow.refundMsg || '—' }}</div>
        <div class="retry-tip">
          确认后将按原订单金额重新发起退款，请避免短时间内重复触发。
        </div>
      </div>
    </t-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import { getRefundRecordList, retryRefundRecord } from '@/api/refund'
import BaseSearchForm from '@/components/baseSearchForm/index.vue'
import BaseTableList from '@/components/baseTableList/index.vue'

const COOLDOWN = 5 * 60 * 1000 // 重试冷却 5 分钟

const listData = ref<any[]>([])
const loading = ref(false)
const searchData = ref<Record<string, any>>({})
const pagination = ref({ current: 1, pageSize: 10, total: 0 })

const detailVisible = ref(false)
const currentRow = ref<any>({})

const retryVisible = ref(false)
const retryRow = ref<any>({})
const retryingId = ref<string | number | null>(null)
const retryAtMap = ref<Record<string, number>>({})

const searchFields = computed(() => [
  {
    key: 'tradingOrderNo',
    label: '交易单号',
    type: 'input',
    placeholder: '请输入交易系统订单号'
  },
  {
    key: 'productOrderNo',
    label: '业务订单号',
    type: 'input',
    placeholder: '请输入业务订单号'
  },
  {
    key: 'refundNo',
    label: '退款单号',
    type: 'input',
    placeholder: '请输入退款单号'
  },
  {
    key: 'refundStatus',
    label: '退款状态',
    type: 'select',
    options: [
      { label: '发起退款', value: 0 },
      { label: '退款中', value: 1 },
      { label: '成功', value: 2 },
      { label: '失败', value: 3 }
    ],
    placeholder: '全部状态'
  },
  {
    key: 'createTime',
    label: '申请时间',
    type: 'date-range'
  }
])

const columns = [
  { colKey: 'id', title: '记录ID', width: 170 },
  { colKey: 'tradingOrderNo', title: '交易单号', width: 160, ellipsis: true },
  { colKey: 'productOrderNo', title: '业务订单号', width: 160, ellipsis: true },
  { colKey: 'refundNo', title: '退款单号', width: 160, ellipsis: true },
  {
    colKey: 'tradingChannel',
    title: '渠道',
    width: 100,
    cell: 'tradingChannel'
  },
  { colKey: 'refundStatus', title: '状态', width: 100, cell: 'refundStatus' },
  {
    colKey: 'refundAmount',
    title: '退款金额',
    width: 110,
    cell: 'refundAmount'
  },
  { colKey: 'memo', title: '备注', minWidth: 160, ellipsis: true },
  { colKey: 'createTime', title: '申请时间', width: 170, cell: 'createTime' },
  { colKey: 'action', title: '操作', width: 160, fixed: 'right' }
]

const STATUS_MAP: Record<number, { label: string; theme: string }> = {
  0: { label: '发起退款', theme: 'warning' },
  1: { label: '退款中', theme: 'warning' },
  2: { label: '成功', theme: 'success' },
  3: { label: '失败', theme: 'danger' }
}

function statusLabel(row: any) {
  if (row?.refundStatusName) return row.refundStatusName
  return STATUS_MAP[row?.refundStatus]?.label ?? '—'
}

function statusTheme(status?: number) {
  return STATUS_MAP[status ?? -1]?.theme ?? 'default'
}

function channelLabel(channel?: string) {
  if (!channel) return '—'
  const map: Record<string, string> = {
    WECHAT_PAY: '微信',
    ALIPAY: '支付宝',
    CASH: '现金'
  }
  return map[channel] || channel
}

function formatTime(time?: string) {
  if (!time) return '—'
  return String(time).replace('T', ' ').slice(0, 19)
}

function isSuccess(res: any) {
  return (res?.code ?? res?.data?.code) === 200
}

function normalizeParams() {
  const params: Record<string, any> = { ...searchData.value }
  if (Array.isArray(params.createTime)) {
    const range = params.createTime
    params.minTime = range?.[0] ? `${range[0]} 00:00:00` : ''
    params.maxTime = range?.[1] ? `${range[1]} 23:59:59` : ''
  }
  delete params.createTime
  Object.keys(params).forEach((k) => {
    if (params[k] === '' || params[k] === null || params[k] === undefined) {
      delete params[k]
    }
  })
  return params
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getRefundRecordList({
      ...normalizeParams(),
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

function openDetail(row: any) {
  currentRow.value = row
  detailVisible.value = true
}

function canRetry(row: any) {
  if (row.refundStatus !== 3) return false
  const last = retryAtMap.value[String(row.id)]
  if (!last) return true
  return Date.now() - last >= COOLDOWN
}

function cooldownTip(row: any) {
  const last = retryAtMap.value[String(row.id)]
  if (!last) return ''
  const remain = COOLDOWN - (Date.now() - last)
  if (remain <= 0) return ''
  return `（${Math.ceil(remain / 1000)}s 后可重试）`
}

function openRetry(row: any) {
  if (!canRetry(row)) {
    MessagePlugin.warning('冷却期内请勿重复重试')
    return
  }
  retryRow.value = row
  retryVisible.value = true
}

async function confirmRetry() {
  const row = retryRow.value
  retryingId.value = row.id
  try {
    const res = await retryRefundRecord(row.id)
    if (isSuccess(res)) {
      retryAtMap.value[String(row.id)] = Date.now()
      MessagePlugin.success('已发起重试，请稍后查看状态')
      retryVisible.value = false
      fetchData()
    } else {
      MessagePlugin.error(res?.msg || '重试失败')
    }
  } catch (e) {
    console.error(e)
    MessagePlugin.error('重试失败')
  } finally {
    retryingId.value = null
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
.detail-body {
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
}
.detail-item {
  display: flex;
  font-size: var(--font-base);
}
.detail-item .label {
  width: 110px;
  color: var(--text-body);
}
.detail-item .value {
  flex: 1;
  color: var(--text-title);
  word-break: break-all;
}
.retry-body {
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
}
.retry-item {
  font-size: var(--font-base);
  color: var(--text-title);
}
.retry-tip {
  margin-top: var(--space-2);
  font-size: var(--font-base);
  color: var(--td-text-color-placeholder, var(--text-placeholder));
}
</style>
