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
        <!-- 服务信息 -->
        <view class="card serve-card">
          <image class="serve-img" :src="serveDetail.serveItemImg" mode="aspectFill" />
          <view class="serve-info">
            <view class="serve-name">{{ serveDetail.serveItemName }}</view>
            <view class="serve-price">
              <text class="price-symbol">¥</text>
              <text class="price-num">{{ money(serveDetail.price) }}</text>
              <text class="price-unit" v-if="unitLabel">/{{ unitLabel }}</text>
            </view>
            <view class="qty-row">
              <text class="qty-label">购买数量</text>
              <view class="qty-stepper">
                <button
                  class="qty-btn"
                  :class="{ disabled: purNum <= 1 }"
                  @click="changePurNum(-1)"
                >−</button>
                <text class="qty-num">{{ purNum }}</text>
                <button class="qty-btn" :class="{ disabled: purNum >= MAX_PUR_NUM }" @click="changePurNum(1)">+</button>
              </view>
            </view>
          </view>
        </view>

        <!-- 阶梯折扣（未开通或不在窗口内不展示） -->
        <view v-if="discount.enabled" class="card discount-card">
          <view class="discount-head">
            <text class="discount-title">当前 {{ rateText }} 折</text>
            <text class="discount-tip">{{ nextTierTip }}</text>
          </view>
          <view class="bar">
            <view class="bar-inner" :style="{ width: progressWidth }"></view>
          </view>
          <view class="discount-foot">
            <text class="discount-desc">
              近 {{ discount.windowMonths }} 个月已完成 {{ discount.completedOrders }} 单，折扣只减服务费
            </text>
          </view>
        </view>

        <!-- 服务地址 -->
        <view class="card entry-card" @click="openAddressSheet">
          <view class="entry-left">
            <view class="entry-title">服务地址</view>
            <view v-if="address" class="entry-main">
              <text class="contact">{{ address.name }} {{ address.phone }}</text>
              <view class="entry-addr">{{ fullAddress }}</view>
            </view>
            <view v-else class="entry-empty">请选择服务地址</view>
          </view>
          <view class="entry-arrow"></view>
        </view>

        <!-- 预约时间 -->
        <view class="card entry-card" @click="openTime">
          <view class="entry-left">
            <view class="entry-title">预约时间</view>
            <view v-if="serveStartTime" class="entry-value">{{ timeText }}</view>
            <view v-else class="entry-empty">请选择上门时间</view>
          </view>
          <view class="entry-arrow"></view>
        </view>

        <!-- 优惠券 -->
        <view class="card entry-card" @click="openCoupon">
          <view class="entry-left">
            <view class="entry-title">优惠券</view>
            <view v-if="couponId && currentCoupon" class="entry-value">
              {{ couponLabel(currentCoupon) }}
            </view>
            <view v-else class="entry-empty">
              {{ usableCoupons.length ? `有 ${usableCoupons.length} 张可用` : '暂无可用优惠券' }}
            </view>
          </view>
          <view class="entry-arrow"></view>
        </view>

        <!-- 权益包 -->
        <view class="card entry-card" @click="openPass">
          <view class="entry-left">
            <view class="entry-title">权益包</view>
            <view v-if="passId && currentPass" class="entry-value">
              {{ passLabel(currentPass) }}
            </view>
            <view v-else class="entry-empty">
              {{ passes.length ? `有 ${passes.length} 个可用` : '未购买权益包' }}
            </view>
          </view>
          <view class="entry-arrow"></view>
        </view>

        <!-- 金额明细 -->
        <view class="card bill-card">
          <view class="bill-title">金额明细</view>
          <view class="bill-row">
            <text class="bill-label">服务费{{ purNum > 1 ? ` × ${purNum}` : '' }}</text>
            <text class="bill-value">¥{{ money(originServiceFee) }}</text>
          </view>
          <view class="bill-row" v-if="serviceDiscount > 0">
            <text class="bill-label">折扣减免</text>
            <text class="bill-value save">-¥{{ money(serviceDiscount) }}</text>
          </view>
          <view class="bill-row" v-if="visitFee > 0">
            <text class="bill-label">上门费</text>
            <text class="bill-value">{{ freeVisit ? '免上门费' : `¥${money(visitFee)}` }}</text>
          </view>
          <view class="bill-row" v-if="couponId && couponDiscount > 0">
            <text class="bill-label">优惠券</text>
            <text class="bill-value save">-¥{{ money(couponDiscount) }}</text>
          </view>
          <view class="bill-total">
            <text class="bill-label">合计</text>
            <text class="total-num">¥{{ money(realPay) }}</text>
          </view>
        </view>
      </scroll-view>

      <!-- 提交栏 -->
      <view class="footer-bar">
        <view class="footer-money">
          <text class="footer-label">实付</text>
          <text class="footer-num">¥{{ money(realPay) }}</text>
        </view>
        <button class="primary-btn" :disabled="submitting" @click="onSubmit">
          {{ submitting ? '提交中…' : '提交订单' }}
        </button>
      </view>
    </block>

    <!-- 地址弹层：选择已有 / 新增 -->
    <uni-popup ref="addressPopup" type="bottom">
      <view class="sheet">
        <view class="sheet-title">{{ showAddressForm ? '新增服务地址' : '选择服务地址' }}</view>

        <template v-if="!showAddressForm">
          <scroll-view scroll-y class="sheet-list">
            <view
              v-for="item in addresses"
              :key="item.id"
              class="sheet-item addr-item"
              @click="pickAddress(item)"
            >
              <view class="sheet-item-main">
                <view class="addr-line">
                  <text class="addr-name">{{ item.name }}</text>
                  <text class="addr-phone">{{ item.phone }}</text>
                </view>
                <view class="sheet-item-sub">{{ addressText(item) }}</view>
              </view>
              <text class="sheet-item-check" v-if="address && address.id === item.id"></text>
            </view>
            <view v-if="!addresses.length && !addressLoading" class="sheet-empty">
              暂无地址，点下方「新增地址」
            </view>
            <view v-else-if="addressLoading" class="sheet-empty">加载中…</view>
          </scroll-view>
          <view class="sheet-foot">
            <button class="primary-btn" @click="openAddressForm">新增地址</button>
          </view>
        </template>

        <view v-else class="form">
          <picker
            mode="region"
            @change="onRegionChange"
            :value="[newAddr.province, newAddr.city, newAddr.county]"
          >
            <view class="form-row" :class="{ placeholder: !newAddr.regionText }">
              {{ newAddr.regionText || '请选择省 / 市 / 区' }}
            </view>
          </picker>
          <view class="form-row">
            <input class="form-input" v-model="newAddr.name" placeholder="联系人姓名" maxlength="20" />
          </view>
          <view class="form-row">
            <input
              class="form-input"
              v-model="newAddr.phone"
              placeholder="手机号码"
              type="number"
              maxlength="11"
            />
          </view>
          <view class="form-row">
            <input
              class="form-input"
              v-model="newAddr.address"
              placeholder="详细地址（小区 / 楼栋 / 门牌）"
              maxlength="60"
            />
          </view>
          <view v-if="!addresses.length" class="form-tip">
            当前还没有地址，保存后将自动设为默认地址
          </view>
          <view class="form-actions">
            <button class="ghost-btn" @click="backToAddressList">返回</button>
            <button class="primary-btn" :disabled="addressSaving" @click="submitNewAddress">
              {{ addressSaving ? '保存中…' : '保存并使用' }}
            </button>
          </view>
        </view>
      </view>
    </uni-popup>

    <!-- 优惠券弹层 -->
    <uni-popup ref="couponPopup" type="bottom">
      <view class="sheet">
        <view class="sheet-title">选择优惠券</view>
        <scroll-view scroll-y class="sheet-list">
          <view class="sheet-item" @click="pickCoupon(null)">
            <view class="sheet-item-main">
              <view class="sheet-item-title">不使用优惠券</view>
            </view>
            <text class="sheet-item-check" v-if="!couponId"></text>
          </view>
          <view
            v-for="item in coupons"
            :key="item.id"
            class="sheet-item"
            :class="{ disabled: !isCouponUsable(item) }"
            @click="pickCoupon(item)"
          >
            <view class="sheet-item-main">
              <view class="sheet-item-title">{{ item.name }}</view>
              <view class="sheet-item-sub">{{ couponSubText(item) }}</view>
            </view>
            <text class="sheet-item-check" v-if="couponId === item.id"></text>
          </view>
          <view v-if="!coupons.length" class="sheet-empty">暂无优惠券</view>
        </scroll-view>
      </view>
    </uni-popup>

    <!-- 权益包弹层 -->
    <uni-popup ref="passPopup" type="bottom">
      <view class="sheet">
        <view class="sheet-title">选择权益包</view>
        <scroll-view scroll-y class="sheet-list">
          <view class="sheet-item" @click="pickPass(null)">
            <view class="sheet-item-main">
              <view class="sheet-item-title">不使用权益包</view>
            </view>
            <text class="sheet-item-check" v-if="!passId"></text>
          </view>
          <view
            v-for="item in passes"
            :key="item.id"
            class="sheet-item"
            :class="{ disabled: Number(item.remainCount || 0) <= 0 }"
            @click="pickPass(item)"
          >
            <view class="sheet-item-main">
              <view class="sheet-item-title">{{ item.templateName }}</view>
              <view class="sheet-item-sub">
                剩 {{ item.remainCount }}/{{ item.totalCount }} 次 ·
                {{ rateToPercent(item.discountRate) }} 折 ·
                {{ Number(item.freeVisitFee) === 1 ? '免上门费' : '不免上门费' }}
              </view>
            </view>
            <text class="sheet-item-check" v-if="passId === item.id"></text>
          </view>
          <view v-if="!passes.length" class="sheet-empty">还没有可用的权益包</view>
        </scroll-view>
      </view>
    </uni-popup>

    <gscosmosDateSelect
      :showCalendar="timePickerVisible"
      :defaultValue="defaultDateValue"
      :minYear="pickMinYear"
      :maxYear="pickMaxYear"
      timeType="start"
      @confirm="onTimeConfirm"
    />
  </view>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue';
