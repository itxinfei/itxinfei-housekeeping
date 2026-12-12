<!-- 订单列表搜索区（复用 baseSearchForm） -->
<template>
  <base-search-form :fields="fields" :initial="initial" @search="onSearch" />
</template>

<script setup lang="ts">
import { ORDER_STATUS, TRADE_STATUS, REFUND_STATUS } from '@/constants'
import BaseSearchForm from '@/components/baseSearchForm/index.vue'
import type { SearchField } from '@/components/baseSearchForm/index.vue'

defineProps({
  initSearch: {
    type: [Object, Array, String],
    default: ''
  },
  typeSelect: {
    type: Array,
    default: () => []
  }
})
const emit: Function = defineEmits(['handleSearch', 'handleReset'])

const fields: SearchField[] = [
  { key: 'id', label: '订单编号：', type: 'input', inputType: 'search' },
  {
    key: 'contactsPhone',
    label: '客户电话：',
    type: 'input',
    inputType: 'search'
  },
  { key: 'createTime', label: '下单时间：', type: 'date-range' },
  {
    key: 'ordersStatus',
    label: '订单状态：',
    type: 'select',
    options: ORDER_STATUS
  },
  {
    key: 'payStatus',
    label: '支付状态：',
    type: 'select',
    options: TRADE_STATUS
  },
  {
    key: 'refundStatus',
    label: '退款状态：',
    type: 'select',
    options: REFUND_STATUS
  }
]

const initial = {
  id: '',
  contactsPhone: '',
  ordersStatus: '',
  payStatus: '',
  createTime: [],
  refundStatus: ''
}

const onSearch = (data: Record<string, any>) => {
  emit('handleSearch', data)
}
</script>
