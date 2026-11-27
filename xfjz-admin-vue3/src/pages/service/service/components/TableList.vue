<!-- 服务项列表表格（复用 baseTableList；新建按钮与操作列保留在此） -->
<template>
  <base-table-list
    min-height="720px"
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
          :src="row.serveTypeIcon || row.serveItemIcon"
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
    <template #description="{ row, rowIndex }">
      <div class="description" :class="rowIndex < 3 ? 'shortDescription' : ''">
        <span>{{ row.description }}</span>
        <span
          v-if="
            (row.description || '').length > 36 &&
            (row.description || '').length <= 200
          "
          class="hover"
          >{{ row.description }}</span
        >
      </div>
    </template>
    <template #op="{ row }">
      <a
        :class="row.activeStatus !== 0 ? 'text-forbidden btn-dl' : 'btn-dl'"
        @click="emit('handleClickDelete', row)"
        >删除</a
      >
      <a
        :class="row.activeStatus === 2 ? 'text-forbidden font-bt' : 'font-bt'"
        @click="handleClickEdit(row)"
        >编辑</a
      >
      <a
        class="font-bt"
        @click="emit('handleSetupContract', row, row.activeStatus)"
        >{{ row.activeStatus !== 2 ? '启用' : '禁用' }}</a
      >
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
  'handleSetupContract',
  'handleBuild',
  'handleClickDelete',
  'handleSortChange',
  'onPageChange'
])

const router = useRouter()

const handleClickEdit = (val: any) => {
  router.push(`/service/ServiceList/editService/${val.id}`)
}
</script>

<style lang="less" scoped src="../../index.less"></style>
<style lang="less" scoped>
.headPortrait {
  display: flex;
  align-items: center;
}
</style>