import { onLoad } from '@dcloudio/uni-app';
import gscosmosDateSelect from '@/components/gscosmosDateSelect/index.vue';
import {
  getServeDetail,
  getAddressPage,
  getDefaultAddress,
  addAddress,
  getMyDiscount,
  getAvailableCoupons,
  getMyPassList,
  submitOrder
} from '../api/submitOrder.js';

const UNIT_LABELS = { 1: '小时', 2: '天', 3: '次', 4: '台', 5: '个', 6: '㎡', 7: '米' };
// 详情缺图时用品牌标识兜底，不用假数据图
const defaultServeImg = '/static/logo.png';

// 数量上限：与多数服务的单次可约上限一致，超出无意义
const MAX_PUR_NUM = 99;
// 日期选择器年份窗口：收敛到近 3 年，避免组件默认 1900-2100 共 201 项还要从 2000 年开始滚
const pickMinYear = new Date().getFullYear();
const pickMaxYear = pickMinYear + 2;
// 建议上门时段（服务端只存开始时间，时段用于给用户一个可选窗口）
const TIME_SLOTS = [
  { label: '08:30 - 10:30', start: '08:30:00' },
  { label: '10:30 - 12:30', start: '10:30:00' },
  { label: '13:30 - 15:30', start: '13:30:00' },
  { label: '15:30 - 17:30', start: '15:30:00' },
  { label: '18:30 - 20:30', start: '18:30:00' }
];

