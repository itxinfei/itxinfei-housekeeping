<!-- 派单列表表格（复用 baseTableList；选中行受控、行高 64） -->
<template>
  <base-table-list
    :columns="tableColumns"
    :list-data="tableData"
    :pagination="paginationData"
    :row-key="rowKey"
    :select-on-row-click="true"
    :selected-row-keys="selectedRowKeys"
    :multiple-sort="true"
    sort-by="updateTime"
    :max-height="tableHeight"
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
        :class="
          row.saleStatus === 2
            ? 'text-forbidden font-bt btn-split-right'
            : 'font-bt btn-split-right'
        "
        @click="handleClickAssign(row)"
        >指派</a
      >
      <a
        :class="
          row.ordersStatus === 700
            ? 'text-forbidden font-bt line'
            : 'font-bt line'
        "
        @click="handleClickRefund(row)"
        >退款</a
      >
      <a class="font-bt btn-split-left" @click="handleDetail(row)">查看</a>
    </template>
    <template #op2="{ row }">
      <a
        :class="row.saleStatus === 2 ? 'text-forbidden font-bt' : 'font-bt'"
        @click="handleClickAssign(row)"
        >查看</a
      >
    </template>
    <template #serveAddress="{ row }">
      <div class="description">
        <span>{{ row.serveAddress }}</span>
        <span v-if="row.serveAddress && row.serveAddress.length > 36" class="hover">{{
          row.serveAddress
        }}</span>
      </div>
    </template>
  </base-table-list>
</template>

<script lang="ts">
export default {
  name: 'ListBase'
}
</script>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { COLUMNS, PERSON_COLUMNS } from '../constants'
import { formatDateTimeToDateTimeString } from '@/utils/date'
import BaseTableList from '@/components/baseTableList/index.vue'

const props = defineProps({
  listData: {
    type: [Object, Array],
    default: () => []
  },
  pagination: {
    type: Object,
    default: () => ({})
  },
  DialogFormData: {
    type: [Object, Array],
    default: () => []
  },
  AssignPagination: {
    type: Object,
    default: () => ({})
  },
  activeStatus: {}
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

// tab 0：派单列表；tab 1：指派弹窗内的列表（固定高度）
const isAssignTab = computed(() => props.activeStatus === 1)
const tableColumns = computed(() => (isAssignTab.value ? PERSON_COLUMNS : COLUMNS))
const tableData = computed(() =>
  isAssignTab.value ? props.DialogFormData : props.listData
)
const paginationData = computed(() =>
  isAssignTab.value ? props.AssignPagination : props.pagination
)
const tableHeight = computed(() => (isAssignTab.value ? '335' : undefined))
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
.baseList {
  :deep(.t-table td) {
    height: 64px !important;
  }
}
.headPortrait {
  display: flex;
  align-items: center;
}
:deep(.t-table__filter-icon) {
  display: none;
}
.updateTime {
  display: flex;
  align-items: center;
  .linjin {
    margin-left: 6px;
    width: 17px;
    height: 17px;
    background-image: url('@/assets/icon_linjin@2x.png');
    background-size: 100% 100%;
  }
}
</style>
