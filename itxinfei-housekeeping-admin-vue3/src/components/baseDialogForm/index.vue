<!-- 弹窗表单容器：统一的弹窗外观、表单容器与底部按钮（见 DESIGN.md 第 5/9 节） -->
<template>
  <t-dialog
    v-model:visible="innerVisible"
    :header="title"
    :width="width"
    :footer="false"
    :on-close="handleClose"
    destroy-on-close
  >
    <template #body>
      <slot name="before" />
      <t-form
        ref="formRef"
        :data="innerData"
        :rules="rules"
        :label-width="labelWidth"
        :reset-type="resetType"
        @submit="handleSubmit"
      >
        <slot :form-data="innerData" />
        <div class="dialog-form__footer">
          <div class="bt bt-grey dialog-form__btn" @click="() => handleClose()">
            {{ cancelText }}
          </div>
          <button type="submit" class="bt dialog-form__btn">
            {{ submitText }}
          </button>
        </div>
      </t-form>
    </template>
  </t-dialog>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import type { FormProps, ValidateResultContext } from 'tdesign-vue-next'

interface Props {
  visible?: boolean
  title?: string
  width?: number | string
  labelWidth?: number | string
  data?: Record<string, any>
  rules?: FormProps['rules']
  resetType?: FormProps['resetType']
  cancelText?: string
  submitText?: string
  // 提交校验通过后是否自动关闭；异步接口校验成功后再关闭的场景传 false
  autoClose?: boolean
  // 是否深拷贝传入数据；含上传对象（File/组件实例）的表单传 false 直接用引用
  cloneData?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  visible: false,
  title: '',
  width: 628,
  labelWidth: 80,
  data: () => ({}),
  rules: () => ({}),
  resetType: 'empty',
  cancelText: '取消',
  submitText: '确定',
  autoClose: true,
  cloneData: true
})

const emit = defineEmits(['update:visible', 'close', 'submit'])

const formRef = ref()
const innerVisible = ref(false)
const innerData = ref<Record<string, any>>({})

const syncData = () => {
  innerData.value = props.cloneData
    ? JSON.parse(JSON.stringify(props.data ?? {}))
    : props.data
}

watch(
  () => props.visible,
  (val) => {
    innerVisible.value = val
    if (val) syncData()
  },
  { immediate: true }
)

watch(() => props.data, syncData, { deep: true })

const handleSubmit = (ctx: ValidateResultContext<Record<string, any>>) => {
  if (ctx.validateResult === true) {
    emit('submit', innerData.value)
    if (props.autoClose) handleClose()
  }
}

const handleClose = () => {
  formRef.value?.reset()
  innerVisible.value = false
  emit('update:visible', false)
  emit('close')
}

defineExpose({ reset: () => formRef.value?.reset(), close: handleClose })
</script>

<style lang="less" scoped>
.dialog-form__footer {
  display: flex;
  justify-content: flex-end;
  gap: var(--space-2);
  // 校验提示是绝对定位（贴在字段下方 20px 高），底栏只留 8px 会被提示压住按钮，
  // 这里留出整条提示位，出错时提示与按钮不重叠
  padding-top: var(--space-5);
}

.dialog-form__btn {
  display: inline-block;
  flex: none;
  width: 88px;
  height: var(--control-sm);
  line-height: var(--control-sm);
  text-align: center;
  border-radius: var(--radius-md);
}
</style>
