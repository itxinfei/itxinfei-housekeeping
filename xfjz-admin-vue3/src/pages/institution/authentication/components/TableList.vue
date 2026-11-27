<!-- 企业审核表格（复用 baseTableList；通过/驳回与证件列保留在此） -->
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
      <div v-if="row.serveItemIcon" class="headPortrait">
        <img
          :src="row.serveItemIcon"
          alt=""
          class="tdesign-demo-image-viewer__ui-image--img"
        />
      </div>
      <div v-else>-</div>
    </template>
    <template #businessLicense="{ row }">
      <div v-if="row.businessLicense" class="headPortrait">
        <t-image-viewer :images="[row.businessLicense]">
          <template #trigger="{ open }">
            <div class="tdesign-demo-image-viewer__ui-image">
              <img
                alt="test"
                :src="row.businessLicense"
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
    <template #rejectReason="{ row, rowIndex }">
      <div class="description" :class="rowIndex < 3 ? 'shortDescription' : ''">
        <span>{{ row.rejectReason ? row.rejectReason : '-' }}</span>
        <span
          v-if="row.rejectReason.length > 36 && row.rejectReason.length <= 200"
          class="hover"
          >{{ row.rejectReason }}</span
        >
      </div>
    </template>
    <template #phoneNumber="{ row }">
      <div class="phoneNumber">
        <span>
          {{ row.phoneNumber.toString().substring(0, 3) }}
          ****
          {{ row.phoneNumber.toString().substring(7, 4) }}
        </span>
      </div>
    </template>
    <template #updateTime="{ row }">
      <div class="updateTime">
        <span>{{ row.updateTime ? row.updateTime : '-' }}</span>
      </div>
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

// tab 0：企业列表；tab 1：申请记录（虚拟滚动 + 固定高度）
const isApplyTab = computed(() => props.isActive === 1)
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
