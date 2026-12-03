<!-- 优惠券活动搜索区（复用 baseSearchForm） -->
<template>
  <base-search-form :fields="fields" :initial="initial" @search="onSearch" />
</template>

<script setup lang="ts">
import { COUPON_TYPE, GRANT_STATUS } from '@/constants'
import BaseSearchForm from '@/components/baseSearchForm/index.vue'
import type { SearchField } from '@/components/baseSearchForm/index.vue'

const emit: Function = defineEmits(['handleSearch'])

const fields: SearchField[] = [
  { key: 'id', label: '活动编号：', type: 'input', inputType: 'search' },
  { key: 'name', label: '活动名称：', type: 'input', inputType: 'search' },
  {
    key: 'type',
    label: '优惠券类型：',
    type: 'select',
    options: COUPON_TYPE,
    labelWidth: 84
  },
  { key: 'status', label: '发放状态：', type: 'select', options: GRANT_STATUS }
]

const initial = {
  id: null,
  name: null,
  type: null,
  status: null
}

const onSearch = (data: Record<string, any>) => {
  emit('handleSearch', data)
}
</script>
