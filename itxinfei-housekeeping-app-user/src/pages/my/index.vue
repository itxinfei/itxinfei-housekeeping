<template>
  <view class="page">
    <!-- 状态筛选 -->
    <view class="tabs">
      <view
        v-for="t in TABS"
        :key="String(t.value)"
        class="tab"
        :class="{ on: tab === t.value }"
        @click="switchTab(t.value)"
      >
        {{ t.label }}
      </view>
    </view>

    <view v-if="firstLoading" class="state-box">
      <text class="state-text">加载中…</text>
    </view>
    <view v-else-if="loadError" class="state-box">
      <text class="state-text">{{ loadError }}</text>
      <button class="ghost-btn state-btn" @click="reload">重新加载</button>
    </view>
    <view v-else-if="!list.length" class="state-box">
      <text class="state-text">还没有订单</text>
    </view>

    <scroll-view v-else scroll-y class="list" @scrolltolower="loadMore">
      <view
        v-for="item in list"
        :key="item.id"
        class="order-card"
        @click="toDetail(item)"
      >
        <view class="order-head">
          <text class="order-name">{{ item.serveItemName || '服务' }}</text>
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
          <text class="order-code" v-if="item.ordersCode">{{ item.ordersCode }}</text>
        </view>
      </view>

      <view class="list-tip">
        <text v-if="loadingMore">加载更多…</text>
        <text v-else-if="noMore">没有更多了</text>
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

// 与后端 OrderSimpleResDTO.ordersStatus 口径一致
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
const firstLoading = ref(true);
const loadingMore = ref(false);
const noMore = ref(false);
const loadError = ref('');
const list = ref([]);

onMounted(() => {
  reload();
});

function switchTab(v) {
  if (tab.value === v) return;
  tab.value = v;
  reload();
}

async function reload() {
  firstLoading.value = true;
  loadError.value = '';
  noMore.value = false;
  try {
    const data = await queryPage(null);
    list.value = Array.isArray(data) ? data : [];
    // 返回条数不足一页即视为到底，避免多一次无效请求
    noMore.value = list.value.length > 0 && list.value.length < PAGE_SIZE;
  } catch (e) {
    list.value = [];
    loadError.value = e?.msg || '订单列表加载失败';
  } finally {
    firstLoading.value = false;
  }
}

// 滚动分页：不传 sortBy 取第一页，之后用上一页最后一条的排序值往前翻
const PAGE_SIZE = 20;

async function queryPage(sortBy) {
  const params = { ordersStatus: tab.value };
  if (sortBy != null) params.sortBy = sortBy;
  const data = (await getMyOrders(params))?.data;
  return Array.isArray(data) ? data : [];
}

async function loadMore() {
  if (loadingMore.value || noMore.value || !list.value.length) return;
  const last = list.value[list.value.length - 1];
  if (last.sortBy == null) {
    noMore.value = true;
    return;
  }
  loadingMore.value = true;
  try {
    const more = await queryPage(last.sortBy);
    list.value = list.value.concat(more);
    if (!more.length || more.length < PAGE_SIZE) noMore.value = true;
  } catch (e) {
    uni.showToast({ title: e?.msg || '加载失败', icon: 'none' });
  } finally {
    loadingMore.value = false;
  }
}

function toDetail(item) {
  // 雪花 id 按字符串传递，Number 超 2^53 会丢精度
  uni.navigateTo({ url: `/pages/orderDetail/index?id=${String(item.id)}` });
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
