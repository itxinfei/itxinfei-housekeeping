<!-- 列表页搜索区：统一外壳、栅格与按钮；字段用 schema，复杂字段用 field-<key> 插槽覆盖（见 DESIGN.md 第 9 节） -->
<template>
  <div class="formBox bg-wt">
    <t-form ref="formRef" :data="formData" :label-width="labelWidth">
      <t-row>
        <t-col
          v-for="(field, index) in fields"
          v-show="isFieldVisible(index)"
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
          <t-tooltip
            v-if="canFold"
            :content="expanded ? '收起筛选' : '更多筛选'"
            placement="top"
          >
            <button
              type="button"
              class="search-more"
              :aria-expanded="expanded"
              aria-label="更多筛选"
              @click="expanded = !expanded"
            >
              <t-icon :name="expanded ? 'chevron-up' : 'chevron-down'" size="16" />
            </button>
          </t-tooltip>
        </t-col>
      </t-row>
    </t-form>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'

export interface SearchField {
  key: string
  label: string
  type?: string
  inputType?: string
  placeholder?: string
  options?: any[]
  labelWidth?: string | number
}

interface Props {
  fields?: SearchField[]
  initial?: Record<string, any>
  labelWidth?: string | number
  // 父级带入的初值（如路由跳转携带的条件）
  inject?: Record<string, any>
  // 重置后是否立即触发搜索（少数页面只清空）
  searchOnReset?: boolean
  // 变化即重置（用于跟随父级切换 tab 等场景）
  resetToken?: any
  // 是否允许折叠：默认允许（字段超过 4 个才出现「更多筛选」开关）；
  // 个别页面希望一次看全所有字段时传 false
  foldable?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  fields: () => [],
  initial: () => ({}),
  labelWidth: 70,
  inject: () => ({}),
  searchOnReset: true,
  foldable: true
})

const emit = defineEmits(['search', 'reset'])

const formRef = ref()
const formData = ref<Record<string, any>>({})

// 折叠规则：前 4 个字段常显，第 5 个起收进「更多筛选」；
// 隐藏用 v-show 而不是 v-if，避免收起后丢字段值/校验状态
const KEEP_VISIBLE = 4
const expanded = ref(false)
const canFold = computed(
  () => props.foldable && props.fields.length > KEEP_VISIBLE
)
const isFieldVisible = (index: number) =>
  !canFold.value || expanded.value || index < KEEP_VISIBLE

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

defineExpose({ formData, resetData, expanded })
</script>

<style lang="less" scoped>
.formBox {
  // 列宽必须等分：只写 max-width 时 t-col 是 flex: 0 1 auto，宽度由内容撑，
  // 于是「输入框 172 / 下拉 196 / 日期 389」三种宽度混排，上下行对不齐
  :deep(.t-row > .t-col) {
    flex: 0 0 33.3333%;
    width: 33.3333%;
    max-width: 33.3333%;
    padding: 0 var(--space-2);
    box-sizing: border-box;
  }

  :deep(.form-item-content) {
    width: 100%;
  }

  :deep(.t-row > .t-col .t-date-range-picker) {
    width: 100%;
  }

  :deep(.t-row > .t-col .t-form-item) {
    margin-bottom: 0;
  }

  // 按钮列要用到 flex 与 gap：单写 .searchBtn（0,2,1）压不过列级规则给 t-col 的 display: block，
  // 用「行 + 列 + 按钮类」把权重抬到 0,4,0，按钮间距（--space-2）才真正生效
  :deep(.t-row > .t-col.searchBtn) {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    gap: var(--space-2);
    margin-left: auto;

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

    // 「更多筛选」是纯图标开关：不占一列文字宽度，就贴在搜索按钮右侧
    button.search-more {
      width: var(--control-sm);
      min-width: var(--control-sm);
      padding: 0;
      border: 1px solid transparent;
      background: transparent;
      color: var(--text-body);
      transition: var(--transition-interactive);

      &:hover {
        background: var(--fill-hover);
        color: var(--brand);
      }

      &:focus-visible {
        outline: 2px solid var(--brand);
        outline-offset: 2px;
      }

      &[aria-expanded='true'] {
        background: var(--brand-tint);
        color: var(--brand);
      }
    }
  }
}

@media screen and (max-width: 1200px) {
  .formBox :deep(.t-row > .t-col) {
    flex: 0 0 50%;
    width: 50%;
    max-width: 50%;
  }
}

@media screen and (max-width: 560px) {
  .formBox :deep(.t-row > .t-col) {
    flex: 0 0 100%;
    width: 100%;
    max-width: 100%;
  }
}
</style>