// 加载态
const loading = ref(true);
const loadError = ref('');
const serveId = ref(null);
const serveDetail = reactive({
  serveItemName: '',
  serveItemImg: '',
  price: 0,
  visitFee: 0,
  unit: null
});

// 阶梯折扣
const discount = reactive({
  enabled: false,
  tier: 0,
  rate: 1,
  nextTierRate: null,
  ordersToNextTier: null,
  completedOrders: 0,
  windowMonths: 12
});

// 地址 / 时间
const address = ref(null);
const addresses = ref([]);
const addressPopup = ref(null);
const addressLoading = ref(false);
const showAddressForm = ref(false);
const addressSaving = ref(false);
// 新增地址表单（首个地址自动设为默认）
const newAddr = reactive({
  name: '',
  phone: '',
  province: '',
  city: '',
  county: '',
  address: '',
  isDefault: 0,
  regionText: ''
});
const serveStartTime = ref(null);
// 购买数量：金额明细、券门槛、提交参数都按它算
const purNum = ref(1);

// 优惠 / 权益
const couponId = ref(null);
const coupons = ref([]);
const passId = ref(null);
const passes = ref([]);

// 弹层
const couponPopup = ref(null);
const passPopup = ref(null);
const timePickerVisible = ref(false);

const submitting = ref(false);

