<!-- 区域管理表格（复用 baseTableList；新建按钮与六个操作保留在此） -->
<template>
  <base-table-list
    :columns="COLUMNS"
    :list-data="listData"
    :pagination="pagination"
    row-key="index"
    sort-by="serviceCallNumber"
    @handle-sort-change="(v) => emit('handleSort', v)"
    @on-page-change="(v) => emit('onPageChange', v)"
  >
    <template #before>
      <div class="newBox">
        <button class="bt newBoxbutton" @click="emit('handleBuild')">
          新建
        </button>
      </div>
    </template>
    <template #updateTime="{ row }">
      <div>
        <div>
          {{
            row.updateTime
              ? formatDateTimeToDateTimeString(new Date(row.updateTime))
              : '-'
          }}
        </div>
      </div>
    </template>
    <template #op="{ row }">
      <a
        :class="row.activeStatus !== 0 ? 'text-forbidden btn-dl' : 'btn-dl'"
        @click="emit('handleClickDelete', row, 3)"
        >删除</a
      >
      <a class="font-bt" @click="emit('handleClickEdit', row)">编辑</a>
      <a class="font-bt" @click="handleClickBusiness(row)">调度配置</a>
      <a class="font-bt" @click="handleClickDetail(row)">设置服务</a>
      <a
        class="font-bt"
        @click="emit('handleClickDelete', row, row.activeStatus)"
        >{{ row.activeStatus === 2 ? '禁用' : '启用' }}</a
      >
      <a class="font-bt" @click="emit('handleRefreshCache', row.id)"
        >缓存刷新</a
      >
    </template>
  </base-table-list>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { COLUMNS } from '../constants'
import { formatDateTimeToDateTimeString } from '@/utils/date'
import BaseTableList from '@/components/baseTableList/index.vue'

defineProps({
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
  'handleClickEdit',
  'handleBuild',
  'handleClickDelete',
  'handleSort',
  'onPageChange',
  'handleRefreshCache'
])

const router = useRouter()

const handleClickDetail = (val: any) => {
  router.push(`region/editRegion/${val.id}/${val.isActive}`)
}
const handleClickBusiness = (row: any) => {
  router.push(`region/setBusiness/${row.id}`)
}
</script>

<style lang="less" scoped src="../../index.less"></style>
