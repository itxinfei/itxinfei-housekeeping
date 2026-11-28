<template>
  <view class="page">
    <view v-if="loading" class="state-box">
      <text class="state-text">加载中…</text>
    </view>
    <view v-else-if="loadError" class="state-box">
      <text class="state-text">{{ loadError }}</text>
      <button class="ghost-btn state-btn" @click="init">重新加载</button>
    </view>

    <block v-else>
      <!-- 状态区 -->
      <view class="status-head" :class="statusClass(detail.ordersStatus)">
        <text class="status-main">{{ statusText(detail.ordersStatus) }}</text>
        <text class="status-sub">{{ statusSub }}</text>
      </view>

      <scroll-view scroll-y class="content">
        <!-- 服务卡 -->
        <view class="card serve-card">
          <image class="serve-img" :src="detail.serveItemImg || defaultImg" mode="aspectFill" />
          <view class="serve-info">
            <view class="serve-name">{{ detail.serveItemName || '服务' }}</view>
            <view class="serve-sub">{{ detail.serveTypeName }}</view>
            <view class="serve-price">
              ¥{{ money(detail.price) }}
              <text class="price-unit" v-if="unitLabel">/{{ unitLabel }}</text>
              <text class="price-num">× {{ detail.purNum || 1 }}</text>
            </view>
          </view>
        </view>

        <!-- 金额明细 -->
        <view class="card">
          <view class="row">
            <text class="label">原价小计</text>
            <text class="value">¥{{ money(detail.totalAmount) }}</text>
          </view>
          <view class="row" v-if="Number(detail.discountAmount) > 0">
            <text class="label">优惠减免</text>
            <text class="value save">-¥{{ money(detail.discountAmount) }}</text>
          </view>
          <view class="row" v-if="Number(detail.visitFee) > 0">
            <text class="label">上门费</text>
            <text class="value">¥{{ money(detail.visitFee) }}</text>
          </view>
          <view class="row total">
            <text class="label">实付</text>
            <text class="total-num">¥{{ money(detail.realPayAmount) }}</text>
          </view>
        </view>

        <!-- 服务信息 -->
        <view class="card">
          <view class="card-title">服务信息</view>
          <view class="row">
            <text class="label">服务地址</text>
            <text class="value addr">{{ detail.serveAddress || '--' }}</text>
          </view>
          <view class="row">
            <text class="label">联系人</text>
            <text class="value">{{ detail.contactsName }} {{ detail.contactsPhone }}</text>
          </view>
          <view class="row">
            <text class="label">预约时间</text>
            <text class="value">{{ formatTime(detail.serveStartTime) }}</text>
          </view>
          <view class="row" v-if="detail.serverName">
            <text class="label">服务人员</text>
            <text class="value">{{ detail.serverName }}</text>
          </view>
        </view>

        <!-- 订单信息 -->
        <view class="card">
          <view class="card-title">订单信息</view>
          <view class="row" v-if="detail.ordersCode">
            <text class="label">订单编号</text>
            <text class="value">{{ detail.ordersCode }}</text>
          </view>
          <view class="row">
            <text class="label">下单时间</text>
            <text class="value">{{ formatTime(detail.createTime) }}</text>
          </view>
          <view class="row" v-if="detail.paymentTimeout && Number(detail.ordersStatus) === 0">
            <text class="label">支付截止</text>
            <text class="value">{{ formatTime(detail.paymentTimeout) }}</text>
          </view>
          <view class="row" v-if="detail.cancelTime">
            <text class="label">取消时间</text>
            <text class="value">{{ formatTime(detail.cancelTime) }}</text>
          </view>
          <view class="row" v-if="detail.cancelReason">
            <text class="label">取消原因</text>
            <text class="value addr">{{ detail.cancelReason }}</text>
          </view>
        </view>
      </scroll-view>

      <!-- 待支付 / 待服务可取消；已完成与已关闭不展示操作 -->
      <view v-if="canCancel" class="footer-bar">
        <button class="ghost-btn footer-btn" :disabled="cancelling" @click="confirmCancel">
          {{ cancelling ? '提交中…' : '取消订单' }}
        </button>
      </view>
    </block>
  </view>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue';
import { onLoad } from '@dcloudio/uni-app';
import { getOrderDetail, cancelOrder } from '../api/user.js';

const UNIT_LABELS = { 1: '小时', 2: '天', 3: '次', 4: '台', 5: '个', 6: '㎡', 7: '米' };
const STATUS_TEXT = {
  0: '待支付',
  100: '派单中',
  200: '待服务',
  300: '服务中',
  500: '已完成',
  600: '已取消',
  700: '已关闭'
};
// 每个状态一句人话说明，避免只丢一个状态名给用户
const STATUS_SUB = {
  0: '请在支付截止前完成支付',
  100: '正在为您安排服务人员',
  200: '服务人员将按预约时间上门',
  300: '服务进行中，请保持电话畅通',
  500: '本次服务已完成，感谢使用',
  600: '订单已取消',
  700: '订单已关闭'
};

const defaultImg = '/static/default-serve.png';

const loading = ref(true);
const loadError = ref('');
const orderId = ref(null);
const cancelling = ref(false);
const detail = reactive({});

const unitLabel = computed(() => UNIT_LABELS[Number(detail.unit)] || '');
const statusSub = computed(() => STATUS_SUB[Number(detail.ordersStatus)] || '');
const canCancel = computed(() => [0, 200].includes(Number(detail.ordersStatus)));

onLoad((query) => {
  // 雪花 id 按字符串传递：JS Number 超过 2^53 会丢精度
  if (query && query.id != null && query.id !== '') {
    orderId.value = String(query.id);
  }
});

onMounted(() => {
  init();
});

async function init() {
  if (!orderId.value) {
    loading.value = false;
    loadError.value = '缺少订单id，请从订单列表进入';
    return;
  }
  loading.value = true;
  loadError.value = '';
  try {
    const data = (await getOrderDetail(orderId.value))?.data || {};
    Object.keys(detail).forEach((k) => delete detail[k]);
    Object.assign(detail, data);
  } catch (e) {
    loadError.value = e?.msg || '订单详情加载失败';
  } finally {
    loading.value = false;
  }
}

function confirmCancel() {
  uni.showModal({
    title: '取消订单',
    content: '取消后本次预约将释放，确定要取消吗？',
    confirmText: '确认取消',
    cancelText: '再想想',
    success: (res) => {
      if (res.confirm) doCancel('用户主动取消');
    }
  });
}

async function doCancel(reason) {
  cancelling.value = true;
  try {
    await cancelOrder({ id: Number(orderId.value), cancelReason: reason });
    uni.showToast({ title: '订单已取消', icon: 'success' });
    await init();
  } catch (e) {
    uni.showToast({ title: e?.msg || '取消失败，请稍后重试', icon: 'none' });
  } finally {
    cancelling.value = false;
  }
}

function statusText(s) {
  return STATUS_TEXT[Number(s)] || '未知状态';
}

function statusClass(s) {
  if (Number(s) === 500) return 'done';
  if (Number(s) === 600 || Number(s) === 700) return 'cancel';
  return 'doing';
}

function formatTime(t) {
  return t ? String(t).replace('T', ' ').slice(0, 16) : '--';
}

function money(v) {
  return String((Number(v) || 0).toFixed(2));
}
</script>

<style lang="scss" src="./index.scss"></style>