const unitLabel = computed(() =>
  serveDetail.unit ? UNIT_LABELS[Number(serveDetail.unit)] || '' : ''
);
const rateText = computed(() => rateToPercent(discount.rate));
const originServiceFee = computed(() => round2(Number(serveDetail.price || 0) * purNum.value));
const visitFee = computed(() => Number(serveDetail.visitFee || 0));

const currentPass = computed(() => passes.value.find((p) => p.id === passId.value) || null);

const appliedRate = computed(() => {
  const tierRate = discount.enabled ? Number(discount.rate) : 1;
  const passRate = currentPass.value ? Number(currentPass.value.discountRate) : 1;
  return Math.min(tierRate, passRate);
});

const serviceDiscount = computed(() =>
  round2(originServiceFee.value * (1 - appliedRate.value))
);

const currentCoupon = computed(
  () => coupons.value.find((c) => c.id === couponId.value) || null
);

const couponDiscount = computed(() => {
  const c = currentCoupon.value;
  if (!c) return 0;
  // 券门槛按折后小计判断，与服务端同口径
  if (
    round2(originServiceFee.value - serviceDiscount.value) <
    Number(c.amountCondition || 0)
  ) {
    return 0;
  }
  if (Number(c.type) === 1) {
    // 折扣券
    return round2(
      (originServiceFee.value - serviceDiscount.value) * (1 - Number(c.discountRate || 1))
    );
  }
  return round2(Number(c.discountAmount || 0));
});

const freeVisit = computed(
  () => Boolean(currentPass.value && Number(currentPass.value.freeVisitFee) === 1)
);

const realPay = computed(() => {
  const base = originServiceFee.value - serviceDiscount.value;
  const fee = freeVisit.value ? 0 : visitFee.value;
  return Math.max(0, round2(base + fee - couponDiscount.value));
});

const usableCoupons = computed(() => coupons.value.filter((c) => isCouponUsable(c)));

// 距下一档提示
const nextTierTip = computed(() => {
  if (!discount.enabled) return '';
  if (discount.tier === 0) {
    return discount.ordersToNextTier != null
      ? `再完成 ${discount.ordersToNextTier} 单享 ${rateToPercent(discount.nextTierRate)} 折`
      : '';
  }
  if (discount.nextTierRate == null) return '已达最高档位';
  return `再完成 ${discount.ordersToNextTier} 单升 ${rateToPercent(discount.nextTierRate)} 折`;
});

// 进度条：当前单量在「当前档 -> 下一档」之间的相对位置
const progressWidth = computed(() => {
  const n = Number(discount.completedOrders || 0);
  const gap = Number(discount.ordersToNextTier);
  if (!gap || gap <= 0) return '100%';
  return `${Math.min(100, Math.round((n / (n + gap)) * 100))}%`;
});

const timeText = computed(() =>
  serveStartTime.value ? serveStartTime.value.replace('T', ' ') : ''
);

function round2(n) {
  return Math.round((Number(n) || 0) * 100) / 100;
}

function money(v) {
  return String((Number(v) || 0).toFixed(2));
}

function rateToPercent(rate) {
  if (rate == null) return '--';
  const v = Number(rate);
  if (!Number.isFinite(v)) return '--';
  return (v * 10).toFixed(1).replace(/\.0$/, '');
}

// 地址拼接：省市区 + 详细地址
function addressText(a) {
  if (!a) return '';
  return `${a.province || ''}${a.city || ''}${a.county || ''}${a.address || ''}`;
}

const fullAddress = computed(() => (address.value ? addressText(address.value) : ''));

function isCouponUsable(item) {
  return (
    round2(originServiceFee.value - serviceDiscount.value) >= Number(item.amountCondition || 0)
  );
}

function couponLabel(item) {
  if (Number(item.type) === 1) return `${rateToPercent(item.discountRate)} 折券`;
  return `满 ${money(item.amountCondition)} 减 ${money(item.discountAmount)}`;
}

function couponSubText(item) {
  const cond = Number(item.amountCondition || 0);
  return cond > 0 ? `满 ${money(cond)} 可用` : '无门槛';
}

function passLabel(item) {
  return `${item.templateName}（${rateToPercent(item.discountRate)} 折）`;
}

onLoad((query) => {
  // 雪花 id 必须按字符串传递：JS Number 超过 2^53 会丢精度（末尾几位被抹成 0）
  if (query && query.id != null && query.id !== '') {
    serveId.value = String(query.id);
  }
});

onMounted(() => {
  init();
});

