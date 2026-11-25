<!-- 结算单表格组件 -->
<template>
  <div class="baseList bg-wt min-h">
    <div class="tableBoxs">
      <t-config-provider :global-config="globalLocale">
        <t-table
          :data="data"
          :columns="COLUMNS"
          :row-key="rowKey"
          vertical-align="middle"
          :hover="true"
          :pagination="pagination.total <= 10 || !pagination.total ? null : pagination"
          :selected-row-keys="selectedRowKeys"
          :disable-data-page="pagination.total <= 10"
          :loading="dataLoading"
          :sort="sort"
          show-size-changer
          :hide-sort-tips="true"
          :show-sort-column-bg-color="true"
          table-layout="fixed"
          table-content-width="100%"
          @page-change="onPageChange"
          @sort-change="sortChange"
        >
          <template #empty>
            <NoData></NoData>
          </template>
          <template #op="{ row }">
            <a class="font-bt" @click="handleClickDetail(row)">查看</a>
          </template>
        </t-table>
      </t-config-provider>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { CaretDownSmallIcon } from 'tdesign-icons-vue-next'
import { COLUMNS } from '../constants'
import NoData from '@/components/noData/index.vue'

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

const selectedRowKeys = ref([])
const tableColumns = ref([])
const rowKey = ref('id')
const sort = ref([{ sortBy: 'createTime' }])
const globalLocale = ref({
  table: {
    sortIcon: (h) => h && h(CaretDownSmallIcon)
  }
})
const data: any = ref([])
const pagination: any = ref({
  defaultPageSize: 10,
  total: 0,
  defaultCurrent: 1
})
const dataLoading = ref(true)

watch(props, () => {
  dataLoading.value = false
  tableColumns.value = COLUMNS
  data.value = props.listData
  pagination.value = props.pagination
})

const sortChange = (val) => {
  sort.value = val
  emit('handleSortChange', val)
}

const handleClickDetail = (row) => {
  emit('handleClickDetail', row)
}

const onPageChange = (val) => {
  pagination.value.defaultCurrent = val.current
  pagination.value.defaultPageSize = val.pageSize
  emit('onPageChange', {
    defaultCurrent: val.current,
    defaultPageSize: val.pageSize
  })
}
</script>

<style lang="less" scoped>
.baseList {
  :deep(.t-table td) {
    height: 64px !important;
  }
}
:deep(.t-table__filter-icon) {
  display: none;
}
.net-amount {
  font-weight: 600;
}
</style>
