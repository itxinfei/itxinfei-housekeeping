<!-- 违约记录（OP-BRK-001）：服务者/机构接单后取消、拒单等违约行为留痕与聚合查看 -->
<template>
  <div class="base-up-wapper bgTable min-h">
    <div class="toolbar">
      <span class="text-muted">
        记录服务人员/机构接单后取消、拒绝接单等违约行为；近 30 天违约 ≥3 次由运营人工判断是否冻结账号。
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
      empty-text="暂无违约记录"
      @on-page-change="onPageChange"
    >
      <template #serveProviderType="{ row }">
        <t-tag variant="light" :theme="row.serveProviderType === 3 ? 'primary' : 'success'">
          {{ typeLabel(row.serveProviderType) }}
        </t-tag>
      </template>
      <template #behaviorType="{ row }">
        {{ behaviorLabel(row.behaviorType) }}
      </template>
      <template #breachTime="{ row }">
        <span>{{ formatTime(row.breachTime) }}</span>
      </template>
    </base-table-list>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import { getBreachRecordList } from '@/api/order'
import BaseSearchForm from '@/components/baseSearchForm/index.vue'
import BaseTableList from '@/components/baseTableList/index.vue'

const listData = ref<any[]>([])
const loading = ref(false)
const searchData = ref<Record<string, string>>({})
const pagination = ref({ current: 1, pageSize: 10, total: 0 })

const searchFields = computed(() => [
  {
    key: 'serveProviderId',
    label: '服务者ID',
    type: 'input',
    placeholder: '请输入服务人员/机构id'
  },
  {
    key: 'serveProviderType',
    label: '服务者类型',
    type: 'select',
    options: [
      { label: '个体', value: 2 },
      { label: '机构', value: 3 }
    ],
    placeholder: '全部类型'
  },
  {
    key: 'behaviorType',
    label: '违约行为',
    type: 'select',
    options: [
      { label: '待分配取消', value: 1 },
      { label: '待服务取消', value: 2 },
      { label: '服务中取消', value: 3 },
      { label: '拒绝接单', value: 4 }
    ],
    placeholder: '全部行为'
  },
  {
    key: 'ordersId',
    label: '订单ID',
    type: 'input',
    placeholder: '请输入订单id'
  }
])

const columns = [
  { colKey: 'id', title: '记录ID', width: 170 },
  { colKey: 'serveProviderId', title: '服务者ID', width: 130 },
  { colKey: 'serveProviderType', title: '类型', width: 90, cell: 'serveProviderType' },
  { colKey: 'behaviorType', title: '违约行为', width: 120, cell: 'behaviorType' },
  { colKey: 'serveItemName', title: '服务项', width: 150, ellipsis: true },
  { colKey: 'breachReason', title: '违约原因', minWidth: 180, ellipsis: true },
  { colKey: 'serveAddress', title: '服务地址', minWidth: 200, ellipsis: true },
  { colKey: 'servedPhone', title: '联系人电话', width: 130 },
  { colKey: 'ordersId', title: '订单ID', width: 170 },
  { colKey: 'breachTime', title: '违约时间', width: 170, cell: 'breachTime' }
]

function typeLabel(type?: number) {
  if (type === 3) return '机构'
  if (type === 2) return '个体'
  return '—'
}

const BEHAVIOR_MAP: Record<number, string> = {
  1: '待分配取消',
  2: '待服务取消',
  3: '服务中取消',
  4: '拒绝接单'
}

function behaviorLabel(type?: number) {
  if (type === undefined || type === null) return '—'
  return BEHAVIOR_MAP[type] || '未知'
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
    const res = await getBreachRecordList({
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
</style>
