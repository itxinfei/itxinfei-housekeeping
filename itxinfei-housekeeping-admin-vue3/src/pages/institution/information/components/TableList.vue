<!-- 企业列表表格（复用 baseTableList；列集随 tab 切换，图片列保留在此） -->
<template>
  <base-table-list
    :columns="tableColumns"
    :list-data="listData"
    :pagination="pagination"
    row-key="index"
    :multiple-sort="true"
    @on-page-change="(v) => emit('onPageChange', v)"
  >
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
    <template #certificationImgs="{ row }">
      <div v-if="row.certificationImgs?.length > 0" class="headPortrait">
        <t-image-viewer :images="row.certificationImgs">
          <template #trigger="{ open }">
            <div class="tdesign-demo-image-viewer__ui-image">
              <img
                alt="test"
                :src="row.certificationImgs[0]"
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
    <template #description="{ row, rowIndex }">
      <div class="description" :class="rowIndex < 3 ? 'shortDescription' : ''">
        <span>{{ row.description }}</span>
        <span
          v-if="row.description.length > 36 && row.description.length <= 200"
          class="hover"
          >{{ row.description }}</span
        >
      </div>
    </template>
    <template #serveBeforeImgs="{ row }">
      <div v-if="row.serveBeforeImgs?.length > 0" class="headPortrait">
        <t-image-viewer :images="row.serveBeforeImgs">
          <template #trigger="{ open }">
            <div class="tdesign-demo-image-viewer__ui-image">
              <img
                alt="test"
                :src="row.serveBeforeImgs[0]"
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
    <template #serveAfterImgs="{ row }">
      <div v-if="row.serveAfterImgs?.length > 0" class="headPortrait">
        <t-image-viewer :images="row.serveAfterImgs">
          <template #trigger="{ open }">
            <div class="tdesign-demo-image-viewer__ui-image">
              <img
                alt="test"
                :src="row.serveAfterImgs[0]"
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
      <a class="font-bt" @click="handleClickFreeze(row, row.status)">{{
        row.status === 0 ? '冻结' : '解冻'
      }}</a>
      <a
        :class="row.saleStatus === 2 ? 'text-forbidden font-bt' : 'font-bt'"
        @click="handleClickEdit(row)"
        >查看</a
      >
    </template>
    <template #institutionStaffName="{ row }">
      <div>{{ row.institutionStaffName }}</div>
      <div>{{ row.institutionStaffPhone }}</div>
    </template>
    <template #op2="{ row }">
      <a class="font-bt" @click="handleClickOrderDetail(row)">查看订单</a>
    </template>
  </base-table-list>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { ZoomInIcon } from 'tdesign-icons-vue-next'
import { COLUMNS, SERVE_DATA, SERVE_COLUMNS } from '../constants'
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
  'onPageChange',
  'handleClickThaw'
])

const router = useRouter()

const tableColumns = computed(() => {
  if (props.isActive === 3) return SERVE_DATA
  if (props.isActive === 4) return SERVE_COLUMNS
  return COLUMNS
})

const handleClickEdit = (val: any) => {
  router.push(`/institution/information/informationDetail/${val.id}`)
}

const handleClickFreeze = (row: any, flag: number) => {
  if (flag === 0) {
    emit('handleClickFreeze', row)
  } else {
    emit('handleClickThaw', row)
  }
}

const handleClickOrderDetail = (row: any) => {
  router.push(`/order/orderList/orderDetail/${row.id}`)
}
</script>

<style lang="less" scoped src="../../index.less"></style>
<style lang="less" scoped>
.headPortrait {
  display: flex;
  align-items: center;
}
</style>
