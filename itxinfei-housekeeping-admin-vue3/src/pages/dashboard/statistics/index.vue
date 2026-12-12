<!-- 订单多维统计报表（OP-DASH-002）：按日/城市/服务类型/服务项分组，查看下单、支付、完成、取消、退单率、GMV、客单价与平均时长 -->
<template>
  <div class="base-up-wapper bgTable min-h">
    <base-search-form
      :fields="searchFields"
      :initial="initial"
      label-width="90px"
      @search="onSearch"
    />

    <div class="toolbar">
      <t-button theme="primary" :loading="exporting" @click="handleExport">
        导出统计报表
      </t-button>
    </div>

    <base-table-list
      :columns="columns"
      :list-data="listData"
      :loading="loading"
      :with-sort="false"
      row-key="dimensionKey"
      empty-text="暂无统计数据"
    >
      <template #refundRate="{ row }">
        {{ fmtRate(row.refundRate) }}
      </template>
      <template #gmv="{ row }">
        {{ fmtMoney(row.gmv) }}
      </template>
      <template #avgPrice="{ row }">
        {{ fmtMoney(row.avgPrice) }}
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
import { ref, onMounted } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import dayjs from 'dayjs'
import { getStatisticsGroupData, exportStatisticsGroupData } from '@/api/detail'
import BaseSearchForm from '@/components/baseSearchForm/index.vue'
import BaseTableList from '@/components/baseTableList/index.vue'

const listData = ref<any[]>([])
const loading = ref(false)
const exporting = ref(false)
const searchData = ref<Record<string, any>>({})

const defaultRange = [
  dayjs().subtract(30, 'day').format('YYYY-MM-DD'),
  dayjs().format('YYYY-MM-DD')
]

const initial = ref({
  groupBy: 'date',
  dateRange: defaultRange.slice(),
  cityCode: null,
  serveTypeId: null,
  serveItemId: null
})

const searchFields = [
  {
    key: 'groupBy',
    label: '分组维度',
    type: 'select',
    options: [
      { label: '按日', value: 'date' },
      { label: '按城市', value: 'city' },
      { label: '按服务类型', value: 'serveType' },
      { label: '按服务项', value: 'serveItem' }
    ],
    placeholder: '请选择分组维度'
  },
  { key: 'dateRange', label: '统计时间', type: 'date-range', labelWidth: 90 },
  {
    key: 'cityCode',
    label: '城市编码',
    type: 'input',
    placeholder: '可选，城市编码'
  },
  {
    key: 'serveTypeId',
    label: '服务类型ID',
    type: 'input',
    placeholder: '可选，服务类型id'
  },
  {
    key: 'serveItemId',
    label: '服务项ID',
    type: 'input',
    placeholder: '可选，服务项id'
  }
]

const columns = [
  { colKey: 'dimensionName', title: '分组', minWidth: 160, ellipsis: true },
  { colKey: 'totalOrderNum', title: '下单量', width: 100 },
  { colKey: 'payOrderNum', title: '支付量', width: 100 },
  { colKey: 'finishOrderNum', title: '完成量', width: 100 },
  { colKey: 'cancelOrderNum', title: '取消量', width: 100 },
  { colKey: 'refundRate', title: '退单率', width: 110, cell: 'refundRate' },
  { colKey: 'gmv', title: 'GMV（元）', width: 130, cell: 'gmv' },
  { colKey: 'avgPrice', title: '客单价（元）', width: 130, cell: 'avgPrice' },
  {
    colKey: 'avgAcceptMinutes',
    title: '平均接单（分钟）',
    width: 140,
    cell: 'avgAcceptMinutes'
  },
  {
    colKey: 'avgServeMinutes',
    title: '平均服务（分钟）',
    width: 140,
    cell: 'avgServeMinutes'
  }
]

function fmtMoney(v: any) {
  return v == null || v === '' ? '—' : Number(v).toFixed(2)
}

function fmtRate(v: any) {
  return v == null || v === '' ? '—' : `${Number(v).toFixed(2)}%`
}

function fmtMinutes(v: any) {
  return v == null || v === '' ? '—' : Number(v).toFixed(2)
}

function isSuccess(res: any) {
  return (res?.code ?? res?.data?.code) === 200
}

function buildSearchParams() {
  const params: Record<string, any> = { ...searchData.value }
  const range = params.dateRange
  if (range && range.length === 2) {
    params.minTime = `${dayjs(range[0]).format('YYYY-MM-DD')} 00:00:00`
    params.maxTime = `${dayjs(range[1]).format('YYYY-MM-DD')} 23:59:59`
  }
  delete params.dateRange
  return params
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getStatisticsGroupData(buildSearchParams())
    if (isSuccess(res)) {
      listData.value = res.data || []
    } else {
      MessagePlugin.error(res?.msg || '查询失败')
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

async function handleExport() {
  exporting.value = true
  try {
    const res = await exportStatisticsGroupData(buildSearchParams())
    const disposition = decodeURIComponent(
      res?.headers?.['content-disposition'] || ''
    )
    const parts = disposition.split("utf-8''")
    const blob = new Blob([res.data], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
    })
    const objectUrl = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = objectUrl
    link.download = parts[1] || '分组统计报表.xlsx'
    link.click()
    URL.revokeObjectURL(objectUrl)
  } catch (e) {
    console.error(e)
    MessagePlugin.error('导出失败')
  } finally {
    exporting.value = false
  }
}

function onSearch(form: any) {
  searchData.value = form || {}
  fetchData()
}

onMounted(() => {
  searchData.value = { ...initial.value }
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
</style>
