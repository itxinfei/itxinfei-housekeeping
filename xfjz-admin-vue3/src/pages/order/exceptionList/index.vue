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
    <t-form :data="searchData" :label-width="70" class="search-box">
      <t-row>
        <t-col>
          <t-form-item label="城市：" name="cityCode">
            <t-select
              v-model="searchData.cityCode"
              class="form-item-content"
              :options="cityOptions"
              placeholder="全部城市"
              clearable
            />
          </t-form-item>
        </t-col>
        <t-col>
          <t-form-item label="服务名称：" name="serveItemName">
            <t-input
              v-model="searchData.serveItemName"
              class="form-item-content"
              type="search"
              placeholder="请输入服务项名称"
              clearable
              @enter="handleSearch"
            />
          </t-form-item>
        </t-col>
        <t-col class="search-btn">
          <t-button theme="primary" @click="handleSearch">查询</t-button>
          <t-button variant="outline" @click="handleReset">重置</t-button>
        </t-col>
      </t-row>
    </t-form>
    <!-- end -->
    <!-- 表格 -->
    <t-table
      :data="listData"
      :columns="columns"
      row-key="id"
      :loading="loading"
      hover
      :pagination="tablePagination"
      @page-change="onPageChange"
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
      <template #empty>
        <span class="text-muted">暂无转人工订单</span>
      </template>
    </t-table>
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
    <!-- 人工指派 -->
    <t-dialog
      :visible="assignVisible"
      header="人工指派服务者/机构"
      width="860px"
      :footer="false"
      @close="assignVisible = false"
    >
      <div class="assign-body">
        <t-form :data="assignForm" :label-width="96" class="assign-search">
          <t-form-item label="服务方类型：">
            <t-radio-group v-model="assignForm.serveProviderType">
              <t-radio :value="2">服务人员（个体）</t-radio>
              <t-radio :value="3">机构</t-radio>
            </t-radio-group>
          </t-form-item>
          <t-form-item label="名称：">
            <t-input
              v-model="assignForm.name"
              placeholder="服务人员姓名 / 企业名称"
              clearable
            />
          </t-form-item>
          <t-form-item label="手机号：">
            <t-input
              v-model="assignForm.phone"
              placeholder="按手机号检索"
              clearable
            />
          </t-form-item>
          <t-form-item label=" " :label-width="96">
            <t-button theme="primary" variant="outline" @click="queryProviders">
              查询服务方
            </t-button>
          </t-form-item>
        </t-form>
        <t-table
          :data="providerList"
          :columns="providerColumns"
          row-key="id"
          :loading="providerLoading"
          hover
        >
          <template #canPickUp="{ row }">
            <span>{{ row.canPickUp === 1 ? '接单中' : '休息中' }}</span>
          </template>
          <template #op="{ row }">
            <t-link theme="primary" @click="chooseProvider(row)">选择</t-link>
          </template>
          <template #empty>
            <span class="text-muted">请输入条件后查询服务方</span>
          </template>
        </t-table>
        <div class="assign-selected text-muted">
          已选：<span class="strong">{{
            selectedProvider
              ? `${selectedProvider.name}（${selectedProvider.phone}）`
              : '未选择'
          }}</span>
        </div>
        <t-textarea
          v-model="assignForm.remark"
          :maxlength="200"
          placeholder="指派备注（选填）"
          clearable
        />
        <div class="assign-footer">
          <t-button variant="outline" @click="assignVisible = false"
            >取消</t-button
          >
          <t-button theme="primary" @click="confirmAssign">确定指派</t-button>
        </div>
      </div>
    </t-dialog>
    <!-- end -->
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import {
  getExceptionOrderList,
  redispatchExceptionOrder,
  assignExceptionOrder,
  refundOrder
} from '@/api/order'
import {
  regionOpenList,
  servicePersonList,
  serviceInstitutionList
} from '@/api/service'

