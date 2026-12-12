<!-- 设置服务 -->
<template>
  <div class="bg-wt contentBox">
    <div class="bodybox bgTable">
      <div class="topBox">
        <div class="cityBox">
          区域名称：<span>{{ regionData.name }}</span>
        </div>
        <div class="batchBox">
          <div
            class="bt newButton"
            :class="{ 'btn-disabled': selectedRows.length === 0 }"
            @click="handleBatchSale(2)"
          >
            批量上架
          </div>
          <div
            class="bt newButton"
            :class="{ 'btn-disabled': selectedRows.length === 0 }"
            @click="handleBatchSale(1)"
          >
            批量下架
          </div>
          <div class="bt newButton" @click="handleBuild">添加服务</div>
        </div>
      </div>
      <!-- 服务列表 -->
      <regionTableList
        :list-data="listData"
        :pagination="pagination"
        :is-active="isActive"
        @handleClickSetHot="handleClickSetHot"
        @handleBuild="handleBuild"
        @handleClickDelete="handleClickDelete"
        @fetchData="fetchData"
        @onPageChange="onPageChange"
        @handleClickConfirm="handleClickConfirm"
        @handleEditPrice="handleEditPrice"
        @selectChange="onSelectChange"
      ></regionTableList>
      <!-- end -->
      <!-- 新增服务弹窗 -->
      <addServiceDialog
        ref="addService"
        :visible="visible"
        :list-data="listData"
        :service-type-data="serviceTypeData"
        :service-item-data="serviceItemData"
        @handleClose="handleClose"
        @handleSubmit="handleSubmit"
        @handleServiceTypeChange="handleServiceTypeChange"
      ></addServiceDialog>
      <!-- end -->
      <!-- 删除弹窗 -->
      <Delete
        :dialog-delete-visible="dialogDeleteVisible"
        :delete-text="deleteText"
        @handle-delete="handleDelete"
        @handle-close="handleClose"
      ></Delete>
      <!-- end -->
      <!-- 设置热门 -->
      <Confirm
        :title="confirmTitle"
        :dialog-confirm-visible="dialogConfirmVisible"
        :confirm-text="confirmText"
        @handle-confirm="handleConfirm"
        @handle-close="handleClose"
      ></Confirm>
      <!-- end -->
    </div>
  </div>
</template>
<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import { useRoute } from 'vue-router'
import {
  regionById,
  serviceList,
  serviceTypeSimpleList,
  serviceItemList,
  serviceAdd,
  serviceEdit,
  serviceOnHot,
  serviceOffHot,
  serviceDelete,
  serviceActiveStatus,
  serviceInactiveStatus,
  serviceBatchSale
} from '@/api/service'
import regionTableList from './components/regionTableList.vue' // 服务列表
import addServiceDialog from './components/addServiceDialog.vue'
import Delete from '@/components/Delete/index.vue' // 删除弹层
import Confirm from '@/components/Confirm/index.vue' // 确认弹层

const dialogDeleteVisible = ref(false) // 控制删除弹层显示隐藏
const dialogConfirmVisible = ref(false) // 控制确认弹层显示隐藏
const deleteText = ref('此操作将永久删除这条信息，是否继续？') // 删除的内容
const confirmText = ref('此操作将永久下架这条信息，是否继续？') // 确认的内容
const confirmTitle = ref('确认设为热门') // 确认弹窗标题
const listData = ref([]) // 列表数据
const hotId = ref('') // 设为热门的id
const flag = ref(0) // 是否是热门
const deleteId = ref('') // 删除的id
const selectedRows = ref<any[]>([]) // 批量操作选中行
const batchSaleStatus = ref(0) // 批量操作目标状态：1 下架，2 上架
const addService = ref(null) // 新增服务弹窗
const route = useRoute()
const { id, isActive } = route.params
const visible = ref(false) // 新增服务弹窗
const editStatus = ref(0) // 判断是设置热门还是启用和禁用
const requestData = ref({
  isAsc1: 'false',
  isAsc2: '',
  orderBy1: 'updateTime',
  orderBy2: '',
  pageNo: 1,
  pageSize: 10,
  regionId: id
})
// 当前区域城市的数据
const regionData = ref({
  name: ''
})
// 请求服务项数据的参数
const serviceItemRequestData = ref({
  isAsc1: 'true',
  isAsc2: 'false',
  orderBy1: 'sortNum',
  orderBy2: 'updateTime',
  pageNo: 1,
  pageSize: 1000,
  name: '',
  serveTypeId: '',
  activeStatus: '2'
})
// 用于新建框的服务类型数据
const serviceTypeData = ref([])
// 用于新建框的服务项数据
const serviceItemData = ref([])
const pagination = ref({
  defaultPageSize: 8,
  total: 0,
  defaultCurrent: 1 // 默认当前页
}) // 分页

