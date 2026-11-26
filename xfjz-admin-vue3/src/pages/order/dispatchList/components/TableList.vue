<!-- 派单列表表格（复用 baseTableList；选中行受控、行高 64） -->
<template>
  <base-table-list
    min-height="720px"
    :columns="COLUMNS"
    :list-data="listData"
    :pagination="pagination"
    row-key="id"
    :select-on-row-click="true"
    :selected-row-keys="selectedRowKeys"
    :multiple-sort="true"
    sort-by="updateTime"
    :row-height="64"
    @select-change="rehandleSelectChange"
    @handle-sort-change="(v) => emit('handleSortChange', v)"
    @on-page-change="(v) => emit('onPageChange', v)"
  >
    <template #updateTime="{ row }">
      <div class="updateTime">
        <span>{{ formatDateTimeToDateTimeString(new Date(row.updateTime)) }}</span>
      </div>
    </template>
    <template #contactsPhone="{ row }">
      <span>
        {{
          row.contactsPhone.slice(0, 4) +
          ' ' +
          row.contactsPhone.slice(4, 7) +
          ' ' +
          row.contactsPhone.slice(7, 11)
        }}
      </span>
    </template>
    <template #op="{ row }">
      <a
        :class="row.saleStatus === 2 ? 'text-forbidden font-bt' : 'font-bt'"
        @click="handleClickAssign(row)"
        >指派</a
      >
      <a
        :class="row.ordersStatus === 700 ? 'text-forbidden font-bt' : 'font-bt'"
        @click="handleClickRefund(row)"
        >退款</a
      >
      <a class="font-bt" @click="handleDetail(row)">查看</a>
    </template>
  </base-table-list>
</template>

<script lang="ts">
export default {
  name: 'ListBase'
}
</script>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { COLUMNS } from '../constants'
import { formatDateTimeToDateTimeString } from '@/utils/date'
import BaseTableList from '@/components/baseTableList/index.vue'

defineProps({
  listData: {
    type: [Object, Array],
    default: () => []
  },
  pagination: {
    type: Object,
    default: () => ({})
  }
})

const emit = defineEmits([
  'fetchData',
  'handleBuild',
  'handleClickCancel',
  'handleSortChange',
  'onPageChange',
  'handleClickRefund',
  'handleClickAssign',
  'handleSelectChange'
])

const router = useRouter()
const selectedRowKeys = ref<any[]>([])
const rowKey = 'id'

const handleClickRefund = (val: any) => {
  emit('handleClickRefund', val)
}
const handleDetail = (val: any) => {
  router.push(`/order/orderList/orderDetail/${val.id}`)
}
const handleClickCancel = (row: any) => {
  emit('handleClickCancel', row)
}
const handleClickAssign = (row: any) => {
  emit('handleClickAssign', row)
}
const rehandleSelectChange = (value: any, ctx: any) => {
  selectedRowKeys.value = value
  emit('handleSelectChange', value)
}
</script>

<style lang="less" scoped src="../../index.less"></style>
<style lang="less" scoped>
:deep(.t-table__filter-icon) {
  display: none;
}
.updateTime {
  display: flex;
  align-items: center;
}
</style>
