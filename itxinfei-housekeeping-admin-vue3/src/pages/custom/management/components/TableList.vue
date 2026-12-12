<!-- 客户管理表格（复用 baseTableList） -->
<template>
  <base-table-list
    :columns="COLUMNS"
    :list-data="props.listData"
    :pagination="props.pagination"
    row-key="index"
    :multiple-sort="true"
    @handle-sort-change="(v) => emit('handleSortChange', v)"
    @on-page-change="(v) => emit('onPageChange', v)"
  >
    <template #op="{ row }">
      <a class="font-bt" @click="emit('handleClickFreeze', row, row.status)">{{
        row.status === 0 ? '冻结' : '解冻'
      }}</a>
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
  },
  isActive: {
    type: Number
  }
})

const emit = defineEmits([
  'handleClickFreeze',
  'handleSortChange',
  'onPageChange'
])
</script>

<style lang="less" scoped src="../../index.less"></style>
<style lang="less" scoped>
.headPortrait {
  display: flex;
  align-items: center;
}
</style>
