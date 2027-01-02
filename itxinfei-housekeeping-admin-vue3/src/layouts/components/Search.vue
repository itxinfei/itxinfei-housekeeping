<!-- 全局搜索 -->
<template>
  <div v-if="layout === 'side'" class="header-menu-search">
    <t-input
      :class="['header-search', { 'hover-active': isSearchFocus }]"
      placeholder="请输入搜索内容"
      @blur="changeSearchFocus(false)"
      @focus="changeSearchFocus(true)"
    >
      <template #prefix-icon>
        <t-icon class="icon" name="search" size="16" />
      </template>
    </t-input>
  </div>

  <div v-else class="header-menu-search-left">
    <t-button
      :class="{ 'search-icon-hide': isSearchFocus }"
      theme="default"
      shape="square"
      variant="text"
      @click="changeSearchFocus(true)"
    >
      <t-icon name="search" />
    </t-button>
    <t-input
      v-model="searchData"
      :class="['header-search', { 'width-zero': !isSearchFocus }]"
      placeholder="输入要搜索内容"
      :autofocus="isSearchFocus"
      @blur="changeSearchFocus(false)"
    >
      <template #prefix-icon>
        <t-icon name="search" size="16" />
      </template>
    </t-input>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

defineProps({
  layout: String
})

const isSearchFocus = ref(false)
const searchData = ref('')
const changeSearchFocus = (value: boolean) => {
  if (!value) {
    searchData.value = ''
  }
  isSearchFocus.value = value
}
</script>
<style lang="less" scoped>
.header-menu-search {
  display: flex;
  margin-left: var(--space-4);
  .hover-active {
    .t-input__inner {
      transition: background var(--duration-fast) var(--ease-smooth-out);
      background: var(--td-bg-color-secondarycontainer);
    }
    .t-icon {
      transition: color var(--duration-fast) var(--ease-out);
      color: var(--td-brand-color);
    }
  }

  .t-icon {
    font-size: var(--font-xl);
    color: var(--td-text-color-primary);
  }
  .header-search {
    :deep(.t-input) {
      border: none;
      outline: none;
      box-shadow: none;
      transition: background @anim-duration-base linear;
      .t-input__inner {
        transition: background @anim-duration-base linear;
      }
      .t-input__inner {
        background: none;
      }
      &:hover {
        background: var(--td-bg-color-secondarycontainer);
        .t-input__inner {
          background: var(--td-bg-color-secondarycontainer);
        }
      }
    }
  }
}

.t-button {
  margin: 0 var(--space-2);
  transition: opacity @anim-duration-base @anim-time-fn-easing;

  .t-icon {
    font-size: var(--font-xl);
    &.general {
      margin-right: var(--space-4);
    }
  }
}
.search-icon-hide {
  opacity: 0;
}
.header-menu-search-left {
  display: flex;
  align-items: center;

  .header-search {
    width: 200px;
    transition: width @anim-duration-base @anim-time-fn-easing;
    :deep(.t-input) {
      border: 0;
      &:focus {
        box-shadow: none;
      }
    }
    &.width-zero {
      width: 0;
      opacity: 0;
    }
  }
}
</style>
