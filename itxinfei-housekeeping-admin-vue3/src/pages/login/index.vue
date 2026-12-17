<template>
  <div class="login-page">
    <!-- 左侧：品牌形象 -->
    <aside class="brand-showcase">
      <div class="showcase-inner">
        <h2>让上门维修经营更清晰</h2>
        <p>派单 · 订单 · 结算 · 评价一体化管理</p>
      </div>
    </aside>
    <!-- 右侧：表单 -->
    <section class="login-panel">
      <div class="brand">
        <img
          src="@/assets/logo-xinfei-horizontal.png"
          alt="心飞维修"
          class="logo"
        />
      </div>
      <div class="form-area">
        <h1 class="title">欢迎回来</h1>
        <p class="subtitle">登录心飞维修运营后台</p>
        <login v-if="type === 'login'" />
        <p class="legal">
          仅用于教学演示，为保障个人信息安全，请勿向平台录入手机号、身份证号等敏感信息。
        </p>
      </div>
      <footer class="copyright">
        Copyright © 2026 心飞维修 ITXINFEI. All Rights Reserved.
      </footer>
    </section>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import Login from './components/Login.vue'

const type = ref('login')
</script>

<style lang="less" scoped>
@import './index.less';
</style>
