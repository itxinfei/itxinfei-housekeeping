<!-- 评价订单搜索区（复用 baseSearchForm；切换评价类型时重置） -->
<template>
  <base-search-form
    :fields="fields"
    :initial="initial"
    :inject="inject"
    :reset-token="replyType"
    :search-on-reset="false"
    @search="onSearch"
    @reset="onReset"
  />
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { Score, EVAL_AUDIT_STATUS } from '@/constants'
import BaseSearchForm from '@/components/baseSearchForm/index.vue'
import type { SearchField } from '@/components/baseSearchForm/index.vue'

const props = defineProps({
  replyType: {
    type: String,
    default: '0'
  },
  initSearchId: {
    type: String,
    default: ''
  }
})

const emit: Function = defineEmits(['handleSearch', 'handleReset'])

const fields: SearchField[] = [
  { key: 'targetId', label: '评价对象编号：', type: 'input', labelWidth: 100 },
  { key: 'scoreLevel', label: '评分等级：', type: 'select', options: Score },
  {
    key: 'auditStatus',
    label: '审核状态：',
    type: 'select',
    options: EVAL_AUDIT_STATUS
  },
  { key: 'updateTime', label: '评价时间：', type: 'date-range' }
]

const initial = {
  scoreLevel: '',
  auditStatus: '',
  targetId: '',
  updateTime: []
}

// 路由带入的评价对象编号
const inject = computed(() => ({
  targetId: props.initSearchId || ''
}))

const onSearch = (data: Record<string, any>) => {
  emit('handleSearch', data)
}
const onReset = () => {
  emit('handleReset')
}
</script>
