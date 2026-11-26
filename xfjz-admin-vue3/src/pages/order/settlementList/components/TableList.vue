<!-- 结算单表格（复用 baseTableList） -->
<template>
  <base-table-list
    min-height="720px"
    :columns="COLUMNS"
    :list-data="props.listData"
    :pagination="props.pagination"
    @handle-sort-change="(v) => emit('handleSortChange', v)"
    @on-page-change="(v) => emit('onPageChange', v)"
  >
    <template #op="{ row }">
      <a class="font-bt" @click="emit('handleClickDetail', row)">查看</a>
    </template>
  </base-table-list>
</template>

<script setup lang="ts">
import { COLUMNS } from '../constants'
import BaseTableList from '@/components/baseTableList/index.vue'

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
  'handleClickDetail'
])
</script>

<style lang="less" scoped src="../../index.less"></style>
<style lang="less" scoped>
.net-amount {
  font-weight: 600;
}
</style>
