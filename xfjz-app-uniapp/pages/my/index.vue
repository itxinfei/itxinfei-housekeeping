<!-- 我的页面 -->
<template>
  <view>
    <view class="navFrame">
      <!-- 我的基本信息 -->
      <BaseInfo :baseData="baseData"></BaseInfo>
      <!-- end -->
      <!-- 我的评价详情 -->
      <Evaluate :baseData="baseData"></Evaluate>
      <!-- end -->
      <!-- 我的评价 -->
      <HistoryScope></HistoryScope>
      <!-- end -->
      <!-- 注销冷静期提示（CU-AUTH-002） -->
      <view class="cancelBanner" v-if="cancelStatus.status === 0">
        <text class="cancelBannerText"
          >账号注销冷静期中，{{ remainDays }} 天后正式注销；期间可撤销并继续使用</text
        >
      </view>
      <!-- end -->
    </view>
    <!-- 退出按钮 -->
    <view class="footBtn myFootBtn">
      <view class="btnBox">
        <button class="btn-default" @click="handleOut">退出登录</button>
        <button class="btn-cancel" v-if="cancelStatus.status !== 0" @click="handleCancel">
          注销账号
        </button>
        <button class="btn-cancel" v-else @click="handleRevoke">撤销注销</button>
      </view>
    </view>
    <!-- end -->
    <!-- footer -->
    <UniFooter :pagePath="'pages/my/index'"></UniFooter>
    <!-- end -->
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useStore } from 'vuex';
// 时间处理
import {
  getUserInfo,
  logout,
  cancelAccount,
  getCancelStatus,
  revokeCancel
} from '@/pages/api/user.js';
// 导入组件
// 底部导航
import UniFooter from '@/components/uni-footer/index.vue';
// 基本信息
import BaseInfo from './commponents/BaseInfo.vue';
// 我的评价、排班时间
import Evaluate from './commponents/Evaluate.vue';
// 历史取派、作业范围
import HistoryScope from './commponents/HistoryScope.vue';
// ------定义变量------
const store = useStore(); //vuex获取储存数据
const baseData = ref(uni.getStorageSync('userInfo')); //获取登录时保存的用户信息
// 注销申请状态（CU-AUTH-002）
const cancelStatus = ref({ status: null, executeTime: '' });
// 冷静期剩余天数
const remainDays = computed(() => {
  if (!cancelStatus.value.executeTime) return 0;
  const diff = new Date(cancelStatus.value.executeTime).getTime() - Date.now();
  return Math.max(1, Math.ceil(diff / (24 * 60 * 60 * 1000)));
});

onMounted(() => {
  // 获取用户信息
  getUser();
  // 获取注销申请状态
  getCancelApplyStatus();
});
// 获取用户信息
const getUser = async () => {
  await getUserInfo().then((res) => {
    if (res.code === 200) {
      baseData.value = res.data;
      uni.setStorageSync('userInfo', res.data);
    }
  });
};
// 查询注销申请状态
const getCancelApplyStatus = async () => {
  try {
    const res = await getCancelStatus();
    if (res.code === 200 && res.data) {
      cancelStatus.value = res.data;
    }
  } catch (err) {
    // 查询失败不影响页面使用
  }
};
// 退出（服务端同步失效 token，失败不阻塞本地退出）
const handleOut = () => {
  Promise.resolve(logout()).catch(() => {});
  // 移除指定 token
  uni.removeStorageSync('token');
  // 清理本地数据缓存
  // 移出当前的tab触发事件index值，再次登录后底部菜单会默认选中首页
  store.commit('setFootStatus', 0);
  uni.redirectTo({
    url: '/pages/login/user',
  });
};
// 申请注销账号：二次确认 + 告知冷静期规则
const handleCancel = () => {
  uni.showModal({
    title: '注销账号',
    content:
      '提交后进入 30 天冷静期，期间可撤销并正常使用；到期后账号将被注销且无法恢复。请先确认无进行中订单、无未使用优惠券。',
    confirmText: '确认注销',
    confirmColor: '#D93026',
    success: (modal) => {
      if (!modal.confirm) return;
      cancelAccount()
        .then((res) => {
          if (res.code === 200) {
            uni.showToast({ title: '已进入注销冷静期', icon: 'none' });
            uni.removeStorageSync('token');
            store.commit('setFootStatus', 0);
            uni.redirectTo({ url: '/pages/login/user' });
          }
        })
        .catch((err) => {
          uni.showToast({ title: err?.msg || '操作失败，请稍后重试', icon: 'none' });
        });
    },
  });
};
// 撤销注销
const handleRevoke = () => {
  uni.showModal({
    title: '撤销注销',
    content: '撤销后账号将恢复正常使用，确定撤销吗？',
    success: (modal) => {
      if (!modal.confirm) return;
      revokeCancel()
        .then((res) => {
          if (res.code === 200) {
            uni.showToast({ title: '已撤销注销', icon: 'none' });
            getCancelApplyStatus();
          }
        })
        .catch((err) => {
          uni.showToast({ title: err?.msg || '操作失败，请稍后重试', icon: 'none' });
        });
    },
  });
};
</script>
<style src="./index.scss" lang="scss" scoped></style>
