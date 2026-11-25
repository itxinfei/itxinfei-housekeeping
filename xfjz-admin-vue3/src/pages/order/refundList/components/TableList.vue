<!-- 退款列表表格（复用 baseTableList；tab 与业务列保留在此） -->
<template>
  <base-table-list
    :columns="COLUMNS"
    :list-data="listData"
    :pagination="pagination"
    row-key="id"
    sort-by="updateTime"
    :multiple-sort="true"
    select-on-row-click
    @handle-sort-change="(v) => emit('handleSortChange', v)"
    @on-page-change="(v) => emit('onPageChange', v)"
  >
    <template #before>
      <div class="newBox">
        <switchBar :data="tableBar" @changeId="changeId"></switchBar>
      </div>
    </template>
    <template #updateTime="{ row }">
      <div class="updateTime">
        <span>{{ row.updateTime ? formatDateTimeToDateTimeString(new Date(row.updateTime)) : '-' }}</span>
      </div>
    </template>
    <template #contactsPhone="{ row }">
      <span>
        {{ row.contactsPhone.slice(0, 4) + ' ' + row.contactsPhone.slice(4, 7) + ' ' + row.contactsPhone.slice(7, 11) }}
      </span>
    </template>
    <template #op2="{ row }">
      <a :class="row.saleStatus === 2 ? 'text-forbidden font-bt' : 'font-bt'" @click="emit('handleClickDetail', row)">查看</a>
    </template>
    <template #serveAddress="{ row }">
      <div class="description">
        <span>{{ row.serveAddress }}</span>
        <span v-if="row.serveAddress.length > 36" class="hover">{{ row.serveAddress }}</span>
      </div>
    </template>
  </base-table-list>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { COLUMNS } from '../constants'
import { formatDateTimeToDateTimeString } from '@/utils/date'
import BaseTableList from '@/components/baseTableList/index.vue'
import switchBar from '@/components/switchBar/switchBar.vue'

const props = defineProps({
  listData: {
    type: Object,
    default: () => ({})
  },
  pagination: {
    type: Object,
    default: () => ({})
  }
})

const emit = defineEmits([
  'fetchData',
  'handleSortChange',
  'onPageChange',
  'handleClickDetail',
  'handleSelectChange',
  'changeTab'
])

// tab 数据
const tableBar = ref([
  { name: '全部', id: null, value: undefined },
  { name: '退款处理中', id: '0', value: undefined },
  { name: '退款成功', id: '1', value: undefined },
  { name: '退款失败', id: '2', value: undefined }
])

const changeId = (val: number) => {
  emit('changeTab', val)
}
</script>

<style lang="less" scoped src="../../index.less"></style>
<style lang="less" scoped>
.updateTime {
  display: flex;
  align-items: center;
}
</style>
