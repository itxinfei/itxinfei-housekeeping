<!-- 服务者现场异常上报（复用售后工单） -->
<template>
  <view class="afterSaleReport">
    <UniNav title="现场上报" @goBack="goBack"></UniNav>

    <!-- 异常类型 -->
    <view class="card">
      <view class="title">异常类型<span class="must">*</span></view>
      <view class="typeList">
        <view class="typeItem" v-for="item in TYPE_OPTIONS" :key="item.value">
          <text>{{ item.label }}</text>
          <radio
            color="#F74346"
            style="transform: scale(0.7)"
            :checked="type === item.value"
            @click="handleType(item.value)"
          />
        </view>
      </view>
    </view>

    <!-- 现场说明 -->
    <view class="card remark">
      <view class="title">现场说明<span class="must">*</span></view>
      <textarea
        v-model="content"
        :maxlength="1000"
        placeholder="请描述现场异常情况"
        placeholder-style="color:#F76260"
      />
      <view class="limit">
        <text class="min">{{ content.length }}</text>/1000
      </view>
    </view>

    <!-- 凭证图片 -->
    <view class="card">
      <view class="title">凭证图片（最多6张）</view>
      <uni-file-picker
        limit="6"
        title="最多上传6张图片"
        @select="handleSelect"
        @delete="handleDelete"
      ></uni-file-picker>
    </view>

    <!-- 底部按钮 -->
    <view class="footer">
      <view class="btn-red" @click="handleSubmit">提交上报</view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue';
import { onLoad } from '@dcloudio/uni-app';
import { baseUrl } from '../../utils/env';
import { reportAfterSale } from '../api/order.js';
import UniNav from '@/components/uni-nav/index.vue';

const TYPE_OPTIONS = [
  { label: '物品损坏', value: 1 },
  { label: '服务加项争议', value: 2 },
  { label: '质量投诉', value: 3 },
  { label: '超时', value: 4 },
  { label: '爽约', value: 5 },
  { label: '其他', value: 6 },
];

const serveId = ref('');
const type = ref(null);
const content = ref('');
const fileList = ref([]);

onLoad((options) => {
  serveId.value = options.serveId || '';
});

const handleType = (value) => {
  type.value = value;
};

const handleSelect = (e) => {
  fileList.value = fileList.value.concat(e.tempFiles);
};

const handleDelete = (e) => {
  fileList.value = fileList.value.filter((item) => item.uuid !== e.tempFile.uuid);
};

// 上传凭证图，返回线上 URL 数组
const uploadImages = () => {
  if (!fileList.value.length) return Promise.resolve([]);
  const promises = fileList.value.map((item) => {
    return new Promise((resolve, reject) => {
      uni.uploadFile({
        url: `${baseUrl}/publics/storage/upload`,
        files: [{ name: 'file', uri: item.url, file: item }],
        header: { Authorization: uni.getStorageSync('token') },
        success: (uploadFileRes) => {
          const imageUrl = JSON.parse(uploadFileRes.data).data.url;
          resolve(imageUrl);
        },
        fail: (err) => reject(err),
      });
    });
  });
  return Promise.all(promises).catch(() => {
    uni.showToast({ title: '图片上传失败', duration: 1000, icon: 'none' });
    return [];
  });
};

const handleSubmit = async () => {
  if (!type.value) {
    return uni.showToast({ title: '请选择异常类型', duration: 1000, icon: 'none' });
  }
  if (!content.value.trim()) {
    return uni.showToast({ title: '请填写现场说明', duration: 1000, icon: 'none' });
  }
  uni.showLoading({ title: 'loading' });
  const imageUrls = await uploadImages();
  try {
    const res = await reportAfterSale({
      ordersServeId: serveId.value,
      type: type.value,
      content: content.value.trim(),
      imageUrls,
    });
    uni.hideLoading();
    if (res.code === 200) {
      uni.showToast({ title: '上报成功', duration: 1000, icon: 'none' });
      setTimeout(() => uni.navigateBack(), 1000);
    } else {
      uni.showToast({ title: res.msg || '上报失败', duration: 1000, icon: 'none' });
    }
  } catch (err) {
    uni.hideLoading();
    console.error(err);
    uni.showToast({ title: err.msg || '上报失败', duration: 1000, icon: 'none' });
  }
};

const goBack = () => {
  uni.navigateBack();
};
</script>

<style lang="scss" scoped>
.afterSaleReport {
  .card {
    margin-top: 30rpx;
    background-color: var(--neutral-color-white);
    padding: 40rpx 30rpx;
  }
  .title {
    font-size: 32rpx;
    color: var(--color-black-19);
    font-weight: 600;
    margin-bottom: 24rpx;
  }
  .typeList {
    .typeItem {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 20rpx 0;
      font-size: 30rpx;
      color: var(--color-black-19);
    }
  }
  .remark {
    position: relative;
    padding-bottom: 66rpx;
    textarea {
      background-color: var(--neutral-color-background);
      padding: 28rpx;
      width: calc(100% - 56rpx);
      height: 200rpx;
    }
    .limit {
      position: absolute;
      font-size: 28rpx;
      color: var(--color-gray-9);
      right: 50rpx;
      bottom: 24rpx;
      .min {
        color: var(--color-red-bg);
      }
    }
  }
  ::v-deep .uni-file-picker {
    .icon-add {
      background-color: var(--color-gray-96);
      height: 4rpx;
      width: 60rpx;
    }
  }
  ::v-deep .file-picker__box-content {
    background-color: var(--color-gray-eb);
  }
  ::v-deep .file-title {
    visibility: hidden;
  }
  .footer {
    width: 100%;
    position: fixed;
    bottom: 0;
    height: 186rpx;
    background: var(--neutral-color-white);
    box-shadow: 0 0 12rpx 0 #0000001a;
    display: flex;
    font-size: 32rpx;
    justify-content: center;
    .btn-red {
      height: 88rpx;
      width: 408rpx;
      background-color: var(--color-red-bg);
      color: var(--neutral-color-white);
      border-radius: 50rpx;
      text-align: center;
      line-height: 88rpx;
      margin-top: 30rpx;
    }
  }
}
.must {
  color: var(--brand);
  font-size: 32rpx;
  font-weight: 600;
}
</style>
