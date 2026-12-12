<!-- 服务人员认证表格（复用 baseTableList；通过/驳回与证件列保留在此） -->
<template>
  <base-table-list
    :columns="tableColumns"
    :list-data="listData"
    :pagination="pagination"
    :max-height="maxHeight"
    :scroll="scroll"
    row-key="index"
    :multiple-sort="true"
    @handle-sort-change="(v) => emit('handleSortChange', v)"
    @on-page-change="(v) => emit('onPageChange', v)"
  >
    <template #Num="{ rowIndex }">
      <div class="index">
        <span>{{ rowIndex + 1 }}</span>
      </div>
    </template>
    <template #serveTypeIcon="{ row }">
      <div class="headPortrait">
        <img
          :src="row.serveItemIcon"
          alt=""
          class="tdesign-demo-image-viewer__ui-image--img"
        />
      </div>
    </template>
    <template #img="{ row }">
      <div v-if="row.img" class="headPortrait">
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
      <div v-else>-</div>
    </template>
    <template #frontImg="{ row }">
      <div v-if="row.frontImg" class="headPortrait">
        <t-image-viewer :images="[row.frontImg]">
          <template #trigger="{ open }">
            <div class="tdesign-demo-image-viewer__ui-image">
              <img
                alt="test"
                :src="row.frontImg"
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
      <div v-else>-</div>
    </template>
    <template #backImg="{ row }">
      <div v-if="row.backImg" class="headPortrait">
        <t-image-viewer :images="[row.backImg]">
          <template #trigger="{ open }">
            <div class="tdesign-demo-image-viewer__ui-image">
              <img
                alt="test"
                :src="row.backImg"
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
      <div v-else>-</div>
    </template>
    <template #certificationMaterial="{ row }">
      <div v-if="row.certificationMaterial" class="headPortrait">
        <t-image-viewer :images="[row.certificationMaterial]">
          <template #trigger="{ open }">
            <div class="tdesign-demo-image-viewer__ui-image">
              <img
                alt="test"
                :src="row.certificationMaterial"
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
      <div v-else>-</div>
    </template>
    <template #op="{ row }">
      <a
        class="font-bt"
        :class="row.certificationStatus !== 1 ? 'text-forbidden' : ''"
        @click="emit('handleReject', row)"
        >通过</a
      >
      <a
        class="font-bt"
        :class="row.certificationStatus !== 1 ? 'text-forbidden' : ''"
        @click="emit('handleClickFreeze', row)"
        >驳回</a
      >
    </template>
  </base-table-list>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { ZoomInIcon } from 'tdesign-icons-vue-next'
import { COLUMNS, APPLY_DATA } from '../constants'
import BaseTableList from '@/components/baseTableList/index.vue'

const props = defineProps({
  listData: {
    type: Object,
    default: () => ({})
  },
  pagination: {
    type: Object,
    default: () => ({})
  },
  isActive: {
    type: Number
  }
})

const emit = defineEmits([
  'fetchData',
  'handleSetupContract',
  'handleBuild',
  'handleClickFreeze',
  'handleSortChange',
  'onPageChange',
  'handleClickThaw',
  'handleApply',
  'handleReject'
])

// tab 0：认证列表；其余：申请记录（虚拟滚动 + 固定高度）
const isApplyTab = computed(() => props.isActive !== 0)
const tableColumns = computed(() => (isApplyTab.value ? APPLY_DATA : COLUMNS))
const maxHeight = computed(() => (isApplyTab.value ? '300' : undefined))
const scroll = computed(() =>
  isApplyTab.value
    ? {
        type: 'virtual',
        isFixedRowHeight: true,
        rowHeight: 64,
        bufferSize: 20,
        threshold: 5
      }
    : undefined
)
</script>

<style lang="less" scoped src="../../index.less"></style>
<style lang="less" scoped>
.headPortrait {
  display: flex;
  align-items: center;
}
</style>
