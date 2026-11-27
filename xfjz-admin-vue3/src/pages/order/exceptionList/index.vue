<!-- 异常订单池（GAP-DISP-004）：派单连续失败转人工的订单集中处理 -->
<template>
  <div class="base-up-wapper bgTable min-h">
    <!-- 工具栏 -->
    <div class="toolbar">
      <span class="text-muted">
        派单连续失败达到阈值后自动转人工；支持重新派单、人工指派服务者/机构、取消并原路退款
      </span>
    </div>
    <!-- end -->
    <!-- 搜索区 -->
    <base-search-form
      :fields="searchFields"
      label-width="60px"
      @search="onSearch"
      @reset="onSearch"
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
      empty-text="暂无转人工订单"
      @on-page-change="onPageChange"
    >
      <template #realPayAmount="{ row }">
        <span>{{ formatAmount(row.realPayAmount) }}</span>
      </template>
      <template #serveStartTime="{ row }">
        <span>{{ formatTime(row.serveStartTime) }}</span>
      </template>
      <template #ordersStatus="{ row }">
        <t-tag :theme="statusTheme(row.ordersStatus)" variant="light">
          {{ statusLabel(row.ordersStatus) }}
        </t-tag>
      </template>
      <template #transferManualTime="{ row }">
        <span>{{ formatTime(row.transferManualTime) }}</span>
      </template>
      <template #op="{ row }">
        <t-link theme="primary" @click="openRedispatch(row)">重新派单</t-link>
        <t-link theme="primary" class="link-gap" @click="openAssign(row)"
          >人工指派</t-link
        >
        <t-link theme="danger" class="link-gap" @click="openCancel(row)"
          >取消订单</t-link
        >
      </template>
    </base-table-list>
    <!-- end -->
    <!-- 重新派单确认 -->
    <t-dialog
      :visible="redispatchVisible"
      header="重新派单"
      width="440px"
      @confirm="confirmRedispatch"
      @close="redispatchVisible = false"
    >
      <p>
        确认将订单「<span class="strong">{{ currentOrder?.id }}</span
        >」重新加入派单池？系统将按当前配置再次自动撮合。
      </p>
    </t-dialog>
    <!-- end -->
    <!-- 取消订单 -->
    <t-dialog
      :visible="cancelVisible"
      header="取消订单"
      width="480px"
      @confirm="confirmCancel"
      @close="cancelVisible = false"
    >
      <p class="text-muted">
        订单「{{
          currentOrder?.id
        }}」取消后将进入退款流程（按实付金额原路退回）。
      </p>
      <t-textarea
        v-model="cancelForm.cancelReason"
        :maxlength="200"
        placeholder="请填写取消原因"
        clearable
      />
    </t-dialog>
    <!-- end -->
    <!-- 人工指派（异常订单池与派单管理共用同一弹窗组件） -->
    <assign-provider-dialog
      v-model:visible="assignVisible"
      :orders-id="assignOrdersId"
      @success="fetchData"
    />
    <!-- end -->
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import {
  getExceptionOrderList,
  redispatchExceptionOrder,
  cancelOrder
} from '@/api/order'
import { regionOpenList } from '@/api/service'
import BaseSearchForm from '@/components/baseSearchForm/index.vue'
import BaseTableList from '@/components/baseTableList/index.vue'
import AssignProviderDialog from '@/components/assignProviderDialog/index.vue'

const listData = ref<any[]>([])
const loading = ref(false)
const cityOptions = ref<{ label: string; value: string }[]>([])
const searchData = ref<{ cityCode: string; serveItemName: string }>({
  cityCode: '',
  serveItemName: ''
})
const pagination = ref({ current: 1, pageSize: 10, total: 0 })

// 搜索区字段（城市选项异步加载后自动刷新）
const searchFields = computed(() => [
  {
    key: 'cityCode',
    label: '城市',
    type: 'select',
    options: cityOptions.value,
    placeholder: '全部城市'
  },
  {
    key: 'serveItemName',
    label: '服务名称',
    type: 'input',
    placeholder: '请输入服务项名称'
  }
])

