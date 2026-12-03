<!-- 服务人员列表搜索区（复用 baseSearchForm） -->
<template>
  <base-search-form :fields="fields" :initial="initial" @search="onSearch" />
</template>

<script setup lang="ts">
import BaseSearchForm from '@/components/baseSearchForm/index.vue'
import type { SearchField } from '@/components/baseSearchForm/index.vue'

const emit: Function = defineEmits(['handleSearch'])

const fields: SearchField[] = [
  { key: 'name', label: '真实姓名：', type: 'input', inputType: 'search' },
  { key: 'phone', label: '登录账号：', type: 'input', inputType: 'search' },
  {
    key: 'canPickUp',
    label: '接单状态：',
    type: 'radio',
    options: [
      { value: 2, label: '全部' },
      { value: 1, label: '接单中' },
      { value: 0, label: '休息中' }
    ]
  },
  {
    key: 'status',
    label: '账号状态：',
    type: 'radio',
    options: [
      { value: 2, label: '全部' },
      { value: 0, label: '正常' },
      { value: 1, label: '冻结' }
    ]
  }
]

const initial = {
  phone: '',
  status: 2,
  name: '',
  canPickUp: 2
}

const onSearch = (data: Record<string, any>) => {
  emit('handleSearch', data)
}
</script>
