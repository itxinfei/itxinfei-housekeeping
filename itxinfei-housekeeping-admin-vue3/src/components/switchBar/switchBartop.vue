<!-- tab栏切换组件 -->
<template>
  <div class="headBox">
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
  () => props.currentId,
  (val) => {
    currentId.value = val
  }
)
</script>
<style lang="less" scoped>
.headBox {
  padding-bottom: 9.5px;
  border-bottom: 1px solid var(--line);
  .sw-box {
    font-weight: 400;
    font-size: var(--font-lg);
    color: var(--color-bk3);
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
      &::before {
        position: absolute;
        left: 50%;
        transform: translate(-50%);
        content: '';
        width: 100%;
        height: 2px;
        border-radius: var(--radius-sm);
        bottom: -10px;
        background: var(--color-main);
      }
    }
  }
}
.value {
  margin-left: var(--space-1);
}
</style>
