<template>
  <div class="noData">
    <img
      src="@/assets/default/zwnr@2x.png"
      :style="{
        width: props.photoWidth + 'px',
        height: props.photoHeight + 'px',
        marginTop: props.photoMt + 'px',
        marginBottom: props.photoMb + 'px'
      }"
      alt="暂无数据"
    />
    <p
      :style="{
        marginBottom: props.pMb + 'px'
      }"
    >
      {{ content }}
    </p>
  </div>
</template>
<script setup lang="ts">
const props = defineProps({
  // 是否显示
  photoWidth: {
    type: Number,
    default: 140
  },
  photoHeight: {
    type: Number,
    default: 128
  },
  photoMt: {
    type: Number,
    default: 24
  },
  photoMb: {
    type: Number,
    default: 12
  },
  pMb: {
    type: Number,
    default: 0
  },
  content: {
    type: String,
    default: '暂无数据'
  }
})
</script>
<style lang="less" scoped>
.noData {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: var(--space-5) 0;

  p {
    margin: 0;
    text-align: center;
    font-size: var(--font-base);
    color: var(--text-body);
  }
}
</style>
