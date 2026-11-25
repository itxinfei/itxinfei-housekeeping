<!-- 历史订单表格（复用 baseTableList；查看详情跳转保留在此） -->
<template>
  <base-table-list
    :columns="COLUMNS"
    :list-data="listData"
    :pagination="pagination"
    row-key="id"
    :multiple-sort="true"
    :with-sort="false"
    @on-page-change="(v) => emit('onPageChange', v)"
  >
    <template #updateTime="{ row }">
      <div class="updateTime">
        <span>{{ row.updateTime ? formatDateTimeToDateTimeString(new Date(row.updateTime)) : '-' }}</span>
      </div>
    </template>
    <template #op="{ row }">
      <a class="font-bt" @click="handleDetail(row)">查看</a>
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
import { useRouter } from 'vue-router'
import { COLUMNS } from '../constants'
import { formatDateTimeToDateTimeString } from '@/utils/date'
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
  'handleBuild',
  'handleClickCancel',
  'onPageChange',
  'handleClickRefund'
])

const router = useRouter()

const handleDetail = (val: any) => {
  router.push(`/order/historyList/orderDetail/${val.id}`)
}
</script>

<style lang="less" scoped src="../../index.less"></style>
<style lang="less" scoped>
.updateTime {
  display: flex;
  align-items: center;
}
</style>
