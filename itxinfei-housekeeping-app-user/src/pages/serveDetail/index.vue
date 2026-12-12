<template>
  <view class="page">
    <!-- 加载态 -->
    <view v-if="loading" class="state-box">
      <text class="state-text">加载中…</text>
    </view>
    <!-- 错误态 -->
    <view v-else-if="loadError" class="state-box">
      <text class="state-text">{{ loadError }}</text>
      <button class="ghost-btn state-btn" @click="init">重新加载</button>
    </view>

    <block v-else>
      <scroll-view scroll-y class="content">
        <!-- 头图 -->
        <image class="head-img" :src="detail.serveItemImg || defaultIcon" mode="aspectFill" />

        <!-- 名称与价格 -->
        <view class="card head-card">
          <view class="name">{{ detail.serveItemName || '服务详情' }}</view>
          <view class="price-row">
            <text class="price-symbol">¥</text>
            <text class="price-num">{{ money(detail.price) }}</text>
            <text class="price-unit" v-if="unitLabel(detail.unit)">/{{ unitLabel(detail.unit) }}</text>
          </view>
          <view class="fee-line" v-if="visitFeeText">
            <text class="fee-label">上门费</text>
            <text class="fee-value">{{ visitFeeText }}</text>
          </view>
        </view>

        <!-- 服务说明 -->
        <view class="card">
          <view class="block-title">服务说明</view>
          <image
            v-if="detail.detailImg"
            class="detail-img"
            :src="detail.detailImg"
            mode="widthFix"
          />
          <view v-else class="detail-empty">暂无图文详情</view>
        </view>
      </scroll-view>

      <!-- 底部操作栏 -->
      <view class="footer-bar">
        <view class="footer-money">
          <text class="footer-label">合计</text>
          <text class="footer-num">¥{{ money(originFee) }}</text>
        </view>
        <button class="primary-btn" :disabled="!canBook" @click="toSubmitOrder">
          {{ bookText }}
        </button>
      </view>
    </block>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue';
import { onLoad } from '@dcloudio/uni-app';
import { getServeDetail } from '../api/user.js';

// 缺图兜底：不编造图片，用品牌 logo
const defaultIcon = '/static/logo.png';

// 与服务端 ServeAggregationSimpleResDTO.unit 口径一致
const UNIT_LABELS = { 1: '小时', 2: '天', 3: '次', 4: '台', 5: '个', 6: '㎡', 7: '米' };

const serveId = ref('');
const detail = ref({});
const loading = ref(true);
const loadError = ref('');

// saleStatus=2 才可预约（foundations 口径）
const canBook = computed(() => Number(detail.value.saleStatus) === 2);
const bookText = computed(() => (canBook.value ? '立即预约' : '暂未开放预约'));

// 合计 = 单价 + 每单上门费（007 方案：上门费按单不按件）
const originFee = computed(() => {
  const price = Number(detail.value.price || 0);
  const fee = Number(detail.value.visitFee || 0);
  return price + fee;
});

const visitFeeText = computed(() => {
  const fee = Number(detail.value.visitFee || 0);
  return fee > 0 ? `¥${fee.toFixed(2)} / 单` : '免上门费';
});

function money(v) {
  const n = Number(v || 0);
  return Number.isFinite(n) ? n.toFixed(2) : '0.00';
}

function unitLabel(unit) {
  return UNIT_LABELS[Number(unit)] || '';
}

async function init() {
  if (!serveId.value) {
    loading.value = false;
    loadError.value = '缺少服务参数';
    return;
  }
  loading.value = true;
  loadError.value = '';
  try {
    const data = (await getServeDetail(serveId.value))?.data || {};
    detail.value = data;
  } catch (e) {
    detail.value = {};
    loadError.value = e?.msg || '服务详情加载失败';
  } finally {
    loading.value = false;
  }
}

function toSubmitOrder() {
  if (!canBook.value) return;
  // 雪花 id 按字符串传递，Number 超 2^53 会丢精度
  uni.navigateTo({ url: `/pages/submitOrder/index?id=${String(detail.value.id)}` });
}

onLoad((query) => {
  serveId.value = String(query.id || '');
  init();
});
</script>

<style lang="scss" src="./index.scss"></style>