const listData = ref<any[]>([])
const loading = ref(false)
const cityOptions = ref<{ label: string; value: string }[]>([])
const searchData = ref<{ cityCode: string; serveItemName: string }>({
  cityCode: '',
  serveItemName: ''
})
const pagination = ref({ current: 1, pageSize: 10, total: 0 })

const tablePagination = computed(() =>
  pagination.value.total <= 10 ? null : pagination.value
)

const columns = [
  { colKey: 'id', title: '订单号', width: 110 },
  { colKey: 'serveItemName', title: '服务项', width: 150, ellipsis: true },
  { colKey: 'contactsName', title: '联系人', width: 90 },
  { colKey: 'contactsPhone', title: '联系电话', width: 120 },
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
  { colKey: 'op', title: '操作', width: 200, fixed: 'right', cell: 'op' }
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

function handleReset() {
  searchData.value = { cityCode: '', serveItemName: '' }
  pagination.value.current = 1
  fetchData()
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
    const res = await refundOrder({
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

// 人工指派
const assignVisible = ref(false)
const providerLoading = ref(false)
const providerList = ref<any[]>([])
const selectedProvider = ref<any>(null)
const assignForm = ref<{
  serveProviderType: number
  name: string
  phone: string
  remark: string
}>({
  serveProviderType: 2,
  name: '',
  phone: '',
  remark: ''
})

const providerColumns = [
  { colKey: 'id', title: '编号', width: 100 },
  { colKey: 'name', title: '名称', minWidth: 180, ellipsis: true },
  { colKey: 'phone', title: '手机号', width: 130 },
  { colKey: 'cityName', title: '城市', width: 110 },
  { colKey: 'canPickUp', title: '接单状态', width: 100, cell: 'canPickUp' },
  { colKey: 'op', title: '操作', width: 80, cell: 'op' }
]

function openAssign(row: any) {
  currentOrder.value = row
  assignForm.value = { serveProviderType: 2, name: '', phone: '', remark: '' }
  selectedProvider.value = null
  providerList.value = []
  assignVisible.value = true
}

async function queryProviders() {
  providerLoading.value = true
  try {
    const api =
      assignForm.value.serveProviderType === 2
        ? servicePersonList
        : serviceInstitutionList
    const res = await api({
      name: assignForm.value.name,
      phone: assignForm.value.phone,
      pageNo: 1,
      pageSize: 20
    })
    if (isSuccess(res)) {
      providerList.value = res.data?.list || []
      if (!providerList.value.length) {
        MessagePlugin.info('未查询到符合条件的服务方')
      }
    } else {
      MessagePlugin.error(res?.msg || '查询失败')
    }
  } catch (e) {
    console.error(e)
  } finally {
    providerLoading.value = false
  }
}

function chooseProvider(row: any) {
  selectedProvider.value = row
}

async function confirmAssign() {
  if (!selectedProvider.value) {
    MessagePlugin.warning('请先选择服务方')
    return
  }
  try {
    const res = await assignExceptionOrder({
      ordersId: currentOrder.value.id,
      serveProviderId: selectedProvider.value.id,
      serveProviderType: assignForm.value.serveProviderType,
      remark: assignForm.value.remark
    })
    if (isSuccess(res)) {
      MessagePlugin.success('指派成功')
      assignVisible.value = false
      fetchData()
    } else {
      MessagePlugin.error(res?.msg || '指派失败')
    }
  } catch (e) {
    console.error(e)
  }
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
  color: var(--td-text-color-placeholder, #bbb);
}
.strong {
  font-weight: 600;
  color: var(--td-text-color-primary, #333);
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
.assign-body {
  padding: 0 var(--space-2);
}
.assign-search {
  margin-bottom: var(--space-3);
}
.assign-selected {
  margin-top: var(--space-3);
}
.assign-footer {
  display: flex;
  justify-content: flex-end;
  gap: var(--space-3);
  margin-top: var(--space-4);
}
</style>