const columns = [
  { colKey: 'id', title: '订单号', width: 190 },
  { colKey: 'serveItemName', title: '服务项', width: 150, ellipsis: true },
  { colKey: 'contactsName', title: '联系人', width: 90 },
  { colKey: 'contactsPhone', title: '联系电话', width: 130 },
  {
    colKey: 'realPayAmount',
    title: '实付(元)',
    width: 100,
    cell: 'realPayAmount'
  },
  { colKey: 'purNum', title: '数量', width: 70 },
  {
    colKey: 'serveStartTime',
    title: '预约时间',
    width: 170,
    cell: 'serveStartTime'
  },
  { colKey: 'serveAddress', title: '服务地址', minWidth: 200, ellipsis: true },
  {
    colKey: 'ordersStatus',
    title: '订单状态',
    width: 100,
    cell: 'ordersStatus'
  },
  {
    colKey: 'transferManualTime',
    title: '转人工时间',
    width: 170,
    cell: 'transferManualTime'
  },
  { colKey: 'op', title: '操作', width: 290, fixed: 'right', cell: 'op' }
]

const STATUS_MAP: Record<number, string> = {
  100: '派单中',
  200: '待服务',
  300: '服务中',
  500: '已完成',
  600: '已取消',
  700: '已关闭'
}

function statusLabel(status?: number) {
  if (status === undefined || status === null) return '—'
  return STATUS_MAP[status] || '未知'
}

function statusTheme(status?: number) {
  if (status === 500) return 'success'
  if (status === 600 || status === 700) return 'default'
  if (status === 300) return 'warning'
  return 'primary'
}

function formatAmount(amount?: number | string) {
  if (amount === undefined || amount === null || amount === '') return '—'
  return Number(amount).toFixed(2)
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
    const res = await getExceptionOrderList({
      cityCode: searchData.value.cityCode,
      serveItemName: searchData.value.serveItemName,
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

async function loadCityOptions() {
  try {
    const res = await regionOpenList()
    if (isSuccess(res)) {
      cityOptions.value = (res.data || []).map((item: any) => ({
        label: item.name,
        value: item.cityCode
      }))
    }
  } catch (e) {
    console.error(e)
  }
}

function handleSearch() {
  pagination.value.current = 1
  fetchData()
}

// 搜索区（baseSearchForm）回调：写入条件后回到第一页重新拉数
function onSearch(form: any) {
  searchData.value = {
    cityCode: form?.cityCode || '',
    serveItemName: form?.serveItemName || ''
  }
  handleSearch()
}

function onPageChange(val: any) {
  pagination.value.current = val.current
  pagination.value.pageSize = val.pageSize
  fetchData()
}

// 重新派单
const redispatchVisible = ref(false)
const currentOrder = ref<any>(null)

function openRedispatch(row: any) {
  currentOrder.value = row
  redispatchVisible.value = true
}

async function confirmRedispatch() {
  try {
    const res = await redispatchExceptionOrder(currentOrder.value.id)
    if (isSuccess(res)) {
      MessagePlugin.success('已重新加入派单池')
      redispatchVisible.value = false
      fetchData()
    } else {
      MessagePlugin.error(res?.msg || '操作失败')
    }
  } catch (e) {
    console.error(e)
  }
}

// 取消订单
const cancelVisible = ref(false)
const cancelForm = ref<{ cancelReason: string }>({ cancelReason: '' })

function openCancel(row: any) {
  currentOrder.value = row
  cancelForm.value.cancelReason = ''
  cancelVisible.value = true
}

async function confirmCancel() {
  if (!cancelForm.value.cancelReason.trim()) {
    MessagePlugin.warning('请填写取消原因')
    return
  }
  try {
    const res = await cancelOrder({
      id: currentOrder.value.id,
      cancelReason: cancelForm.value.cancelReason
    })
    if (isSuccess(res)) {
      MessagePlugin.success('已取消，退款流程已发起')
      cancelVisible.value = false
      fetchData()
    } else {
      MessagePlugin.error(res?.msg || '操作失败')
    }
  } catch (e) {
    console.error(e)
  }
}

// 人工指派：弹窗 UI 与查询、提交都在公共组件里，这里只负责传当前订单
const assignVisible = ref(false)
const assignOrdersId = ref<number | null>(null)

function openAssign(row: any) {
  assignOrdersId.value = row.id
  assignVisible.value = true
}

onMounted(() => {
  loadCityOptions()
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
.strong {
  font-weight: 600;
  color: var(--td-text-color-primary, #333333);
}
.search-box {
  margin-bottom: var(--space-4);
}
.form-item-content {
  width: 180px;
}
.search-btn {
  display: flex;
  align-items: center;
  gap: var(--space-2);
}
.link-gap {
  margin-left: var(--space-3);
}
</style>
