<template>
  <view class="page">
    <!-- 状态筛选 -->
    <view class="tabs">
      <view
        v-for="t in TABS"
        :key="t.value"
        class="tab"
        :class="{ on: tab === t.value }"
        @click="switchTab(t.value)"
      >
        {{ t.label }}
      </view>
    </view>

    <view v-if="loading" class="state-box">
      <text class="state-text">加载中…</text>
    </view>
    <view v-else-if="loadError" class="state-box">
      <text class="state-text">{{ loadError }}</text>
      <button class="ghost-btn state-btn" @click="loadOrders">重新加载</button>
    </view>
    <view v-else-if="!list.length" class="state-box">
      <text class="state-text">还没有订单</text>
    </view>

    <scroll-view v-else scroll-y class="list">
      <view v-for="item in list" :key="item.id" class="order-card">
        <view class="order-head">
          <text class="order-name">{{ item.serveItemName }}</text>
          <text class="order-status" :class="statusClass(item.ordersStatus)">
            {{ statusText(item.ordersStatus) }}
          </text>
        </view>
        <view class="order-body">
          <image class="order-img" :src="item.serveItemImg || defaultImg" mode="aspectFill" />
          <view class="order-info">
            <view class="order-row">联系人：{{ item.contactsName }} {{ item.contactsPhone }}</view>
            <view class="order-row">服务时间：{{ formatTime(item.serveStartTime) }}</view>
            <view class="order-row addr">{{ item.serveAddress }}</view>
          </view>
        </view>
        <view class="order-foot">
          <text class="order-pay">实付 ¥{{ money(item.realPayAmount) }}</text>
          <text class="order-code">{{ item.ordersCode }}</text>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { getMyOrders } from '../api/user.js';

const defaultImg = '/static/default-serve.png';
const TABS = [
  { label: '全部', value: null },
  { label: '待服务', value: 200 },
  { label: '已完成', value: 500 }
];

const STATUS_TEXT = {
  0: '待支付',
  100: '派单中',
  200: '待服务',
  300: '服务中',
  500: '已完成',
  600: '已取消',
  700: '已关闭'
};

const tab = ref(null);
const loading = ref(true);
const loadError = ref('');
const list = ref([]);

onMounted(() => {
  loadOrders();
});

function switchTab(v) {
  tab.value = v;
  loadOrders();
}

async function loadOrders() {
  loading.value = true;
  loadError.value = '';
  try {
    const data = (
      await getMyOrders({ ordersStatus: tab.value, pageNum: 1, pageSize: 20 })
    )?.data;
    list.value = Array.isArray(data) ? data : [];
  } catch (e) {
    list.value = [];
    loadError.value = e?.msg || '订单列表加载失败';
  } finally {
    loading.value = false;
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