async function init() {
  if (!serveId.value) {
    loading.value = false;
    loadError.value = '缺少服务id，请从服务列表进入';
    return;
  }
  loading.value = true;
  loadError.value = '';
  try {
    await loadServe();
    await Promise.all([loadDiscount(), loadAddress(), loadBenefits()]);
  } catch (e) {
    loadError.value = e?.msg || '加载失败，请稍后重试';
  } finally {
    loading.value = false;
  }
}

// request.js 返回整个响应体（code/msg/data），业务数据在 data
async function loadServe() {
  const res = (await getServeDetail(serveId.value))?.data || {};
  serveDetail.serveItemName = res.serveItemName || '服务';
  serveDetail.serveItemImg = res.serveItemImg || defaultServeImg;
  serveDetail.price = Number(res.price || 0);
  serveDetail.visitFee = Number(res.visitFee || 0);
  serveDetail.unit = res.unit ?? null;
}

// 折扣查询失败不阻塞下单（按无折扣走）
async function loadDiscount() {
  try {
    const d = (await getMyDiscount())?.data || {};
    discount.enabled = Boolean(d.enabled);
    discount.tier = Number(d.tier || 0);
    discount.rate = Number(d.rate ?? 1);
    discount.nextTierRate = d.nextTierRate ?? null;
    discount.ordersToNextTier = d.ordersToNextTier ?? null;
    discount.completedOrders = Number(d.completedOrders || 0);
    discount.windowMonths = Number(d.windowMonths || 12);
  } catch (e) {
    discount.enabled = false;
    discount.rate = 1;
  }
}

// 进入下单页时先取默认地址（无则回落列表第一条）
async function loadAddress() {
  try {
    const def = (await getDefaultAddress())?.data;
    if (def && def.id) {
      address.value = def;
      return;
    }
  } catch (e) {
    // 无默认地址，回落列表第一条
  }
  try {
    const page = (await getAddressPage({ pageNo: 1, pageSize: 1 }))?.data;
    const first = page?.list?.[0];
    if (first) address.value = first;
  } catch (e) {
    address.value = null;
  }
}

// 地址弹层列表
async function loadAddressList() {
  addressLoading.value = true;
  try {
    const page = (await getAddressPage({ pageNo: 1, pageSize: 50 }))?.data;
    addresses.value = Array.isArray(page?.list) ? page.list : [];
  } catch (e) {
    addresses.value = [];
  } finally {
    addressLoading.value = false;
  }
}

// 可用券按当前数量取：数量变化后重拉，避免拿旧门槛的券去提交
let couponReqSeq = 0;

async function loadCoupons() {
  const seq = ++couponReqSeq;
  try {
    const list = (await getAvailableCoupons({ serveId: serveId.value, purNum: purNum.value }))?.data;
    // 只认最后一次请求的结果，防止连点数量时旧响应覆盖新列表
    if (seq !== couponReqSeq) return;
    coupons.value = Array.isArray(list) ? list : [];
  } catch (e) {
    if (seq !== couponReqSeq) return;
    coupons.value = [];
  }
}

async function loadBenefits() {
  await loadCoupons();
  try {
    const list = (await getMyPassList())?.data;
    passes.value = Array.isArray(list) ? list : [];
  } catch (e) {
    passes.value = [];
  }
}

function changePurNum(delta) {
  const next = purNum.value + delta;
  if (next < 1 || next > MAX_PUR_NUM) return;
  purNum.value = next;
}

// 数量变了，券门槛与可用量都会变：清掉已选并重新拉一次可用券
watch(purNum, () => {
  couponId.value = null;
  loadCoupons();
});

// 默认定位到今天（picker-view 的 value 是下标：年按 minYear 起算，日从 1 日起算故减 1）
const defaultDateValue = computed(() => {
  const t = new Date();
  return [t.getFullYear() - pickMinYear, t.getMonth(), t.getDate() - 1];
});

function openTime() {
  timePickerVisible.value = true;
}

function onTimeConfirm(info) {
  timePickerVisible.value = false;
  // 日历组件回传的是 solarDate（yyyy-MM-dd），兼容旧字段 date
  const d = info?.solarDate || info?.date;
  if (!d) return;
  // 先选日期再选时段，避免只有一个默认时间
  const day = String(d).slice(0, 10);
  uni.showActionSheet({
    itemList: TIME_SLOTS.map((s) => s.label),
    success: (res) => {
      const slot = TIME_SLOTS[res.tapIndex];
      if (slot) serveStartTime.value = `${day} ${slot.start}`;
    }
  });
}

