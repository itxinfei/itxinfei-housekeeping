<!-- 结算单搜索表单区域 -->
<template>
  <div class="formBox bg-wt">
    <t-form ref="form" :data="formData" :label-width="70">
      <t-row>
        <t-col>
          <t-form-item label="结算状态：" name="status" :label-width="96">
            <t-select
              v-model="formData.status"
              class="form-item-content wt-160"
              :options="SETTLE_STATUS"
              placeholder="请选择"
              clearable
            />
          </t-form-item>
        </t-col>
        <t-col>
          <t-form-item label="主体类型：" name="subjectType" :label-width="96">
            <t-select
              v-model="formData.subjectType"
              class="form-item-content wt-160"
              :options="SUBJECT_TYPE"
              placeholder="请选择"
              clearable
            />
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
import { SETTLE_STATUS, SUBJECT_TYPE } from '../constants'

const formData = ref({
  status: '',
  subjectType: ''
})
const searchForm = {
  status: '',
  subjectType: ''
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
