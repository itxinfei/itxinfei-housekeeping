<template>
  <view class="page">
    <view class="brand">
      <image class="logo" src="/static/logo.png" mode="aspectFit" />
      <view class="title">心飞维修</view>
      <view class="subtitle">让每一次上门维修都值得托付</view>
    </view>

    <view class="action">
      <button class="primary-btn" :disabled="submitting" @click="onLogin">
        {{ submitting ? '登录中…' : '微信一键登录' }}
      </button>
      <view class="tips">登录即代表同意《用户服务协议》与《隐私政策》</view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue';
import { loginForCommonUser } from '../api/user.js';
import { setToken } from '@/utils/request.js';

// 开发环境（H5/浏览器）拿不到微信 code，后端 dev/test profile 会识别该约定值
const DEV_WX_CODE = '__DEV_WX_CODE__';

const submitting = ref(false);

async function onLogin() {
  if (submitting.value) return;
  let code = DEV_WX_CODE;

  // #ifdef MP-WEINXIN
  code = await new Promise((resolve) => {
    uni.login({
      provider: 'weixin',
      success: (res) => resolve(res.code),
      fail: () => {
        uni.showToast({ title: '微信授权失败，请重试', icon: 'none' });
        resolve('');
      }
    });
  });
  if (!code) return;
  // #endif

  submitting.value = true;
  try {
    const res = await loginForCommonUser(code);
    setToken(res?.data?.token || '');
    uni.reLaunch({ url: '/pages/index/index' });
  } catch (e) {
    uni.showToast({ title: e?.msg || '登录失败，请稍后重试', icon: 'none' });
  } finally {
    submitting.value = false;
  }
}
</script>

<style lang="scss" src="./index.scss"></style>
