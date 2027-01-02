<!-- 边导航栏 -->
<template>
  <div :class="sideNavCls">
    <t-menu
      :class="menuCls"
      :theme="theme"
      :value="active"
      :collapsed="collapsed"
      :default-expanded="defaultExpanded"
      :width="menuWidth"
    >
      <template #logo>
        <span
          v-if="showLogo && setting.mode.value === 'light'"
          :class="`${prefix}-side-nav-logo-wrapper`"
          @click="goHome"
        >
          <img
            v-if="!collapsed"
            class="logofull"
            src="@/assets/logo-xinfei-horizontal.png"
          />
          <img
            v-if="collapsed"
            class="logo"
            src="@/assets/logo-xinfei-avatar.png"
          />
        </span>
        <span
          v-if="showLogo && setting.mode.value === 'black'"
          :class="`${prefix}-side-nav-logo-wrapper`"
          @click="goHome"
        >
          <img
            v-if="!collapsed"
            class="logofull"
            src="@/assets/logo-xinfei-horizontal-reverse.png"
          />
          <img
            v-if="collapsed"
            class="logo"
            src="@/assets/logo-xinfei-avatar.png"
          />
        </span>
      </template>
      <menu-content :nav-data="menu" />
      <template #operations>
        <log-info />
      </template>
    </t-menu>
    <div
      :class="`${prefix}-side-nav-placeholder${collapsed ? '-hidden' : ''}`"
    ></div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import type { PropType } from 'vue'
import { useRouter } from 'vue-router'
import union from 'lodash/union'
import { storeToRefs } from 'pinia'
import LogInfo from '../components/LogInfo.vue'

import { useSettingStore } from '@/store'
import { prefix } from '@/config/global'
import type { MenuRoute } from '@/types/interface'
import { getActive, getRoutesExpanded } from '@/router'

import MenuContent from './MenuContent.vue'

const MIN_POINT = 992 - 1 // 992px

const router = useRouter()
const settingStore = useSettingStore()
const setting = storeToRefs(settingStore)

const props = defineProps({
  menu: {
    type: Array as PropType<MenuRoute[]>,
    default: () => []
  },
  showLogo: {
    type: Boolean as PropType<boolean>,
    default: true
  },
  isFixed: {
    type: Boolean as PropType<boolean>,
    default: true
  },
  layout: {
    type: String as PropType<string>,
    default: ''
  },
  headerHeight: {
    type: String as PropType<string>,
    default: '64px'
  },
  theme: {
    type: String as PropType<string>,
    default: 'light'
  },
  isCompact: {
    type: Boolean as PropType<boolean>,
    default: false
  }
})
// collapsed是侧边栏是否收起
const collapsed = computed(() => useSettingStore().isSidebarCompact)
// t-menu 的 width prop 默认值是 "232px"，会写成内联样式盖掉外层 CSS：
// 布局占位 .t-layout__sider 只有 208px，导致菜单始终遮住内容左缘 24px。
// 这里显式传值——组件对字符串取值时会自动配折叠宽度 64px，无需自己切换。
const menuWidth = '208px'
// 是否选中
const active = computed(() => {
  // if (getActive() === '/reply/index') return
  return getActive()
})
// 展开的菜单
const defaultExpanded = computed(() => {
  // if (getActive() === '/reply/index') return
  const path = getActive()
  const parentPath = path.substring(0, path.lastIndexOf('/'))
  const expanded = getRoutesExpanded()
  return union(expanded, parentPath === '' ? [] : [parentPath])
})
// sideNavCls是计算侧边栏的样式
const sideNavCls = computed(() => {
  const { isCompact } = props
  return [
    `${prefix}-sidebar-layout`,
    {
      [`${prefix}-sidebar-compact`]: isCompact,
      modeStyle: setting.mode.value === 'black'
    }
  ]
})
// menuCls是计算侧边栏的样式
const menuCls = computed(() => {
  const { showLogo } = props
  return [
    `${prefix}-side-nav`,
    {
      [`${prefix}-side-nav-no-logo`]: !showLogo
    }
  ]
})
// autoCollapsed是自动收起
const autoCollapsed = () => {
  const isCompact = window.innerWidth <= MIN_POINT
  settingStore.updateConfig({
    isSidebarCompact: isCompact
  })
}

onMounted(() => {
  autoCollapsed()
  window.onresize = () => {
    autoCollapsed()
  }
})
// 返回首页
const goHome = () => {
  router.push('/dashboard/base')
}
</script>

<style lang="less" scoped>
:deep(.t-default-menu .t-menu__operations:not(:empty)) {
  padding: 0;
  border-top: 0;
}
:deep(.t-default-menu__inner .t-menu__logo:not(:empty)) {
  border-bottom: 0;
  // 品牌位顶部留白跟菜单同一条 16px 节奏，原来 32px 把菜单整体压低了
  margin-top: var(--space-4);
  height: auto;
}
// logo 要在侧栏正中：TDesign 对 .t-menu__logo > * 写了左边距（展开 32px、收起 16px），
// 叠加 40/140 宽的 logo 后整列偏右，这里用同层级的后代选择器盖掉，不用 !important
:deep(.t-menu__logo > .yldj-side-nav-logo-wrapper) {
  height: auto;
  margin: 0;
  width: 100%;
  display: flex;
  justify-content: center;
}
.logofull {
  width: 140px;
  height: 48px;
  object-fit: contain;
}
.logo {
  width: 36px;
  height: 36px;
  object-fit: contain;
}
.t-default-menu__inner .t-menu--scroll {
  padding-top: var(--space-5);
}
</style>
