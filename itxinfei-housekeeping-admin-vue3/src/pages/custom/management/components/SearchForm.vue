<!-- 客户管理搜索区（复用 baseSearchForm） -->
<template>
  <base-search-form
    :fields="fields"
    :initial="initial"
    :label-width="100"
    @search="onSearch"
  />
</template>

<script setup lang="ts">
import BaseSearchForm from '@/components/baseSearchForm/index.vue'
import type { SearchField } from '@/components/baseSearchForm/index.vue'

const emit: Function = defineEmits(['handleSearch'])

const fields: SearchField[] = [
  {
    key: 'nickname',
    label: '客户姓名：',
    type: 'input',
    inputType: 'search',
    labelWidth: 70
  },
  { key: 'phone', label: '手机号码：', type: 'input', inputType: 'search' }
]

const initial = {
  nickname: '',
  phone: ''
}

const onSearch = (data: Record<string, any>) => {
  emit('handleSearch', data)
}
</script>
