<script setup>
// C 端根组件：只负责挂载全局样式，不放业务逻辑
import { onLaunch } from '@dcloudio/uni-app'

onLaunch(() => {
  // 预留：可在此做启动检查（登录态、版本更新）
})
</script>

<style lang="scss">
/* 每个页面公共 css：组件库主题 + 设计令牌（common.scss 为模板残留，已清理） */
@import '@/uni_modules/uni-scss/index.scss';
@import '@/styles/theme.scss';

page {
  background-color: var(--surface-page);
}
</style>
