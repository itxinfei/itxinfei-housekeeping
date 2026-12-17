<template>
  <view class="page">
    <!-- 顶部：城市 + 搜索 -->
    <view class="topbar">
      <view class="city" @click="openRegionPicker">
        <text class="city-name">{{ currentCity.name || '选择城市' }}</text>
        <view class="city-arrow"></view>
      </view>
      <view class="search">
        <input
          class="search-input"
          v-model="keyword"
          placeholder="搜索服务，如：空调维修 / 水电疏通"
          confirm-type="search"
          @confirm="onSearch"
        />
      </view>
    </view>

    <!-- 加载态 -->
    <view v-if="loading" class="state-box">
      <text class="state-text">加载中…</text>
    </view>
    <!-- 错误态 -->
    <view v-else-if="loadError" class="state-box">
      <text class="state-text">{{ loadError }}</text>
      <button class="ghost-btn state-btn" @click="loadServeList">重新加载</button>
    </view>
    <!-- 空态 -->
    <view v-else-if="!list.length" class="state-box">
      <text class="state-text">该城市暂无可预约服务</text>
    </view>

    <scroll-view v-else scroll-y class="list">
      <view
        v-for="item in list"
        :key="item.id"
        class="serve-item"
        @click="toServeDetail(item)"
      >
        <image class="serve-icon" :src="item.serveItemIcon || defaultIcon" mode="aspectFill" />
        <view class="serve-info">
          <view class="serve-name">{{ item.serveItemName }}</view>
          <view class="serve-bottom">
            <text class="serve-price" v-if="item.price != null">
              ¥{{ money(item.price) }}<text class="price-unit" v-if="unitLabel(item.unit)">/{{ unitLabel(item.unit) }}</text>
            </text>
            <text class="serve-cta">立即预约</text>
          </view>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import { getActiveRegionList, getServeList } from '../api/user.js';

// 服务搜索接口的 serveItemIcon 来自 serve_sync 同步表，个别服务未配图时为空，用品牌标识兜底
const defaultIcon = '/static/logo.png';

// 与服务端 ServeSimpleResDTO.unit 口径一致（见 foundations 侧枚举说明）
const UNIT_LABELS = { 1: '小时', 2: '天', 3: '次', 4: '台', 5: '个', 6: '㎡', 7: '米' };

const loading = ref(true);
const loadError = ref('');
const keyword = ref('');
const list = ref([]);
const regions = ref([]);
const currentCity = reactive({ id: null, name: '', cityCode: '' });

onMounted(async () => {
  await loadRegions();
  await loadServeList();
});

async function loadRegions() {
  try {
    const data = (await getActiveRegionList())?.data;
    regions.value = Array.isArray(data) ? data : [];
    if (regions.value.length && !currentCity.cityCode) {
      const first = regions.value[0];
      currentCity.id = first.id;
      currentCity.name = first.name;
      currentCity.cityCode = first.cityCode;
    }
  } catch (e) {
    // 拿不到城市列表时仍尝试用空 cityCode 查询，由后端返回空列表
    regions.value = [];
  }
}

function openRegionPicker() {
  if (!regions.value.length) {
    uni.showToast({ title: '暂无已开通城市', icon: 'none' });
    return;
  }
  uni.showActionSheet({
    itemList: regions.value.map((r) => r.name),
    success: (res) => {
      const picked = regions.value[res.tapIndex];
      currentCity.id = picked.id;
      currentCity.name = picked.name;
      currentCity.cityCode = picked.cityCode;
      loadServeList();
    }
  });
}

async function loadServeList() {
  loading.value = true;
  loadError.value = '';
  try {
    const data = (
      await getServeList({ cityCode: currentCity.cityCode, keyword: keyword.value })
    )?.data;
    list.value = Array.isArray(data) ? data : [];
  } catch (e) {
    list.value = [];
    loadError.value = e?.msg || '服务列表加载失败';
  } finally {
    loading.value = false;
  }
}

function onSearch() {
  loadServeList();
}

// 先看清服务内容与价格，再进确认订单页
function toServeDetail(item) {
  // 雪花 id 必须按字符串拼接，Number 超过 2^53 会丢精度
  uni.navigateTo({ url: `/pages/serveDetail/index?id=${String(item.id)}` });
}

function unitLabel(unit) {
  return UNIT_LABELS[Number(unit)] || '';
}

function money(v) {
  return String((Number(v) || 0).toFixed(2));
}
</script>

<style lang="scss" src="./index.scss"></style>
