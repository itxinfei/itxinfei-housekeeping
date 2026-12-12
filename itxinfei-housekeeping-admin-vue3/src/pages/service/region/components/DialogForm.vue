<!-- 新增编辑区域弹窗（复用 baseDialogForm） -->
<template>
  <base-dialog-form
    :visible="visible"
    :title="title"
    :data="formData"
    :rules="rules"
    submit-text="保存"
    :auto-close="false"
    @close="onClickCloseBtn"
    @submit="onSubmit"
  >
    <template #default="{ formData: fd }">
      <t-form-item label="地区选择：" name="cityCode">
        <t-cascader
          v-model="fd.cityCode"
          class="form-item-content wt-400 field-min-w"
          placeholder="请选择"
          :disabled="edit"
          clearable
          :options="options"
          @change="(value, context) => onChangeCity(value, context, fd)"
        />
      </t-form-item>
      <t-form-item label="区域负责人：" name="managerName">
        <t-input
          v-model="fd.managerName"
          class="wt-400"
          placeholder="请输入"
          clearable
        />
      </t-form-item>
      <t-form-item label="手机号码：" name="managerPhone">
        <t-input
          v-model="fd.managerPhone"
          class="wt-400"
          placeholder="请输入"
          clearable
        />
      </t-form-item>
    </template>
  </base-dialog-form>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { validateText10, validatePhone } from '@/utils/validate'
import BaseDialogForm from '@/components/baseDialogForm/index.vue'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  formData: {
    type: Object,
    default: () => {
      return {}
    }
  },
  edit: {
    type: Boolean,
    default: false
  },
  title: {
    type: String,
    default: '新建产品'
  },
  cityList: {
    type: Array,
    default: () => {
      return []
    }
  }
})
const emit: Function = defineEmits(['handleClose', 'confirmEdit'])
const options = computed(() => props.cityList)
// 提交表单（校验已由弹窗容器完成，接口成功后由父组件调用 onClickCloseBtn 关闭）
const onSubmit = (data: Record<string, any>) => {
  emit('confirmEdit', data)
}
// 关闭弹窗（父组件把 visible 置 false 后，弹窗容器同步关闭）
const onClickCloseBtn = () => {
  emit('handleClose')
}
// 地区选择
const onChangeCity = (value: any, context: any, fd: Record<string, any>) => {
  fd.cityCode = value
  fd.name = context?.node?.label
}
// 表单校验
const rules = {
  cityCode: [
    {
      required: true,
      message: '请选择区域',
      type: 'error' as const,
      trigger: 'change' as const
    }
  ],
  managerPhone: [
    {
      required: true,
      message: '请输入手机号',
      type: 'error' as const,
      trigger: 'blur' as const
    },
    {
      validator: validatePhone,
      message: '请输入正确格式的手机号',
      type: 'error' as const,
      trigger: 'change' as const
    },
    {
      validator: validatePhone,
      message: '请输入正确格式的手机号',
      type: 'error' as const,
      trigger: 'blur' as const
    }
  ],
  managerName: [
    {
      required: true,
      message: '请输入姓名',
      type: 'error' as const,
      trigger: 'blur' as const
    },
    {
      validator: validateText10,
      message: '请输入至少2个字符,至多10个字符',
      type: 'error' as const,
      trigger: 'blur' as const
    }
  ]
}
// 暴露给父级的方法
defineExpose({
  onClickCloseBtn
})
</script>
