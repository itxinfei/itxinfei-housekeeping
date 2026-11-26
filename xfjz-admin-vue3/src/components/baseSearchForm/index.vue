<!-- 列表页搜索区：统一外壳、栅格与按钮；字段用 schema，复杂字段用 field-<key> 插槽覆盖（见 DESIGN.md 第 9 节） -->
<template>
  <div class="formBox bg-wt">
    <t-form ref="formRef" :data="formData" :label-width="labelWidth">
      <t-row>
        <t-col
          v-for="field in fields"
          :key="field.key"
          :class="{ 'col-wide': field.type === 'date-range' }"
        >
          <t-form-item
            :label="field.label"
            :name="field.key"
            :label-width="field.labelWidth"
          >
            <slot
              :name="`field-${field.key}`"
              :form-data="formData"
              :field="field"
            >
              <t-input
                v-if="field.type === 'input'"
                v-model="formData[field.key]"
                class="form-item-content"
                :type="field.inputType || 'text'"
                :placeholder="field.placeholder || '请输入'"
                clearable
              />
              <t-select
                v-else-if="field.type === 'select'"
                v-model="formData[field.key]"
                class="form-item-content"
                :options="field.options"
                :placeholder="field.placeholder || '请选择'"
                clearable
              />
              <t-date-range-picker
                v-else-if="field.type === 'date-range'"
                v-model="formData[field.key]"
                :placeholder="field.placeholder || '日期'"
                :presets="presets"
                clearable
              />
              <t-switch
                v-else-if="field.type === 'switch'"
                v-model="formData[field.key]"
              />
              <t-radio-group
                v-else-if="field.type === 'radio'"
                v-model="formData[field.key]"
              >
                <t-radio
                  v-for="opt in field.options"
                  :key="opt.value"
                  :value="opt.value"
                >
                  {{ opt.label }}
                </t-radio>
              </t-radio-group>
            </slot>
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
import { ref, watch } from 'vue'

interface SearchField {
  key: string
  label: string
  type?: 'input' | 'select' | 'date-range' | 'switch' | 'radio'
  inputType?: string
  placeholder?: string
  options?: any[]
  labelWidth?: number
}

interface Props {
  fields?: SearchField[]
  initial?: Record<string, any>
  labelWidth?: number
  // 父级带入的初值（如路由跳转携带的条件）
  inject?: Record<string, any>
  // 重置后是否立即触发搜索（少数页面只清空）
  searchOnReset?: boolean
  // 变化即重置（用于跟随父级切换 tab 等场景）
  resetToken?: any
}

const props = withDefaults(defineProps<Props>(), {
  fields: () => [],
  initial: () => ({}),
  labelWidth: 70,
  inject: () => ({}),
  searchOnReset: true
})

const emit = defineEmits(['search', 'reset'])

const formRef = ref()
const formData = ref<Record<string, any>>({})

const resetData = () => {
  formData.value = JSON.parse(
    JSON.stringify({ ...props.initial, ...props.inject })
  )
}

resetData()
watch(() => props.inject, resetData, { deep: true })
watch(() => props.resetToken, resetData)

const handleReset = () => {
  formRef.value?.reset()
  resetData()
  emit('reset', formData.value)
  if (props.searchOnReset) {
    emit('search', formData.value)
  }
}

const handleSearch = () => {
  emit('search', formData.value)
}

// 时间范围快捷选项
const presets = ref({
  近一周: [new Date(Date.now() - 7 * 24 * 60 * 60 * 1000), new Date()],
  近三天: [new Date(Date.now() - 3 * 24 * 60 * 60 * 1000), new Date()],
  近一天: [new Date(Date.now() - 24 * 60 * 60 * 1000), new Date()]
})

defineExpose({ formData, resetData })
</script>

<style lang="less" scoped>
.formBox {
  :deep(.t-row > .t-col) {
    max-width: 33.333%;
    padding: 0 var(--space-2);
    box-sizing: border-box;
  }

  :deep(.form-item-content) {
    width: 100%;
  }
  // 日期区间控件自带两个日期输入，列宽不足时占位文字被截成"2026-05-2…"，
  // 给它撑满整列宽度
  :deep(.t-row > .t-col.col-wide .t-date-range-picker) {
    width: 100%;
  }

  // 按钮列要用到 flex 与 gap：单写 .searchBtn（0,2,1）压不过列级规则给 t-col 的 display: block，
  // 用「行 + 列 + 按钮类」把权重抬到 0,4,0，按钮间距（--space-2）才真正生效
  :deep(.t-row > .t-col.searchBtn) {
    display: flex;
    align-items: center;
    justify-content: flex-start;
    gap: var(--space-2);

    button {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      width: auto;
      min-width: 80px;
      height: var(--control-sm);
      margin: 0;
      padding: 0 var(--space-4);
      border-radius: var(--radius-md);
    }
  }
}

@media screen and (max-width: 900px) {
  .formBox :deep(.t-row > .t-col) {
    max-width: 50%;
  }

  // 窄屏下日期区间独占一行，两个日期输入才放得下
  .formBox :deep(.t-row > .t-col.col-wide) {
    max-width: 100%;
  }
}

@media screen and (max-width: 560px) {
  .formBox :deep(.t-row > .t-col) {
    max-width: 100%;
  }
}
</style>
