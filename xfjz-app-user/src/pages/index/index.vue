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
          placeholder="搜索服务，如：保洁 / 搬家"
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
        @click="toSubmitOrder(item)"
      >
        <image class="serve-icon" :src="item.serveItemIcon || defaultIcon" mode="aspectFill" />
        <view class="serve-info">
          <view class="serve-name">{{ item.serveItemName }}</view>
          <view class="serve-cta">立即预约</view>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import { getActiveRegionList, getServeList } from '../api/user.js';

// 服务搜索接口不返回图标字段，缺图标时用品牌标识兜底（不编造业务数据）
const defaultIcon = '/static/logo.png';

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

function toSubmitOrder(item) {
  uni.navigateTo({ url: `/pages/submitOrder/index?id=${item.id}` });
}
</script>

<style lang="scss" src="./index.scss"></style>
