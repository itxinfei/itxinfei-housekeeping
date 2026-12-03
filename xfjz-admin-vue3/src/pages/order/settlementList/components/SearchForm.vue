<!-- 结算单搜索区（复用 baseSearchForm） -->
<template>
  <base-search-form :fields="fields" :initial="initial" @search="onSearch" />
</template>

<script setup lang="ts">
import { SETTLE_STATUS, SUBJECT_TYPE } from '../constants'
import BaseSearchForm from '@/components/baseSearchForm/index.vue'
import type { SearchField } from '@/components/baseSearchForm/index.vue'

const emit: Function = defineEmits(['handleSearch', 'handleReset'])

const fields: SearchField[] = [
  {
    key: 'status',
    label: '结算状态：',
    type: 'select',
    options: SETTLE_STATUS,
    labelWidth: 96
  },
  {
    key: 'subjectType',
    label: '主体类型：',
    type: 'select',
    options: SUBJECT_TYPE,
    labelWidth: 96
  }
]

const initial = {
  status: '',
  subjectType: ''
}

const onSearch = (data: Record<string, any>) => {
  emit('handleSearch', data)
}
</script>
