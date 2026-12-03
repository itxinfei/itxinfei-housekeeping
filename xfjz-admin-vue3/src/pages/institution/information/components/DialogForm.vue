<!-- 冻结原因弹窗（复用 baseDialogForm） -->
<template>
  <base-dialog-form
    :visible="visible"
    :title="title"
    :label-width="80"
    :data="formData"
    :rules="rules"
    :auto-close="false"
    @close="onClickCloseBtn"
    @submit="onSubmit"
  >
    <template #before>
      <div class="dialog-tips">
        <t-icon name="info-circle" />
        <span
          >账号冻结后将无法进行登录、分账、接单等操作，冻结前请先确认是否有未完成订单。</span
        >
      </div>
    </template>
    <template #default="{ formData: fd }">
      <t-form-item label="冻结原因：" name="accountLockReason">
        <t-textarea
          v-model="fd.accountLockReason"
          class="wt-400 h-100"
          placeholder="请输入"
          :maxlength="140"
        />
      </t-form-item>
    </template>
  </base-dialog-form>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { validateText140 } from '@/utils/validate'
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
  title: {
    type: String,
    default: '新建产品'
  }
})
const emit: Function = defineEmits(['handleClose', 'fetchData', 'handleSubmit'])
// 表单数据
const formData = ref({
  accountLockReason: ''
})
// 提交表单（接口成功后再由父组件调用 onClickCloseBtn 关闭）
const onSubmit = (data: Record<string, any>) => {
  emit('handleSubmit', data)
}
// 关闭弹窗（父组件把 visible 置 false 后，弹窗容器同步关闭）
const onClickCloseBtn = () => {
  emit('handleClose')
}
// 表单校验
const rules = {
  accountLockReason: [
    {
      required: true,
      message: '请输入详细原因',
      type: 'error' as const,
      trigger: 'blur' as const
    },
    {
      validator: validateText140,
      message: '请输入至少5个字符,至多140个字符',
      type: 'error' as const,
      trigger: 'change' as const
    },
    {
      validator: validateText140,
      message: '请输入至少5个字符,至多140个字符',
      type: 'error' as const,
      trigger: 'blur' as const
    }
  ]
}
defineExpose({
  onClickCloseBtn
})
</script>
<style lang="less" scoped>
.h-100 {
  :deep(.t-textarea__inner) {
    height: 100px;
  }
}
</style>
