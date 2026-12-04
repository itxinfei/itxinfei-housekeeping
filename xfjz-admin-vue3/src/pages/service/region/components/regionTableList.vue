<!-- 区域设置服务内层列表（复用 baseTableList；区域价格可编辑） -->
<template>
  <base-table-list
    :columns="regionCOLUMN"
    :list-data="listData"
    :pagination="props.pagination"
    :with-sort="false"
    row-key="index"
    @on-page-change="(v) => emit('onPageChange', v)"
    @selectChange="onSelectChange"
  >
    <!-- 是否热门 -->
    <template #isHot="{ row }">
      <div class="isHot">
        <span>{{ row.isHot === 1 ? '是' : '否' }}</span>
      </div>
    </template>
    <!-- 操作列：热门 / 删除 / 上下架 -->
    <template #op="{ row }">
      <a class="font-bt" @click="handleClickSetHot(row)">{{
        row.isHot === 0 ? '设置热门' : '取消热门'
      }}</a>
      <a
        :class="
          props.isActive == '1' || row.saleStatus !== 0
            ? 'text-forbidden btn-dl'
            : 'btn-dl'
        "
        @click="handleClickDelete(row)"
        >删除</a
      >
      <a class="font-bt" @click="handleClickConfirm(row, row.saleStatus)">{{
        row.saleStatus !== 2 ? '上架' : '下架'
      }}</a>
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
import { Input } from 'tdesign-vue-next'
import BaseTableList from '@/components/baseTableList/index.vue'

const props = defineProps({
  listData: {
    type: [Object, Array],
    default: () => []
  },
  // 调用方 editRegion.vue 从 route.params 解构，类型为 string | string[]
  isActive: {
    type: [Boolean, String, Array],
    default: undefined
  },
  pagination: {
    type: Object,
    default: () => ({})
  }
})

const emit = defineEmits([
  'fetchData',
  'handleClickSetHot',
  'handleClickDelete',
  'handleEditPrice',
  'onPageChange',
  'handleClickConfirm',
  'selectChange'
])

const onSelectChange = (_value: any, ctx: any) => {
  emit('selectChange', ctx?.selectedRowData || [])
}

const handleClickSetHot = (val: any) => {
  emit('handleClickSetHot', val)
}
const handleClickDelete = (row: any) => {
  emit('handleClickDelete', row)
}
const handleClickConfirm = (row: any, flag: any) => {
  emit('handleClickConfirm', row, flag)
}

// 列定义：区域价格走单元格编辑，状态列用函数渲染
const regionCOLUMN = computed(() => [
  {
    colKey: 'row-select',
    type: 'multiple',
    width: 40
  },
  {
    title: '服务名称',
    align: 'left',
    width: 160,
    minWidth: '70px',
    colKey: 'serveItemName'
  },
  { title: '服务类型', width: 150, minWidth: '150px', colKey: 'serveTypeName' },
  {
    title: '参考价格',
    width: 150,
    minWidth: '150px',
    colKey: 'referencePrice'
  },
  {
    title: '区域价格',
    width: 300,
    colKey: 'price',
    edit: {
      component: Input,
      props: {
        clearable: true,
        autofocus: true
      },
      validateTrigger: 'change',
      abortEditOnEvent: ['onEnter', 'onBlur'],
      // 编辑完成、退出编辑态后触发
      onEdited: (context: any) => {
        emit('handleEditPrice', context.newRowData)
      },
      rules: [
        { required: true, message: '不能为空' },
        {
          message: '必须为大于0,小于10000的数字，且保留两位小数',
          validator: (val: any) => {
            if (Number(val) > 10000 || Number(val) <= 0) {
              return {
                result: false,
                message: '参考服务单价最大不超过10000,最小不小于0',
                type: 'error' as const
              }
            }
            return true
          }
        }
      ]
    }
  },
  {
    title: '是否热门',
    width: 300,
    minWidth: '180px',
    colKey: 'isHot'
  },
  {
    title: '状态',
    colKey: 'saleStatus',
    minWidth: '120px',
    cell: (h: any, { row }: any) => {
      const statusList: Record<number, { label: string }> = {
        0: { label: '草稿' },
        1: { label: '下架' },
        2: { label: '上架' }
      }
      return h(
        'span',
        { class: `status-dot status-dot-${row.saleStatus}` },
        statusList[row.saleStatus]?.label
      )
    }
  },
  {
    align: 'left',
    fixed: 'right',
    width: 180,
    minWidth: '180px',
    colKey: 'op',
    title: '操作'
  }
])
</script>

<style lang="less" scoped src="../../index.less"></style>
<style lang="less" scoped>
:deep(
    .t-table--bordered.t-table__content--scrollable-to-right
      .t-table__cell--fixed-right-first::after
  ) {
  border: none;
}
:deep(.t-table:not(.t-table--row-edit) .t-table__cell--editable .t-icon) {
  margin-left: var(--space-2);
  color: var(--color-bk1);
}
</style>
