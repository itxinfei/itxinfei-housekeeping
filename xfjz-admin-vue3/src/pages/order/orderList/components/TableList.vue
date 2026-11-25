<!-- 订单列表表格（复用 baseTableList；业务列渲染保留在此） -->
<template>
  <base-table-list
    :columns="COLUMNS"
    :list-data="listData"
    :pagination="pagination"
    row-key="id"
    :multiple-sort="true"
    sort-desc
    @handle-sort-change="(v) => emit('handleSortChange', v)"
    @on-page-change="(v) => emit('onPageChange', v)"
  >
    <template #serveStartTime="{ row }">
      <div class="updateTime">
        <span>{{ row.serveStartTime ? formatDateTimeToDateTimeString(new Date(row.serveStartTime)) : '-' }}</span>
      </div>
    </template>
    <template #op="{ row }">
      <a
        class="op-btn op-btn--danger"
        :class="{ 'is-disabled': row.ordersStatus === 700 || row.payStatus === 2 }"
        @click="emit('handleClickRefund', row)"
        >退款</a
      >
      <a class="op-btn" @click="handleDetail(row)">查看</a>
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

const emit = defineEmits(['handleSortChange', 'onPageChange', 'handleClickRefund'])

const router = useRouter()

const handleDetail = (val: any) => {
  router.push(`/order/orderList/orderDetail/${val.id}`)
}
</script>

<style lang="less" scoped src="../../index.less"></style>
<style lang="less" scoped>
.updateTime {
  display: flex;
  align-items: center;
  font-variant-numeric: tabular-nums;
}

// 操作列文字按钮：间距 8、竖线 1px --line
.op-btn {
  color: var(--brand);
  cursor: pointer;

  &:hover {
    color: var(--brand-hover);
  }

  &:active {
    color: var(--brand-active);
  }

  &.op-btn--danger {
    color: var(--state-danger);

    &:hover {
      color: var(--color-error1);
    }

    &:active {
      color: var(--color-error2);
    }
  }

  &.is-disabled {
    color: var(--text-caption);
    cursor: not-allowed;
    pointer-events: none;
  }

  & + & {
    margin-left: var(--space-2);
    padding-left: var(--space-2);
    border-left: 1px solid var(--line);
  }
}
</style>
