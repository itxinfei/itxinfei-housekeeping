<!-- 服务类型（规则）表格（复用 baseTableList；新建按钮与操作列保留在此） -->
<template>
  <base-table-list
    :columns="COLUMNS"
    :list-data="listData"
    :pagination="pagination"
    row-key="index"
    sort-by="sortNum"
    :multiple-sort="true"
    @handle-sort-change="(v) => emit('handleSortChange', v)"
    @on-page-change="(v) => emit('onPageChange', v)"
  >
    <template #before>
      <div class="newBox">
        <button class="bt newBoxbutton" @click="emit('handleBuild')">
          新建
        </button>
      </div>
    </template>
    <template #serveTypeIcon="{ row }">
      <div class="headPortrait">
        <img
          :src="row.serveTypeIcon"
          alt=""
          class="tdesign-demo-image-viewer__ui-image--img"
        />
      </div>
    </template>
    <template #img="{ row }">
      <div class="headPortrait">
        <t-image-viewer :images="[row.img]">
          <template #trigger="{ open }">
            <div class="tdesign-demo-image-viewer__ui-image">
              <img
                alt="test"
                :src="row.img"
                class="tdesign-demo-image-viewer__ui-image--img"
              />
              <div
                class="tdesign-demo-image-viewer__ui-image--hover"
                @click="open"
              >
                <span><ZoomInIcon size="1.8em" /></span>
              </div>
            </div>
          </template>
        </t-image-viewer>
      </div>
    </template>
    <template #updateTime="{ row }">
      <div class="updateTime">
        <span>{{ row.updateTime }}</span>
      </div>
    </template>
    <template #op="{ row }">
      <a
        :class="row.activeStatus !== 0 ? 'text-forbidden btn-dl' : 'btn-dl'"
        @click="emit('handleClickDelete', row)"
        >删除</a
      >
      <a :class="'font-bt'" @click="handleViewServices(row)">查看服务项</a>
      <a
        class="font-bt"
        :class="row.activeStatus === 2 ? 'text-forbidden' : ''"
        @click="emit('handleEdit', row)"
        >编辑</a
      >
      <a class="font-bt" @click="emit('handleDisable', row)">{{
        row.activeStatus === 2 ? '禁用' : '启用'
      }}</a>
    </template>
  </base-table-list>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { ZoomInIcon } from 'tdesign-icons-vue-next'
import { COLUMNS } from '../constants'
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
  'fetchData',
  'handleEdit',
  'handleBuild',
  'handleClickDelete',
  'handleDisable',
  'onPageChange',
  'handleSortChange'
])

const router = useRouter()

const handleViewServices = (val: any) => {
  router.push({
    path: 'ServiceList',
    query: {
      id: val.id
    }
  })
}
</script>

<style lang="less" scoped src="../../index.less"></style>
<style lang="less" scoped>
.headPortrait {
  display: flex;
  align-items: center;
}
</style>