// 获取接口数据
const fetchData = async (val) => {
  await serviceList(val)
    .then((res) => {
      if (res.code === 200) {
        listData.value = res.data.list
        pagination.value.total = Number(res.data.total)
      } else {
        MessagePlugin.error(res.msg)
      }
    })
    .catch((err) => {
      console.error(err)
      MessagePlugin.error('操作失败')
    })
}
// 获取城市数据
const fetchRegionData = async () => {
  await regionById(id)
    .then((res) => {
      if (res.code === 200) {
        regionData.value = res.data
      } else {
        MessagePlugin.error(res.msg)
      }
    })
    .catch((err) => {
      console.error(err)
      MessagePlugin.error('操作失败')
    })
}
// 获取服务类型数据
const fetchServiceTypeData = async () => {
  await serviceTypeSimpleList()
    .then((res) => {
      if (res.code === 200) {
        serviceTypeData.value = res.data
        serviceItemRequestData.value.serveTypeId = res.data[0].id
        fetchServiceItemData()
      } else {
        MessagePlugin.error(res.msg)
      }
    })
    .catch((err) => {
      console.error(err)
      MessagePlugin.error('操作失败')
    })
}
// 切换服务类型
const handleServiceTypeChange = (val) => {
  serviceItemRequestData.value.serveTypeId = val
  fetchServiceItemData()
}
// 关闭弹窗
const handleClose = () => {
  visible.value = false
  dialogDeleteVisible.value = false
  dialogConfirmVisible.value = false
  serviceItemRequestData.value.serveTypeId = serviceTypeData.value[0].id
}
// 添加服务
const handleBuild = () => {
  fetchServiceItemData()
  visible.value = true
}
// 设为热门
const handleClickSetHot = (val) => {
  hotId.value = val.id
  editStatus.value = 2
  if (val.isHot === 0) {
    flag.value = 1
    handleConfirm()
  } else {
    flag.value = 0
    confirmTitle.value = '确认取消热门'
    confirmText.value = '是否确认取消该热门服务？'
    dialogConfirmVisible.value = true
  }
}
// 点击删除
const handleClickDelete = (val) => {
  deleteId.value = val.id
  dialogDeleteVisible.value = true
}
// 确认设为/取消热门
const handleConfirm = async () => {
  if (editStatus.value === 2) {
    if (flag.value === 1) {
      await serviceOnHot(hotId.value)
        .then((res) => {
          if (res.data.code === 200) {
            MessagePlugin.success('操作成功')
            fetchData(requestData.value)
          } else {
            MessagePlugin.error(res.data.msg)
          }
        })
        .catch((err) => {
          console.error(err)
          MessagePlugin.error('操作失败')
        })
    } else {
      await serviceOffHot(hotId.value)
        .then((res) => {
          if (res.data.code === 200) {
            MessagePlugin.success('操作成功')
            fetchData(requestData.value)
          } else {
            MessagePlugin.error(res.data.msg)
          }
        })
        .catch((err) => {
          console.error(err)
          MessagePlugin.error('操作失败')
        })
    }
  } else if (editStatus.value === 1) {
    await serviceActiveStatus(hotId.value)
      .then((res) => {
        if (res.data.code === 200) {
          MessagePlugin.success('操作成功')
          fetchData(requestData.value)
        } else {
          MessagePlugin.error(res.data.msg)
        }
      })
      .catch((err) => {
        console.error(err)
        MessagePlugin.error('操作失败')
      })
  } else {
    await serviceInactiveStatus(hotId.value)
      .then((res) => {
        if (res.data.code === 200) {
          MessagePlugin.success('操作成功')
          fetchData(requestData.value)
        } else {
          MessagePlugin.error(res.data.msg)
        }
      })
      .catch((err) => {
        console.error(err)
        MessagePlugin.error('操作失败')
      })
  }
  if (editStatus.value === 3 || editStatus.value === 4) {
    const ids = selectedRows.value.map((r) => r.id)
    await serviceBatchSale({ ids, saleStatus: batchSaleStatus.value })
      .then((res) => {
        const code = res.data?.code ?? res.code
        if (code === 200) {
          const fail = res.data?.failList || []
          if (fail.length === 0) {
            MessagePlugin.success('操作成功')
          } else {
            MessagePlugin.warning(
              `完成，${fail.length} 条未成功：${fail[0].reason}`
            )
          }
          fetchData(requestData.value)
        } else {
          MessagePlugin.error(res.data?.msg || res.msg || '操作失败')
        }
      })
      .catch((err) => {
        console.error(err)
        MessagePlugin.error('操作失败')
      })
  }
  dialogConfirmVisible.value = false
  // fetchData(requestData.value)
}
// 确认删除
const handleDelete = async () => {
  await serviceDelete(deleteId.value)
    .then((res) => {
      if (res.code === 200) {
        MessagePlugin.success('删除成功')
        fetchData(requestData.value)
      } else {
        MessagePlugin.error(res.msg)
      }
    })
    .catch((err) => {
      console.error(err)
      MessagePlugin.error('操作失败')
    })
  dialogDeleteVisible.value = false
}
// 点击启用/禁用
const handleClickConfirm = (val, flag) => {
  if (flag !== 2) {
    editStatus.value = 1
    confirmTitle.value = '确认上架'
    confirmText.value = '是否确认上架该服务？'
    hotId.value = val.id
    dialogConfirmVisible.value = true
  } else {
    editStatus.value = 0
    confirmTitle.value = '确认下架'
    confirmText.value = '是否确认下架该服务？'
    hotId.value = val.id
    dialogConfirmVisible.value = true
  }
}
// 表格选中行变化
const onSelectChange = (rows: any[]) => {
  selectedRows.value = rows || []
}
// 批量上下架入口
const handleBatchSale = (status: number) => {
  if (selectedRows.value.length === 0) {
    MessagePlugin.warning('请先勾选要操作的服务')
    return
  }
  batchSaleStatus.value = status
  editStatus.value = status === 2 ? 3 : 4
  confirmTitle.value = status === 2 ? '确认批量上架' : '确认批量下架'
  confirmText.value = `是否确认对选中的 ${
    selectedRows.value.length
  } 条服务执行${status === 2 ? '上架' : '下架'}？`
  dialogConfirmVisible.value = true
}
// 获取服务项数据
const fetchServiceItemData = async () => {
  await serviceItemList(serviceItemRequestData.value)
    .then((res) => {
      if (res.code === 200) {
        serviceItemData.value = []
        serviceItemData.value = res.data.list
      } else {
        MessagePlugin.error(res.msg)
      }
    })
    .catch((err) => {
      console.error(err)
      MessagePlugin.error('操作失败')
    })
}
// 编辑价格
const handleEditPrice = async (val) => {
  const price = val.price < 0.01 ? 0.01 : val.price
  const data = {
    id: val.id,
    price
  }
  await serviceEdit(data)
    .then((res) => {
      if (res.data.code === 200) {
        MessagePlugin.success('修改成功')
        fetchData(requestData.value)
      } else {
        MessagePlugin.error(res.data.msg)
      }
      fetchData(requestData.value)
    })
    .catch((err) => {
      console.error(err)
      MessagePlugin.error('操作失败')
    })
}
// 新增内容提交
const handleSubmit = async (val) => {
  const data = []
  val.forEach((item) => {
    data.push({
      regionId: id,
      serveItemId: item.id,
      price: item.referencePrice
    })
  })
  await serviceAdd(data)
    .then((res) => {
      if (res.code === 200) {
        MessagePlugin.success('添加成功')
        visible.value = false
        fetchData(requestData.value)
        addService.value.onClickCloseBtn()
      } else {
        MessagePlugin.error(res.msg)
      }
      visible.value = false
    })
    .catch((err) => {
      console.error(err)
      MessagePlugin.error('操作失败')
    })
}
// 点击翻页
const onPageChange = (val) => {
  requestData.value.pageNo = val.defaultCurrent
  requestData.value.pageSize = val.defaultPageSize
  fetchData(requestData.value)
}
// 生命周期
onMounted(() => {
  fetchRegionData() // 获取城市数据
  fetchServiceTypeData() // 获取服务类型数据
  // 获取服务项数据
  fetchData(requestData.value) // 获取接口数据
})
// 监听route.query的变化
watch(
  () => route.query,
  () => {
    fetchRegionData() // 获取城市数据
    fetchServiceTypeData() // 获取服务类型数据
    // 获取服务项数据
    fetchData(requestData.value) // 获取接口数据
  }
)
</script>

<style lang="less" scoped>
.contentBox {
  padding: var(--space-5) var(--space-5) var(--space-5);
  min-height: 674px;
  .bodybox {
    .topBox {
      display: flex;
      justify-content: space-between;
      align-items: center;
      .batchBox {
        display: flex;
        gap: var(--space-3);
      }
      .btn-disabled {
        opacity: 0.5;
        pointer-events: none;
      }
      .cityBox {
        color: var(--color-bk3);
        span {
          color: var(--color-bk1);
          margin-left: 6px;
        }
      }
      .newButton {
        width: 88px;
      }
    }
    .regionService {
      margin-top: 26px;
    }
    // 顶部已有 topBox 留白，子表不再叠加列表页默认上内边距
    .baseList {
      padding-top: 0;
    }
  }
}
:deep(.t-input.t-is-error) {
  margin-top: 6px;
}
:deep(.t-table td .t-input__tips) {
  margin-bottom: 6px;
}
</style>
