<!-- 售后工单搜索表单区域 -->
<template>
  <div class="formBox bg-wt">
    <t-form ref="form" :data="formData" :label-width="70">
      <t-row>
        <t-col>
          <t-form-item label="工单状态：" name="status" :label-width="88">
            <t-select
              v-model="formData.status"
              class="form-item-content wt-160"
              :options="TICKET_STATUS"
              placeholder="请选择"
              clearable
            />
          </t-form-item>
        </t-col>
        <t-col>
          <t-form-item label="工单类型：" name="type" :label-width="88">
            <t-select
              v-model="formData.type"
              class="form-item-content wt-160"
              :options="TICKET_TYPE"
              placeholder="请选择"
              clearable
            />
          </t-form-item>
        </t-col>
        <t-col>
          <t-form-item label="城市编码：" name="cityCode" :label-width="88">
            <t-input
              v-model="formData.cityCode"
              class="form-item-content wt-160"
              type="search"
              placeholder="请输入"
              clearable
            />
          </t-form-item>
        </t-col>
        <t-col>
          <t-form-item label="仅看超首响：" name="overdueOnly" :label-width="98">
            <t-switch v-model="formData.overdueOnly" />
          </t-form-item>
        </t-col>
        <t-col class="searchBtn">
          <button class="bt-grey wt-60" @click="handleReset()">重置</button>
          <button class="bt wt-60" @click="handleSearch()">搜索</button>
        </t-col>
      </t-row>
    </t-form>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { TICKET_STATUS, TICKET_TYPE } from '../constants'

const formData = ref({
  status: '',
  type: '',
  cityCode: '',
  overdueOnly: false
})
const searchForm = {
  status: '',
  type: '',
  cityCode: '',
  overdueOnly: false
}

const emit: Function = defineEmits(['handleSearch', 'handleReset'])

const handleReset = () => {
  formData.value = { ...searchForm }
  emit('handleSearch', formData.value)
}
const handleSearch = () => {
  emit('handleSearch', formData.value)
}
</script>

<style lang="less" scoped>
.wt-160 {
  width: 160px;
}
</style>
