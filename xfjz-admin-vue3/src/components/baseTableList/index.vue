<!-- 列表表格：统一表格属性、分页、空态、排序图标；业务列渲染用同名插槽透传（见 DESIGN.md 第 9 节） -->
<template>
  <div
    class="baseList bg-wt"
    :class="[`row-h-${props.rowHeight}`]"
    :style="{
      minHeight: props.minHeight === 'auto' ? undefined : props.minHeight
    }"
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
          <template v-for="name in passThroughSlots" #[name]="scope">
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
  // 行高：默认 46，图文列较多的页面传 64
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
  rowHeight: 46,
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
  let arr: any[]
  if (Array.isArray(d)) {
    arr = d
  } else if (d && Array.isArray(d.list)) {
    arr = d.list
  } else if (d && Array.isArray(d.data)) {
    arr = d.data
  } else {
    arr = []
  }
  // 页面普遍用 row-key="index"，后端不返回 index 时每行 key 都是 undefined，
  // t-table 会按重复 key 处理，实测十行只渲染三行，这里补当页序号兜底
  if (props.rowKey !== 'index') return arr
  return arr.map((row, i) =>
    row && row.index === undefined ? { ...row, index: i } : row
  )
})

const sort = ref<any[] | undefined>(
  props.withSort
    ? [{ sortBy: props.sortBy, descending: props.sortDesc }]
    : undefined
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
    // 分页对象为父子共享 reactive 引用（父组件持有唯一实例），此处就地同步是本项目列表分页的统一设计，
    // 下方 emit('onPageChange') 同步给父组件做副作用；改动需连同全部调用方一起改，勿在此文件单独改。
    // eslint-disable-next-line vue/no-mutating-props -- 父子共享 reactive 分页对象，就地同步
    props.pagination.defaultCurrent = val.current
    // eslint-disable-next-line vue/no-mutating-props -- 父子共享 reactive 分页对象，就地同步
    props.pagination.defaultPageSize = val.pageSize
    // eslint-disable-next-line vue/no-mutating-props -- 父子共享 reactive 分页对象，就地同步
    props.pagination.current = val.current
    // eslint-disable-next-line vue/no-mutating-props -- 父子共享 reactive 分页对象，就地同步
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
  // 高度由 minHeight prop 驱动（默认 300px、列表页传 720px、弹窗传 auto），
  // 页面不要再用行内硬覆盖改这个值

  // 固定列在横滚边缘会溢出 2-3px，露出相邻列的状态色块；整块裁掉，避免卡片右边缘出现彩色碎条
  .tableBoxs {
    overflow: hidden;
  }

  // 行高：默认 46，需要 64 的页面传 row-height=64（不要行内硬覆盖）
  &.row-h-46 :deep(.t-table td) {
    height: var(--row-height);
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
  padding-right: var(--space-3);
}

:deep(.t-table) {
  // 图片/图标列：各页原来靠私有 less（如 .tdesign-demo-image-viewer__ui-image--img）定尺寸，
  // 组件化后 scoped 样式命中不到插槽内容，实测图标 0×0 不可见、破图 alt 文本还把行高撑到 50+
  img {
    width: 32px;
    height: 32px;
    object-fit: cover;
    display: block;
    overflow: hidden;
    border-radius: var(--radius-sm);
  }
}

:deep(.t-table--column-fixed) {
  .t-table__header .t-table__cell--fixed-right {
    padding-right: var(--space-3);
    text-align: right;
  }

  .t-table__cell--fixed-right {
    text-align: right;
    // 操作列内容不折行：列宽偏窄时"查看"两个字曾被拆成上下两行
    white-space: nowrap;

    // 操作列多个链接之间统一间距：各页原来靠私有 .btn-split-* 类补 padding，
    // 组件化之后 scoped 样式命中不到表格内部，实测间距为 0，三个操作挤成一团
    a + a {
      margin-left: var(--space-3);
    }
  }
}
</style>
