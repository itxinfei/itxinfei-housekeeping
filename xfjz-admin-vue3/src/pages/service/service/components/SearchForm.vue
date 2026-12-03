<!-- 服务列表搜索区（复用 baseSearchForm，服务类型由父级 typeSelect 映射） -->
<template>
  <base-search-form
    :fields="fields"
    :initial="initial"
    :inject="inject"
    @search="onSearch"
    @reset="onReset"
  />
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { SERVICE_STATUS } from '@/constants'
import BaseSearchForm from '@/components/baseSearchForm/index.vue'
import type { SearchField } from '@/components/baseSearchForm/index.vue'

const props = defineProps({
  initSearch: {
    type: [String, Number],
    default: 0
  },
  typeSelect: {
    type: Array,
    default: () => []
  }
})

const emit: Function = defineEmits(['handleSearch', 'handleReset'])

const fields = computed(() => [
  { key: 'name', label: '服务名称：', type: 'input', inputType: 'search' },
  {
    key: 'serveTypeId',
    label: '服务类型：',
    type: 'select',
    options: props.typeSelect.map((item: any) => ({
      label: item.name,
      value: item.id
    }))
  },
  {
    key: 'activeStatus',
    label: '状态：',
    type: 'select',
    options: SERVICE_STATUS,
    labelWidth: 42
  }
])

const initial = {
  serveTypeId: null,
  name: '',
  activeStatus: null
}

// 路由带入的服务类型
const inject = computed(() =>
  props.initSearch ? { serveTypeId: props.initSearch } : {}
)

const onSearch = (data: Record<string, any>) => {
  emit('handleSearch', data)
}
const onReset = () => {
  emit('handleReset')
}
</script>
