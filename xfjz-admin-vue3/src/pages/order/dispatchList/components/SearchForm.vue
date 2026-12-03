<!-- 派单列表搜索区（复用 baseSearchForm，服务类型/城市由父级传入） -->
<template>
  <base-search-form
    :fields="fields"
    :initial="initial"
    :inject="inject"
    @search="onSearch"
  />
</template>

<script setup lang="ts">
import { computed } from 'vue'
import BaseSearchForm from '@/components/baseSearchForm/index.vue'
import type { SearchField } from '@/components/baseSearchForm/index.vue'

const props = defineProps({
  typeSelect: {
    type: Array,
    default: () => []
  },
  cityList: {
    type: Array,
    default: () => []
  }
})

const emit: Function = defineEmits(['handleSearch', 'handleReset'])

const fields = computed(() => [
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
    key: 'contactsName',
    label: '服务名称：',
    type: 'input',
    inputType: 'search'
  },
  {
    key: 'cityCode',
    label: '城市：',
    type: 'select',
    options: (props.cityList as any[]).map((item: any) => ({
      label: item.name,
      value: item.cityCode
    }))
  }
])

const initial = {
  serveTypeId: '',
  contactsName: '',
  cityCode: ''
}

// 默认选中首个城市
const inject = computed(() => ({
  cityCode: ((props.cityList as any[])[0]?.cityCode || '') as string
}))

const onSearch = (data: Record<string, any>) => {
  emit('handleSearch', data)
}
</script>
