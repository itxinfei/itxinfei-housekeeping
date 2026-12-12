<!-- 历史订单搜索区（复用 baseSearchForm，交易结束时间保留区间限制） -->
<template>
  <base-search-form
    :fields="fields"
    :initial="initial"
    :inject="inject"
    @search="onSearch"
  >
    <template #field-createTime="{ formData }">
      <t-date-range-picker
        v-model="formData.createTime"
        placeholder="日期"
        :presets="presets"
        clearable
        allow-input
        :disable-date="{ after: props.initSearch[1] }"
        @change="onCurrencyChange"
      />
    </template>
  </base-search-form>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import dayjs from 'dayjs'
import { TRADE_STATUS } from '@/constants'
import BaseSearchForm from '@/components/baseSearchForm/index.vue'
import type { SearchField } from '@/components/baseSearchForm/index.vue'

const props = defineProps({
  initSearch: {
    type: Array,
    default: () => []
  }
})

const emit: Function = defineEmits(['handleSearch', 'handleReset'])

const fields: SearchField[] = [
  { key: 'id', label: '订单编号：', type: 'input', inputType: 'search' },
  {
    key: 'serveProviderStaffPhone',
    label: '服务人员电话：',
    type: 'input',
    inputType: 'search',
    labelWidth: 98
  },
  {
    key: 'ordersStatus',
    label: '订单状态：',
    type: 'select',
    options: [
      { label: '订单完成', value: '500' },
      { label: '已取消', value: '600' },
      { label: '已关闭', value: '700' }
    ]
  },
  {
    key: 'createTime',
    label: '交易结束时间：',
    type: 'date-range',
    labelWidth: 98
  },
  {
    key: 'payStatus',
    label: '支付状态：',
    type: 'select',
    options: TRADE_STATUS
  },
  {
    key: 'refundStatus',
    label: '退款状态：',
    type: 'select',
    options: [
      { value: 2, label: '退款成功' },
      { value: 3, label: '退款失败' }
    ]
  }
]

const initial = {
  id: null,
  serveProviderStaffPhone: null,
  ordersStatus: null,
  createTime: [],
  payStatus: null,
  refundStatus: null
}

// 父级带入的默认交易时间
const inject = computed(() => ({
  createTime: props.initSearch
}))

const dateRange = ref(props.initSearch)

// 时间间隔不能大于 365 天
const onCurrencyChange = (val: any[]) => {
  if (!val || val.length <= 0) {
    dateRange.value = []
  } else if (dayjs(val[1]).diff(dayjs(val[0]), 'day') > 365) {
    MessagePlugin.error('时间间隔不能大于365天')
  }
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
