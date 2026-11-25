<!-- 评价列表表格（复用 baseTableList；emoji 渲染与审核状态保留在此） -->
<template>
  <base-table-list
    :columns="COLUMNS"
    :list-data="listData"
    :pagination="pagination"
    :loading="props.dataLoading"
    :selected-row-keys="selectedRowKeys"
    :column-controller="columnController"
    sort-by="serviceCallNumber"
    @handle-sort-change="onFilterChange"
    @filter-change="onFilterChange"
    @on-page-change="(v) => emit('handlePageChange', v)"
    @select-change="rehandleSelectChange"
  >
    <!-- 评价昵称 -->
    <template #name="{ row }">
      <div class="name">
        <span>{{ row.evaluatorInfo?.nickName || '-' }}</span>
      </div>
    </template>
    <!-- 评价内容 -->
    <template #content="{ row }">
      <div class="description">
        <span v-html="handleEmoji(row.content)"></span>
        <span
          v-if="row.content && row.content.length > 36"
          class="hover"
          v-html="handleEmoji(row.content)"
        ></span>
      </div>
    </template>
    <!-- 评价对象 -->
    <template #targetName="{ row }">
      <div class="name">
        <a class="font-bt" @click="handleClickObject(row)">{{ row.targetName }}</a>
      </div>
    </template>
    <!-- 评价图片 -->
    <template #picture="{ row }">
      <div class="name">
        <div v-if="row.pictureArray && row.pictureArray.length > 0">
          <t-image-viewer :images="row.pictureArray">
            <template #trigger="{ open }">
              <div class="tdesign-demo-image-viewer__ui-image">
                <img
                  alt=""
                  :src="row.pictureArray[0]"
                  class="tdesign-demo-image-viewer__ui-image--img"
                />
                <div
                  class="tdesign-demo-image-viewer__ui-image--hover"
                  @click="open"
                ></div>
              </div>
            </template>
          </t-image-viewer>
        </div>
      </div>
    </template>
    <!-- 评分 -->
    <template #score_array="{ row }">
      <div v-if="row.totalScore" class="name">{{ row.totalScore }}分</div>
    </template>
    <!-- 审核状态 -->
    <template #auditStatus="{ row }">
      <t-tag :theme="auditTheme(row.auditStatus)" variant="light">
        {{ auditLabel(row.auditStatus) }}
      </t-tag>
    </template>
    <!-- 操作列 -->
    <template #op="{ row }">
      <template v-if="row.auditStatus === 0">
        <a class="font-bt" @click="handleAudit(row, 1)">通过</a>
        <a class="btn-dl line btn-split-right text-forbidden" @click="handleAudit(row, 2)"
          >驳回</a
        >
      </template>
      <a class="font-bt" @click="handleSetupContract(row)">回复</a>
      <a class="btn-dl line btn-split-right text-forbidden" @click="handleClickDelete(row)"
        >删除</a
      >
      <a class="font-bt" @click="handleClickDetail(row)">详情</a>
    </template>
  </base-table-list>
</template>

<script lang="ts">
export default {
  name: 'ListBase'
}
</script>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { COLUMNS } from '../constants'
import { ImgList } from '@/utils/emoji/index'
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
  replyType: {
    type: String,
    default: '0'
  },
  dataLoading: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits([
  'fetchData',
  'handleSetupContract',
  'handleBuild',
  'handleClickDelete',
  'getActiveId',
  'handleClickSetTop',
  'handlePageChange',
  'handleAudit'
])

const router = useRouter()
const selectedRowKeys = ref<number[]>([])
// 列设置按钮保持隐藏（与原页一致）
const columnController = { hideTriggerButton: true }

// emoji：把 [表情] 文本替换成图片
const handleEmoji = (content?: string) => {
  if (!content) return content
  let newContent = content
  const regex = /\[([\u4e00-\u9fa5]+)\]/g
  const match = newContent.match(regex)
  if (match) {
    match.forEach((item) => {
      const hit = ImgList.find((item1) => item1.id === item)
      if (hit) {
        newContent = newContent.replace(
          item,
          `<img data-v-1fd959d1="" width="20" height="20" src="${hit.src}" alt="" class="emoji-icon" style="vertical-align: text-top;">`
        )
      }
    })
  }
  return newContent
}

// 排序 / 筛选都重新拉数据，保持原页行为
const onFilterChange = (val: any) => {
  emit('fetchData', val)
}

const rehandleSelectChange = (val: number[]) => {
  selectedRowKeys.value = val
  emit('getActiveId', val)
}

const handleClickDetail = (val: any) => {
  router.push(`order/detail/${val.id}/${props.replyType}`)
}

const handleClickObject = (val: any) => {
  router.push(`order/objectDetail/${val.targetId}/${props.replyType}`)
  localStorage.setItem('objectDetailTitle', val.targetName)
}

const handleSetupContract = (val: any) => {
  emit('handleSetupContract', val)
}

const handleClickDelete = (row: any) => {
  emit('handleClickDelete', row)
}

// 审核状态文案与配色（0 待审，1 通过，2 驳回）
const auditLabel = (status: number) => {
  if (status === 1) return '已通过'
  if (status === 2) return '已驳回'
  return '待审核'
}
const auditTheme = (status: number) => {
  if (status === 1) return 'success'
  if (status === 2) return 'danger'
  return 'warning'
}

const handleAudit = (row: any, status: number) => {
  emit('handleAudit', row, status)
}
</script>

<style lang="less" scoped src="../../index.less"></style>
<style lang="less" scoped>
.baseList {
  :deep(.t-table td) {
    height: 64px !important;
  }
}
</style>