function openCoupon() {
  couponPopup.value.open();
}

function pickCoupon(item) {
  if (item && !isCouponUsable(item)) {
    uni.showToast({ title: '未达到使用该券的金额门槛', icon: 'none' });
    return;
  }
  couponId.value = item ? item.id : null;
  // 券与权益包互斥
  if (item) passId.value = null;
  couponPopup.value.close();
}

function openPass() {
  passPopup.value.open();
}

function pickPass(item) {
  if (item && Number(item.remainCount || 0) <= 0) {
    uni.showToast({ title: '该权益包剩余次数不足', icon: 'none' });
    return;
  }
  passId.value = item ? item.id : null;
  if (item) couponId.value = null;
  passPopup.value.close();
}

// 打开地址弹层：已有地址列表 + 新增入口
function openAddressSheet() {
  showAddressForm.value = false;
  addressPopup.value.open();
  loadAddressList();
}

function pickAddress(item) {
  address.value = item;
  addressPopup.value.close();
}

function resetNewAddr() {
  newAddr.name = '';
  newAddr.phone = '';
  newAddr.province = '';
  newAddr.city = '';
  newAddr.county = '';
  newAddr.address = '';
  newAddr.isDefault = 0;
  newAddr.regionText = '';
}

function openAddressForm() {
  resetNewAddr();
  // 首个地址自动设为默认
  newAddr.isDefault = addresses.value.length ? 0 : 1;
  showAddressForm.value = true;
}

function backToAddressList() {
  showAddressForm.value = false;
}

// 省市区选择器：detail.value 为 [省, 市, 区] 文本数组
function onRegionChange(e) {
  const v = e?.detail?.value || [];
  newAddr.province = v[0] || '';
  newAddr.city = v[1] || '';
  newAddr.county = v[2] || '';
  newAddr.regionText = v.filter(Boolean).join(' ');
}

async function submitNewAddress() {
  if (!newAddr.name.trim()) {
    uni.showToast({ title: '请填写联系人姓名', icon: 'none' });
    return;
  }
  if (!/^1\d{10}$/.test(newAddr.phone)) {
    uni.showToast({ title: '请填写正确的手机号', icon: 'none' });
    return;
  }
  if (!newAddr.province) {
    uni.showToast({ title: '请选择省市区', icon: 'none' });
    return;
  }
  if (!newAddr.address.trim()) {
    uni.showToast({ title: '请填写详细地址', icon: 'none' });
    return;
  }
  addressSaving.value = true;
  try {
    // cityCode/location 可空：服务端不校验未开通城市，且会查高德补经纬度
    await addAddress({
      name: newAddr.name.trim(),
      phone: newAddr.phone,
      province: newAddr.province,
      city: newAddr.city,
      cityCode: '',
      county: newAddr.county,
      address: newAddr.address.trim(),
      isDefault: newAddr.isDefault,
      location: ''
    });
    uni.showToast({ title: '地址已保存', icon: 'success' });
    showAddressForm.value = false;
    await loadAddressList();
    const picked =
      addresses.value.find((a) => Number(a.isDefault) === 1) || addresses.value[0];
    if (picked) address.value = picked;
    addressPopup.value.close();
  } catch (e) {
    uni.showToast({ title: e?.msg || '地址保存失败', icon: 'none' });
  } finally {
    addressSaving.value = false;
  }
}

async function onSubmit() {
  if (!address.value) {
    uni.showToast({ title: '请选择服务地址', icon: 'none' });
    return;
  }
  if (!serveStartTime.value) {
    uni.showToast({ title: '请选择预约时间', icon: 'none' });
    return;
  }
  submitting.value = true;
  try {
    await submitOrder({
      serveId: serveId.value,
      addressBookId: address.value.id,
      purNum: purNum.value,
      serveStartTime: serveStartTime.value,
      couponId: couponId.value || null,
      passId: passId.value || null
    });
    uni.showToast({ title: '下单成功', icon: 'success' });
    setTimeout(() => {
      uni.redirectTo({ url: '/pages/my/index' });
    }, 800);
  } catch (e) {
    uni.showToast({ title: e?.msg || '下单失败，请稍后重试', icon: 'none' });
  } finally {
    submitting.value = false;
  }
}
</script>

<style lang="scss" src="./index.scss"></style>
