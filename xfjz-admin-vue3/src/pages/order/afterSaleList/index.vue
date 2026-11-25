<!-- 售后工单池 -->
<template>
  <div class="base-up-wapper bgTable min-h">
    <searchFormBox
      :init-search="initSearch"
      @handleSearch="handleSearch"
      @handleReset="handleReset"
    ></searchFormBox>
    <tableList
      :list-data="listData"
      :pagination="pagination"
      @fetchData="fetchData"
      @onPageChange="onPageChange"
      @handleSortChange="handleSortChange"
      @handleClickDetail="handleClickDetail"
    ></tableList>
    <detailDialog
      :visible="detailDialogVisible"
      :title="title"
      :data="DialogFormData"
      @handleClose="handleClose"
      @fetchData="fetchData"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import { getAfterSaleTicketList } from '@/api/afterSale'
import tableList from './components/TableList.vue'
import searchFormBox from './components/SearchForm.vue'
import detailDialog from './components/detailDialog.vue'

const detailDialogVisible = ref(false)
const listData = ref([])
const dataLoading = ref(false)
const DialogFormData = ref({})
const title = ref('售后工单详情')
const initSearch = ref()

const pagination = ref({
  defaultPageSize: 10,
  total: 0,
  defaultCurrent: 1
})

const requestData = ref({
  status: undefined,
  type: undefined,
  cityCode: '',
  overdueOnly: false,
  pageNo: 1,
  pageSize: 10
})
const resetRequestData = ref({
  status: undefined,
  type: undefined,
  cityCode: '',
  overdueOnly: false,
  pageNo: 1,
  pageSize: 10
})

onMounted(() => {
  fetchData(requestData.value)
})

const handleSearch = (val) => {
  requestData.value.status = val.status === '' ? undefined : val.status
  requestData.value.type = val.type === '' ? undefined : val.type
  requestData.value.cityCode = val.cityCode
  requestData.value.overdueOnly = val.overdueOnly
  pagination.value.defaultCurrent = 1
  fetchData(requestData.value)
}

const handleReset = () => {
  requestData.value = JSON.parse(JSON.stringify(resetRequestData.value))
  pagination.value.defaultCurrent = 1
  fetchData(requestData.value)
}

const fetchData = async (val) => {
  dataLoading.value = true
  await getAfterSaleTicketList(val)
    .then((res) => {
      if (res.code === 200) {
        listData.value = res.data.list
        pagination.value.total = Number(res.data.total)
      } else {
        MessagePlugin.error(res.msg || res.data?.msg || '查询失败')
      }
    })
    .catch((err) => {
      console.error(err)
      MessagePlugin.error('查询失败')
    })
    .finally(() => {
      dataLoading.value = false
    })
}

const handleClose = () => {
  detailDialogVisible.value = false
}

const handleSortChange = (val) => {
  fetchData(requestData.value)
}

const onPageChange = (val) => {
  requestData.value.pageNo = val.defaultCurrent
  requestData.value.pageSize = val.defaultPageSize
  fetchData(requestData.value)
}

const handleClickDetail = (row) => {
  DialogFormData.value = row
  title.value = '售后工单详情'
  detailDialogVisible.value = true
}
</script>

<style lang="less" scoped>
.min-h {
  min-height: 720px !important;
}
</style>
