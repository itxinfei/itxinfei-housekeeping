<!-- 驳回原因弹窗（复用 baseDialogForm） -->
<template>
  <base-dialog-form
    :visible="visible"
    :title="title"
    :label-width="70"
    :data="formData"
    :rules="rules"
    @close="onClickCloseBtn"
    @submit="onSubmit"
  >
    <template #default="{ formData: fd }">
      <t-form-item :label="label" name="selectId">
        <t-select
          v-model="fd.selectId"
          placeholder="请选择"
          :options="REJECT_REASON"
          :scroll="{ type: 'virtual' }"
          class="wt-400"
          :popup-props="{ bufferSize: '100' }"
          @change="(e) => onChange(e, fd)"
        />
      </t-form-item>
    </template>
  </base-dialog-form>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { REJECT_REASON } from '@/constants'
import BaseDialogForm from '@/components/baseDialogForm/index.vue'

defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  data: {
    type: Object,
    default: () => {
      return {}
    }
  },
  label: {
    type: String,
    default: '驳回原因：'
  },
  title: {
    type: String,
    default: '新建产品'
  },
  typeSelect: {
    type: Array,
    default: () => {
      return []
    }
  }
})
const emit: Function = defineEmits([
  'handleClose',
  'fetchData',
  'handleConfirmCancel',
  'handleSubmit'
])
// 表单数据
const formData = ref({
  selectName: null,
  selectId: null
})
// 提交表单（校验已由弹窗容器完成）
const onSubmit = (data: Record<string, any>) => {
  emit('handleSubmit', data)
}
// 关闭弹窗
const onClickCloseBtn = () => {
  emit('handleClose')
}
const onChange = (e: any, fd: Record<string, any>) => {
  fd.selectName = REJECT_REASON.find((item) => item.value === e)?.label
}
// 表单校验
const rules = {
  selectId: [
    {
      required: true,
      message: '请选择驳回原因',
      trigger: 'change' as const
    }
  ]
}
defineExpose({
  onClickCloseBtn
})
</script>
