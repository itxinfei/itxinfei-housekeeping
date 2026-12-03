<!-- 历史订单备注弹窗（复用 baseDialogForm） -->
<template>
  <base-dialog-form
    :visible="visible"
    :title="title"
    :label-width="80"
    :data="formData"
    :rules="rules"
    @close="onClickCloseBtn"
    @submit="onSubmit"
  >
    <template #default="{ formData: fd }">
      <t-form-item :label="label" name="description">
        <t-textarea
          v-model="fd.description"
          class="wt-400"
          placeholder="请输入至少5个字符"
          :maxlength="100"
        />
      </t-form-item>
    </template>
  </base-dialog-form>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import { validateText } from '@/utils/validate'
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
    default: '退款原因：'
  },
  title: {
    type: String,
    default: '新建产品'
  }
})
const emit: Function = defineEmits(['handleClose', 'fetchData'])
// 表单数据
const formData = ref({
  phoneNumber: '',
  serviceCallNumber: '',
  name: '',
  description: ''
})
// 提交表单（校验已由弹窗容器完成）
const onSubmit = () => {
  MessagePlugin.success('提交成功')
}
// 关闭弹窗
const onClickCloseBtn = () => {
  emit('handleClose')
}
// 表单校验
const rules = {
  description: [
    {
      required: true,
      message: '请输入产品描述',
      type: 'error' as const,
      trigger: 'blur' as const
    },
    {
      validator: validateText,
      message: '请输入至少5个字符,至多50个字符',
      type: 'error' as const,
      trigger: 'change' as const
    },
    {
      validator: validateText,
      message: '请输入至少5个字符,至多50个字符',
      type: 'error' as const,
      trigger: 'blur' as const
    }
  ]
}
</script>
