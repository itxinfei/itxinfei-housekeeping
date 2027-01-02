<!-- tab栏切换组件 -->
<template>
  <div class="headBox">
    <div class="sw-box">
      <span class="sw-underline" :class="{ 'is-ready': ready }" />
      <span
        v-for="(item, index) in data"
        :key="index"
        ref="itemRefs"
        :class="{ title: true, line: activeIndex === index }"
        @click="changeId(item.id)"
        >{{ item.name
        }}<span v-if="item.value" class="value">{{ item.value }}</span></span
      >
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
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
  () => props.currentId,
  (val) => {
    currentId.value = val
  }
)

// 下划线单独一层，按选中项实测位置滑过去；它跟着宽度走，所以 tab 文案长短不一也不会偏
const itemRefs = ref<HTMLElement[]>([])
const ready = ref(false)
const underlineLeft = ref('0px')
const underlineWidth = ref('0px')
const activeIndex = computed(() => {
  const i = props.data.findIndex((item: Type) => item.id === currentId.value)
  return i < 0 ? 0 : i
})
const syncUnderline = async () => {
  await nextTick()
  const el = itemRefs.value?.[activeIndex.value]
  if (!el) return
  underlineLeft.value = `${el.offsetLeft + el.offsetWidth / 2}px`
  underlineWidth.value = `${el.offsetWidth}px`
  ready.value = true
}
onMounted(() => {
  syncUnderline()
  window.addEventListener('resize', syncUnderline)
})
onBeforeUnmount(() => window.removeEventListener('resize', syncUnderline))
watch(activeIndex, syncUnderline)
</script>
<style lang="less" scoped>
.headBox {
  padding-bottom: 9.5px;
  border-bottom: 1px solid var(--line);
  .sw-box {
    font-weight: 400;
    font-size: var(--font-lg);
    color: var(--color-bk3);
    position: relative;
    // 下划线：380ms 吸附位移（transitions.dev Magnetic slider 的时长与曲线）
    .sw-underline {
      position: absolute;
      left: v-bind(underlineLeft);
      width: v-bind(underlineWidth);
      bottom: -10px;
      height: 2px;
      border-radius: var(--radius-sm);
      background: var(--color-main);
      transform: translateX(-50%);
      transition: left var(--duration-snap) var(--ease-smooth-out),
        width var(--duration-snap) var(--ease-smooth-out);
      opacity: 0;
      pointer-events: none;
      &.is-ready {
        opacity: 1;
      }
    }
    .title {
      transition: var(--transition-interactive);
      color: var(--color-bk2);
      font-size: var(--font-base);
      padding-left: var(--space-4);
      padding-right: var(--space-4);
      display: inline-block;
      //  文字左右居中
      text-align: center;
      cursor: pointer;
      &:hover {
        color: var(--color-main);
      }
    }
    .line {
      color: var(--color-main);
      font-weight: 500;
      position: relative;
      cursor: pointer;
    }
  }
}
.value {
  margin-left: var(--space-1);
}
</style>
