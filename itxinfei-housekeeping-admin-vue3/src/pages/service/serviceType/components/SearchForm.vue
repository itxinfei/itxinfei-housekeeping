<!-- 服务类型（规则）搜索区（复用 baseSearchForm；重置只清空不搜索） -->
<template>
  <base-search-form
    :fields="fields"
    :initial="initial"
    :search-on-reset="false"
    @search="onSearch"
    @reset="onReset"
  />
</template>

<script setup lang="ts">
import { STATUS } from '@/constants'
import BaseSearchForm from '@/components/baseSearchForm/index.vue'
import type { SearchField } from '@/components/baseSearchForm/index.vue'

const emit: Function = defineEmits(['handleSearch', 'handleReset'])

const fields: SearchField[] = [
  { key: 'index', label: '规则编号：', type: 'input', inputType: 'search' },
  {
    key: 'status',
    label: '状态：',
    type: 'select',
    options: STATUS,
    labelWidth: 42
  },
  { key: 'serviceCallNumber', label: '规则：', type: 'input' },
  { key: 'updateTime', label: '创建时间：', type: 'date-range' }
]

const initial = {
  index: '',
  status: undefined,
  serviceCallNumber: undefined,
  updateTime: []
}

const onSearch = (data: Record<string, any>) => {
  emit('handleSearch', data)
}
const onReset = () => {
  emit('handleReset')
}
</script>
