<!-- 券回退流水（OP-CPN-002）：订单取消后券回退记录对账查看 -->
<template>
  <div class="base-up-wapper bgTable min-h">
    <div class="toolbar">
      <span class="text-muted">
        订单取消后已核销券按订单号反查回退；已过期券不回退，仅在此留痕。用于活动优惠总额对账。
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
      empty-text="暂无券回退记录"
      @on-page-change="onPageChange"
    >
      <template #discountAmount="{ row }">
        <span>{{ formatAmount(row.discountAmount) }}</span>
      </template>
      <template #writeOffTime="{ row }">
        <span>{{ formatTime(row.writeOffTime) }}</span>
      </template>
      <template #useBackTime="{ row }">
        <span>{{ formatTime(row.useBackTime) }}</span>
      </template>
    </base-table-list>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import { getCouponUseBackList } from '@/api/coupon'
import BaseSearchForm from '@/components/baseSearchForm/index.vue'
import BaseTableList from '@/components/baseTableList/index.vue'

const listData = ref<any[]>([])
const loading = ref(false)
const searchData = ref<Record<string, string>>({})
const pagination = ref({ current: 1, pageSize: 10, total: 0 })

const searchFields = computed(() => [
  {
    key: 'couponId',
    label: '优惠券ID',
    type: 'input',
    placeholder: '请输入优惠券id'
  },
  {
    key: 'userId',
    label: '用户ID',
    type: 'input',
    placeholder: '请输入用户id'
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
  { colKey: 'couponId', title: '优惠券ID', width: 160 },
  { colKey: 'couponName', title: '优惠券名称', minWidth: 160, ellipsis: true },
  { colKey: 'userName', title: '用户', width: 100 },
  { colKey: 'userPhone', title: '手机号', width: 130 },
  { colKey: 'ordersId', title: '订单ID', width: 170 },
  {
    colKey: 'discountAmount',
    title: '优惠额(元)',
    width: 110,
    cell: 'discountAmount'
  },
  {
    colKey: 'writeOffTime',
    title: '核销时间',
    width: 170,
    cell: 'writeOffTime'
  },
  { colKey: 'useBackTime', title: '回退时间', width: 170, cell: 'useBackTime' }
]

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
    const res = await getCouponUseBackList({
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
