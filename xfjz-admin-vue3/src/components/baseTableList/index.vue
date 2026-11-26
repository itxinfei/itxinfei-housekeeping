<!-- 列表表格：统一表格属性、分页、空态、排序图标；业务列渲染用同名插槽透传（见 DESIGN.md 第 9 节） -->
<template>
  <div
    class="baseList bg-wt min-h"
    :class="[`row-h-${props.rowHeight}`, { 'min-h-auto': props.minHeight === 'auto' }]"
  >
    <div class="tableBoxs">
      <slot name="before"></slot>
      <t-config-provider :global-config="globalLocale">
        <t-table
          :data="tableData"
          :columns="tableColumns"
          :row-key="props.rowKey"
          vertical-align="middle"
          :hover="true"
          :select-on-row-click="props.selectOnRowClick"
          :selected-row-keys="props.selectedRowKeys"
          :multiple-sort="props.multipleSort"
          :pagination="paginationProp"
          :disable-data-page="!paginationProp"
          :loading="loadingProp"
          :column-controller="props.columnController"
          :sort="sort"
          show-size-changer
          :hide-sort-tips="true"
          :show-sort-column-bg-color="true"
          table-layout="fixed"
          :max-height="props.maxHeight"
          :scroll="scrollProp"
          @page-change="onPageChange"
          @sort-change="sortChange"
          @select-change="onSelectChange"
          @filter-change="onFilterChange"
        >
          <template #empty>
            <slot name="empty">
              <NoData :content="props.emptyText"></NoData>
            </slot>
          </template>
          <template
            v-for="name in passThroughSlots"
            #[name]="scope"
          >
            <slot :name="name" v-bind="scope" />
          </template>
        </t-table>
      </t-config-provider>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, useSlots, watch } from 'vue'
import { CaretDownSmallIcon } from 'tdesign-icons-vue-next'
import NoData from '@/components/noData/index.vue'

interface Props {
  columns?: any[]
  listData?: any[] | Record<string, any>
  pagination?: Record<string, any>
  rowKey?: string
  sortBy?: string
  // 默认是否倒序（多数页面不传）
  sortDesc?: boolean
  multipleSort?: boolean
  // 整行可选中
  selectOnRowClick?: boolean
  // 受控选中行（不传则表格自行管理）
  selectedRowKeys?: any[]
  // 外部受控 loading（不传则由组件按数据变化自动收起）
  loading?: boolean
  // 列控制器（需要隐藏/自定义列设置时传）
  columnController?: Record<string, any>
  // 是否带默认排序（个别页面无排序）
  withSort?: boolean
  // 固定高度 / 虚拟滚动（申请记录等长列表）
  maxHeight?: string | number
  scroll?: Record<string, any>
  // 空态文案（需要自定义图文间距时用 #empty 插槽覆盖）
  emptyText?: string
  // 行高：默认 48，图文列较多的页面传 64
  rowHeight?: number
  // 最小高度：默认 300px 撑住页面列表区；弹窗内的表格传 auto，避免把弹窗撑高
  minHeight?: string
}

const props = withDefaults(defineProps<Props>(), {
  columns: () => [],
  listData: () => [],
  pagination: () => ({}),
  rowKey: 'id',
  sortBy: 'createTime',
  sortDesc: false,
  multipleSort: false,
  selectOnRowClick: false,
  withSort: true,
  emptyText: '暂无数据',
  rowHeight: 48,
  minHeight: '300px'
})

const emit = defineEmits([
  'fetchData',
  'handleSortChange',
  'onPageChange',
  'handleClickDetail',
  'selectChange',
  'filterChange'
])

const slots = useSlots()
// 除空态外的插槽原样透传给 t-table
const passThroughSlots = computed(() =>
  Object.keys(slots).filter((n) => n !== 'empty' && n !== 'before')
)

const dataLoading = ref(true)

