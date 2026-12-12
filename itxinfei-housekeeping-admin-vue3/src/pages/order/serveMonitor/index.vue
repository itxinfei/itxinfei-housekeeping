<!-- 服务单监管（OP-ORD-006）：按服务者聚合在库未归档服务单的接单/完成/取消/违约与履约时长 -->
<template>
  <div class="base-up-wapper bgTable min-h">
    <div class="toolbar">
      <span class="text-muted">
        按服务者聚合在库未归档服务单的接单、完成、取消、违约与履约时长；已归档历史订单绩效不计入。及时度为实际开始与预约时间之差的近似值，非真实接单响应时长。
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
      row-key="serveProviderId"
      empty-text="暂无监管数据"
      @on-page-change="onPageChange"
    >
      <template #serveProviderType="{ row }">
        <t-tag
          variant="light"
          :theme="row.serveProviderType === 3 ? 'primary' : 'success'"
        >
          {{ typeLabel(row.serveProviderType) }}
        </t-tag>
      </template>
      <template #avgAcceptMinutes="{ row }">
        {{ fmtMinutes(row.avgAcceptMinutes) }}
      </template>
      <template #avgServeMinutes="{ row }">
        {{ fmtMinutes(row.avgServeMinutes) }}
      </template>
    </base-table-list>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import dayjs from 'dayjs'
import { getServeMonitorList } from '@/api/order'
import BaseSearchForm from '@/components/baseSearchForm/index.vue'
import BaseTableList from '@/components/baseTableList/index.vue'

const listData = ref<any[]>([])
const loading = ref(false)
const searchData = ref<Record<string, any>>({})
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
    key: 'cityCode',
    label: '城市编码',
    type: 'input',
    placeholder: '可选，城市编码'
  },
  { key: 'serveTime', label: '预约时间', type: 'date-range', labelWidth: 90 }
])

const columns = [
  { colKey: 'serveProviderId', title: '服务者ID', width: 150 },
  {
    colKey: 'serveProviderType',
    title: '类型',
    width: 90,
    cell: 'serveProviderType'
  },
  { colKey: 'cityCode', title: '城市编码', width: 120 },
  { colKey: 'acceptNum', title: '接单数', width: 100 },
  { colKey: 'finishNum', title: '完成数', width: 100 },
  { colKey: 'cancelNum', title: '取消数', width: 100 },
  { colKey: 'breachNum', title: '违约数', width: 100 },
  {
    colKey: 'avgAcceptMinutes',
    title: '平均及时度（分钟，近似）',
    minWidth: 170,
    cell: 'avgAcceptMinutes'
  },
  {
    colKey: 'avgServeMinutes',
    title: '平均服务时长（分钟）',
    minWidth: 160,
    cell: 'avgServeMinutes'
  }
]

function typeLabel(type?: number) {
  if (type === 3) return '机构'
  if (type === 2) return '个体'
  return '—'
}

function fmtMinutes(v: any) {
  if (v === null || v === undefined || v === '') return '—'
  return Number(v).toFixed(2)
}

function isSuccess(res: any) {
  return (res?.code ?? res?.data?.code) === 200
}

async function fetchData() {
  loading.value = true
  try {
    const params: Record<string, any> = { ...searchData.value }
    const range = params.serveTime
    if (range && range.length === 2) {
      params.minServeTime = `${dayjs(range[0]).format('YYYY-MM-DD')} 00:00:00`
      params.maxServeTime = `${dayjs(range[1]).format('YYYY-MM-DD')} 23:59:59`
    }
    delete params.serveTime
    const res = await getServeMonitorList({
      ...params,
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
