<!-- 服务人员审核搜索区（复用 baseSearchForm） -->
<template>
  <base-search-form :fields="fields" :initial="initial" @search="onSearch" />
</template>

<script setup lang="ts">
import BaseSearchForm from '@/components/baseSearchForm/index.vue'
import type { SearchField } from '@/components/baseSearchForm/index.vue'

defineProps({
  initSearch: {
    type: Number,
    default: 0
  },
  typeSelect: {
    type: Array,
    default: () => []
  }
})

const emit: Function = defineEmits(['handleSearch', 'handleReset'])

const fields: SearchField[] = [
  { key: 'name', label: '真实姓名：', type: 'input', inputType: 'search' },
  { key: 'idCardNo', label: '身份证号：', type: 'input', inputType: 'search' },
  {
    key: 'auditStatus',
    label: '审核状态：',
    type: 'radio',
    options: [
      { value: 2, label: '全部' },
      { value: 1, label: '已审核' },
      { value: 0, label: '未审核' }
    ]
  },
  {
    key: 'certificationStatus',
    label: '认证状态：',
    type: 'radio',
    options: [
      { value: 1, label: '全部' },
      { value: 2, label: '认证通过' },
      { value: 3, label: '认证失败' }
    ]
  }
]

const initial = {
  name: '',
  idCardNo: '',
  auditStatus: 2,
  certificationStatus: 1
}

const onSearch = (data: Record<string, any>) => {
  emit('handleSearch', data)
}
</script>
