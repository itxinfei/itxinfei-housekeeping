<!-- 优惠券列表与领取记录表格（复用 baseTableList；tab 切换列集与数据源） -->
<template>
  <base-table-list
    min-height="720px"
    :columns="tableColumns"
    :list-data="tableData"
    :pagination="paginationData"
    :row-key="rowKey"
    :select-on-row-click="true"
    :multiple-sort="true"
    sort-by="updateTime"
    :row-height="64"
    :max-height="tableHeight"
    @handle-sort-change="(v) => emit('handleSortChange', v)"
    @on-page-change="(v) => emit('onPageChange', v)"
  >
    <template #before>
      <div class="newBox">
        <button
          v-if="props.activeStatus !== 1"
          class="bt newBoxbutton"
          @click="handleBuild"
        >
          新增优惠券
        </button>
      </div>
    </template>
    <!-- 空态：领取记录与列表文案、间距不同 -->
    <template #empty>
      <NoData
        :photo-mt="props.activeStatus === 1 ? 0 : 60"
        :photo-mb="props.activeStatus === 1 ? 0 : 30"
        :p-mb="props.activeStatus === 1 ? 50 : 75"
        :content="props.activeStatus === 1 ? '暂无领取记录哦~' : '暂无数据'"
      ></NoData>
    </template>
    <!-- 操作列：活动列表 撤销/编辑/领取记录；领取记录 作废 -->
    <template #op="{ row }">
      <template v-if="isAssignTab">
        <a
          :class="row.status !== 1 ? 'text-forbidden font-bt' : 'font-bt'"
          @click="handleVoid(row)"
          >作废</a
        >
      </template>
      <template v-else>
        <a
          :class="
            row.status === 3 || row.status === 4
              ? 'text-forbidden font-bt'
              : 'font-bt'
          "
          @click="handleClickCancel(row)"
          >撤销</a
        >
        <a
          :class="row.status !== 1 ? 'text-forbidden font-bt' : 'font-bt'"
          @click="handleDetail(row)"
          >编辑</a
        >
        <a class="font-bt" @click="handleClickAssign(row)">领取记录</a>
      </template>
    </template>
    <!-- 地址文字过多悬浮 -->
    <template #serveAddress="{ row }">
      <div class="description">
        <span>{{ row.serveAddress }}</span>
        <span
          v-if="row.serveAddress && row.serveAddress.length > 36"
          class="hover"
          >{{ row.serveAddress }}</span
        >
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
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { COLUMNS, PERSON_COLUMNS } from '../constants'
import NoData from '@/components/noData/index.vue'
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
  activeStatus: {
    type: Number,
    default: 0
  }
})

const emit = defineEmits([
  'handleBuild',
  'handleClickCancel',
  'handleSortChange',
  'onPageChange',
  'handleClickAssign',
  'handleVoid'
])

const router = useRouter()

// tab 0：优惠券列表；tab 1：领取记录（固定高度）
const isAssignTab = computed(() => props.activeStatus === 1)
const tableColumns = computed(() =>
  isAssignTab.value ? PERSON_COLUMNS : COLUMNS
)
const tableData = computed(() =>
  isAssignTab.value ? props.DialogFormData : props.listData
)
const paginationData = computed(() =>
  isAssignTab.value ? props.AssignPagination : props.pagination
)
const tableHeight = computed(() => (isAssignTab.value ? '335' : undefined))
const rowKey = 'id'

// 编辑：跳转编辑页
const handleDetail = (val: any) => {
  router.push(`/coupon/couponList/editCoupon/${val.id}`)
}
const handleClickCancel = (row: any) => {
  emit('handleClickCancel', row)
}
const handleClickAssign = (row: any) => {
  emit('handleClickAssign', row)
}
const handleVoid = (row: any) => {
  emit('handleVoid', row)
}
// 新增优惠券
const handleBuild = () => {
  router.push('/coupon/couponList/addCoupon')
}
</script>

<style lang="less" scoped src="../../index.less"></style>
<style lang="less" scoped>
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