// 表格数据归一化：父级可能传数组、分页对象（{ list } / { data }）或空值，
// t-table 内部会直接展开 data，非数组会导致整页白屏，这里统一收敛为数组
const tableData = computed(() => {
  const d: any = props.listData
  if (Array.isArray(d)) return d
  if (d && Array.isArray(d.list)) return d.list
  if (d && Array.isArray(d.data)) return d.data
  return []
})

const sort = ref<any[] | undefined>(
  props.withSort ? [{ sortBy: props.sortBy, descending: props.sortDesc }] : undefined
)
// 列定义同样收敛为数组，避免父级传空值导致 t-table 内部展开报错；
// 纯文本列统一 ellipsis：地址/备注等长文本不再把行撑成两行
const tableColumns = computed(() => {
  const cols = Array.isArray(props.columns) ? props.columns : []
  return cols.map((col: any) => {
    if (!col || col.cell !== undefined || col.ellipsis !== undefined) return col
    return { ...col, ellipsis: true }
  })
})

const globalLocale = ref({
  table: {
    sortIcon: (h: any) => h && h(CaretDownSmallIcon)
  }
})

const paginationProp = computed(() => {
  const p = props.pagination
  if (!p || !p.total || p.total <= 10) return null
  return {
    ...p,
    defaultCurrent: Math.max(p.defaultCurrent || 1, 1),
    defaultPageSize: p.defaultPageSize || 10
  }
})

// 横向滚动宽度：列宽总和超容器时表头/内容必须整体横滚，
// 否则 table-layout: fixed 会把十几列压进可视宽度，列内文字竖排、固定列盖住内容
const scrollProp = computed(() => {
  const base: Record<string, any> = props.scroll ? { ...props.scroll } : {}
  if (base.x !== undefined) return base
  const sum = tableColumns.value.reduce((acc: number, col: any) => {
    const w = Number(col?.width) || 0
    const mw = Number(String(col?.minWidth ?? '').replace('px', '')) || 0
    return acc + Math.max(w, mw)
  }, 0)
  if (sum > 0) base.x = sum
  return Object.keys(base).length ? base : undefined
})

watch(
  () => props.listData,
  () => {
    dataLoading.value = false
  }
)

const sortChange = (val: any) => {
  sort.value = val
  emit('handleSortChange', val)
}

const onPageChange = (val: any) => {
  if (props.pagination) {
    // 同时同步受控（current/pageSize）与默认（defaultCurrent/defaultPageSize）两种写法
    props.pagination.defaultCurrent = val.current
    props.pagination.defaultPageSize = val.pageSize
    props.pagination.current = val.current
    props.pagination.pageSize = val.pageSize
  }
  emit('onPageChange', {
    defaultCurrent: val.current,
    defaultPageSize: val.pageSize
  })
}

const onSelectChange = (value: any, ctx: any) => {
  emit('selectChange', value, ctx)
}

const onFilterChange = (val: any) => {
  emit('filterChange', val)
}

// 外部传 loading 时以外部为准，否则组件在拿到数据后自动收起
const loadingProp = computed(() =>
  props.loading === undefined ? dataLoading.value : props.loading
)

defineExpose({ dataLoading })
</script>

<style lang="less" scoped>
.baseList {
  min-height: 300px;

  // 弹窗内的表格：不撑最小高度，高度随内容
  &.min-h-auto {
    min-height: auto;
  }

  // 行高：默认 48，需要 64 的页面传 row-height=64（不再用 !important 覆盖）
  &.row-h-48 :deep(.t-table td) {
    height: 48px;
  }

  &.row-h-64 :deep(.t-table td) {
    height: 64px;
  }
}

:deep(.t-table__filter-icon) {
  display: none;
}

// 分页右对齐 + 固定列右侧留白（全站统一）
:deep(.t-table__pagination) {
  justify-content: flex-end;
  padding-right: var(--space-main);
}

:deep(.t-table--column-fixed) {
  .t-table__header .t-table__cell--fixed-right {
    padding-right: var(--space-main);
    text-align: right;
  }

  .t-table__cell--fixed-right {
    text-align: right;
    // 操作列内容不折行：列宽偏窄时"查看"两个字曾被拆成上下两行
    white-space: nowrap;
  }
}
</style>
