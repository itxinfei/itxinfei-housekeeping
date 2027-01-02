<!-- tab栏切换组件 -->
<template>
  <div class="sw-box">
    <span class="sw-pill" />
    <span
      v-for="(item, index) in data"
      :key="index"
      :class="{ title: true, line: activeIndex === index }"
      @click="changeId(item.id)"
      >{{ item.name
      }}<span v-if="item.value" class="value">{{ item.value }}</span></span
    >
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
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

// 选中块是单独一层，靠 translate 滑过去，不再切换背景色（切换背景色是硬跳，没有"被吸住"的手感）
const activeIndex = computed(() => {
  const i = props.data.findIndex((item: Type) => item.id === currentId.value)
  return i < 0 ? 0 : i
})
const pillWidth = computed(() => `calc((100% - 2 * var(--space-1)) / ${props.data.length || 1})`)
const pillTransform = computed(() => `translateX(${activeIndex.value * 100}%)`)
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
  position: relative;

  // 选中块：380ms 吸附位移（transitions.dev Magnetic slider 的时长）
  .sw-pill {
    position: absolute;
    left: var(--space-1);
    top: var(--space-1);
    bottom: var(--space-1);
    width: v-bind(pillWidth);
    transform: v-bind(pillTransform);
    border-radius: var(--radius-xs);
    background: var(--color-white);
    box-shadow: var(--shadow-card);
    transition: transform var(--duration-snap) var(--ease-smooth-out),
      width var(--duration-snap) var(--ease-smooth-out);
    pointer-events: none;
  }

  .title {
    transition: var(--transition-interactive);
    flex: 1 1 0;
    position: relative;
    z-index: 1;
    cursor: pointer;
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
    font-weight: 500;
    color: var(--color-bk2);
  }
}
.value {
  margin-left: var(--space-1);
}
</style>
