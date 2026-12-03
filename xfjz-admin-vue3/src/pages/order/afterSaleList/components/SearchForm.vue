<!-- 售后工单搜索区（复用 baseSearchForm） -->
<template>
  <base-search-form :fields="fields" :initial="initial" @search="onSearch" />
</template>

<script setup lang="ts">
import { TICKET_STATUS, TICKET_TYPE } from '../constants'
import BaseSearchForm from '@/components/baseSearchForm/index.vue'
import type { SearchField } from '@/components/baseSearchForm/index.vue'

const emit: Function = defineEmits(['handleSearch', 'handleReset'])

const fields: SearchField[] = [
  {
    key: 'status',
    label: '工单状态：',
    type: 'select',
    options: TICKET_STATUS,
    labelWidth: 88
  },
  {
    key: 'type',
    label: '工单类型：',
    type: 'select',
    options: TICKET_TYPE,
    labelWidth: 88
  },
  {
    key: 'cityCode',
    label: '城市编码：',
    type: 'input',
    inputType: 'search',
    labelWidth: 88
  },
  { key: 'overdueOnly', label: '仅看超时：', type: 'switch', labelWidth: 98 }
]

const initial = {
  status: '',
  type: '',
  cityCode: '',
  overdueOnly: false
}

const onSearch = (data: Record<string, any>) => {
  emit('handleSearch', data)
}
</script>
