<!-- tab栏切换组件 -->
<template>
  <div class="sw-box">
    <span
      v-for="(item, index) in data"
      :key="index"
      :class="{ title: true, line: currentId == item.id }"
      @click="changeId(item.id)"
      >{{ item.name
      }}<span v-if="item.value" class="value">{{ item.value }}</span></span
    >
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import Type from './type'

// 父组件传值
const props = defineProps({
  data: {
    type: Array as () => Type[],
    default: () => []
  },
  currentId: {
    type: Number,
    default: 0
  }
})
// 触发父组件事件
const emit: Function = defineEmits(['changeId'])
// 当前选中id
const currentId = ref(props.currentId ? props.currentId : props.data[0].id)
// 点击切换
const changeId = (id: any) => {
  currentId.value = id
  emit('changeId', id)
}
watch(
  () => props,
  (val) => {
    currentId.value = val
  }
)
</script>
<style lang="less" scoped>
// tab栏
.sw-box {
  font-weight: 400;
  font-size: var(--font-lg);
  color: var(--color-bk3);
  background-color: var(--fill-hover);
  height: 38px;
  display: flex;
  align-items: center;
  min-width: 300px;
  border-radius: var(--radius-xs);
  padding-left: var(--space-1);
  padding-right: var(--space-1);
  .title {
    transition: var(--transition-interactive);
    margin-right: 40px;
    position: relative;
    cursor: pointer;
    width: 98px;
    margin-right: 0;
    color: var(--text-caption);
    font-size: var(--font-base);
    // 左右居中
    display: flex;
    align-items: center;
    justify-content: center;
    &:hover {
      color: var(--color-main);
    }
  }
  .line {
    height: 28px;
    line-height: 28px;
    background: var(--color-white);
    box-shadow: 0 1px 4px 0 rgba(0, 0, 0, 0.06);
    border-radius: var(--radius-xs);
    font-weight: 500;
    color: var(--color-bk2);
  }
}
.value {
  margin-left: var(--space-1);
}
</style>
