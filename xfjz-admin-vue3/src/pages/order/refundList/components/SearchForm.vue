<!-- 退款列表搜索区（复用 baseSearchForm，交易完成时间保留原区间限制逻辑） -->
<template>
  <base-search-form :fields="fields" :initial="initial" @search="onSearch">
    <template #field-createTime="{ formData }">
      <t-date-range-picker
        v-model="formData.createTime"
        placeholder="日期"
        :presets="presets"
        :disable-date="{ before: dateRange[0], after: dateRange[1] }"
        clearable
        @pick="handleCellClick"
      />
    </template>
  </base-search-form>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import dayjs from 'dayjs'
import { ORDER_STATUS } from '@/constants'
import BaseSearchForm from '@/components/baseSearchForm/index.vue'
import type { SearchField } from '@/components/baseSearchForm/index.vue'

const emit: Function = defineEmits(['handleSearch', 'handleReset'])

const fields: SearchField[] = [
  {
    key: 'ordersCode',
    label: '订单编号：',
    type: 'input',
    inputType: 'search'
  },
  {
    key: 'contactsName',
    label: '服务人员电话：',
    type: 'input',
    inputType: 'search',
    labelWidth: 98
  },
  {
    key: 'ordersStatus',
    label: '订单状态：',
    type: 'select',
    options: ORDER_STATUS
  },
  {
    key: 'createTime',
    label: '交易完成时间：',
    type: 'date-range',
    labelWidth: 98
  }
]

const initial = {
  ordersCode: '',
  contactsName: '',
  ordersStatus: '',
  createTime: []
}

const dateRange = ref<any[]>([])
function handleCellClick(value: any) {
  dateRange.value = [
    dayjs(value).subtract(1, 'year').endOf('year').toDate(),
    dayjs(value).endOf('year').toDate()
  ]
}

const presets = ref({
  近一周: [new Date(Date.now() - 7 * 24 * 60 * 60 * 1000), new Date()],
  近三天: [new Date(Date.now() - 3 * 24 * 60 * 60 * 1000), new Date()],
  近一天: [new Date(Date.now() - 24 * 60 * 60 * 1000), new Date()]
})

const onSearch = (data: Record<string, any>) => {
  emit('handleSearch', data)
}
</script>
