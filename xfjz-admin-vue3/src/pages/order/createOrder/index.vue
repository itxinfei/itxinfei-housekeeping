<!-- 代客下单：运营代客户录入订单，提交后可立即模拟支付 -->
<template>
  <div class="create-order">
    <div class="panel">
      <div class="panel-head">
        <h2 class="panel-title">代客下单</h2>
        <p class="panel-desc">
          运营代客户录入订单。测试模式（pay.realEnabled=false）下微信/支付宝点“模拟支付”只会把订单置为已付款，不会产生真实扣款；选“线下收款”则生成真实现金/对公转账交易单，到账后在订单详情确认收款。
        </p>
      </div>

      <t-form
        ref="formRef"
        :data="formData"
        :rules="rules"
        label-width="96px"
        class="order-form"
        @submit="handleSubmit"
      >
        <t-form-item label="客户" name="consumerUserId">
          <t-select
            v-model="formData.consumerUserId"
            :options="customerOptions"
            filterable
            clearable
            placeholder="选择下单客户"
            @change="handleCustomerChange"
          />
        </t-form-item>

        <t-form-item label="服务区域" name="regionId">
          <t-select
            v-model="formData.regionId"
            :options="regionOptions"
            clearable
            placeholder="选择服务区域"
            @change="handleRegionChange"
          />
        </t-form-item>

        <t-form-item label="服务" name="serveId">
          <t-select
            v-model="formData.serveId"
            :options="serveOptions"
            :loading="serveLoading"
            filterable
            clearable
            :disabled="!formData.regionId"
            placeholder="选择已上架服务"
          />
        </t-form-item>

        <t-form-item label="服务地址" name="addressBookId">
          <t-select
            v-model="formData.addressBookId"
            :options="addressOptions"
            :loading="addressLoading"
            clearable
            :disabled="!formData.consumerUserId"
            placeholder="选择该客户的服务地址"
          />
        </t-form-item>

        <t-form-item label="预约时间" name="serveStartTime">
          <t-date-picker
            v-model="formData.serveStartTime"
            enable-time-picker
            allow-input
            clearable
            format="YYYY-MM-DD HH:mm:ss"
            placeholder="选择服务预约时间"
            class="full-width"
          />
        </t-form-item>

        <t-form-item label="购买数量" name="purNum">
          <t-input-number v-model="formData.purNum" :min="1" :max="10" />
        </t-form-item>

        <t-form-item label=" ">
          <t-space size="8px">
            <t-button theme="primary" type="submit" :loading="submitting"
              >提交下单</t-button
            >
            <t-button variant="outline" @click="handleReset">重置</t-button>
          </t-space>
        </t-form-item>
      </t-form>
    </div>

    <div v-if="result.orderId" class="panel result-panel">
      <div class="panel-head">
        <h2 class="panel-title">下单结果</h2>
        <p class="panel-desc">
          订单已生成。点“模拟支付”完成付款后，订单会进入派单流程。
        </p>
      </div>

      <div class="result-line">
        <span class="result-label">订单号</span>
        <span class="result-value">{{ result.orderId }}</span>
        <t-tag v-if="result.payStatus === 4" theme="success" variant="light"
          >已支付</t-tag
        >
        <t-tag v-else theme="warning" variant="light">待支付</t-tag>
        <t-tag v-if="result.payChannel" theme="default" variant="light">
          {{ result.payChannel }}
        </t-tag>
      </div>
      <div class="result-line">
        <span class="result-label">下单客户</span>
        <span class="result-value">{{ result.customerName || '-' }}</span>
      </div>

      <t-space size="8px" class="result-actions">
        <t-radio-group v-model="payChannel" variant="default-filled" size="small">
          <t-radio-button value="WECHAT_PAY">微信</t-radio-button>
          <t-radio-button value="ALI_PAY">支付宝</t-radio-button>
          <t-radio-button value="MOCK">模拟</t-radio-button>
          <t-radio-button value="OFFLINE">线下收款</t-radio-button>
        </t-radio-group>
        <t-button
          v-if="result.payStatus !== 4 && !localSubmitted"
          theme="primary"
          :loading="paying"
          @click="handlePay"
        >
          模拟支付
        </t-button>
        <t-button variant="outline" @click="handleViewOrder">查看订单</t-button>
        <t-button variant="outline" @click="handleCreateAgain"
          >再下一单</t-button
        >
      </t-space>

      <p v-if="result.payStatus === 4" class="result-tip">
        已进入派单中，可在“派单管理”查看进度；师傅抢单后会自动生成服务单。
      </p>
      <p v-else-if="localSubmitted" class="result-tip">
        {{
          payChannel === 'MOCK'
            ? '模拟支付单已创建，用手机扫码后在收银台点“确认支付”。'
            : '线下收款单已创建，客户付款到账后在订单详情点“确认收款”。'
        }}
      </p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { MessagePlugin } from 'tdesign-vue-next'
import { getCustomList, getAddressByUser } from '@/api/custom'
import { regionOpenList, serviceList } from '@/api/service'
import { placeOperationOrder, payOperationOrder } from '@/api/order'

const router = useRouter()

const formRef = ref()
const submitting = ref(false)
const paying = ref(false)
// 代客支付的渠道：微信/支付宝走线上（测试模式下为沙箱直通），线下收款走现金/对公转账链路
const payChannel = ref<'WECHAT_PAY' | 'ALI_PAY' | 'MOCK' | 'OFFLINE'>('WECHAT_PAY')
const serveLoading = ref(false)
const addressLoading = ref(false)

const customerOptions = ref<Array<{ label: string; value: string }>>([])
const regionOptions = ref<Array<{ label: string; value: string }>>([])
const serveOptions = ref<Array<{ label: string; value: string }>>([])
const addressOptions = ref<Array<{ label: string; value: string }>>([])

const formData = reactive({
  consumerUserId: null as any,
  regionId: null as any,
  serveId: null as any,
  addressBookId: null as any,
  serveStartTime: '' as any,
  purNum: 1
})

const rules = {
  consumerUserId: [
    { required: true, message: '请选择下单客户', type: 'error' as const }
  ],
  regionId: [{ required: true, message: '请选择服务区域', type: 'error' as const }],
  serveId: [{ required: true, message: '请选择服务', type: 'error' as const }],
  addressBookId: [{ required: true, message: '请选择服务地址', type: 'error' as const }],
  serveStartTime: [{ required: true, message: '请选择预约时间', type: 'error' as const }]
}

const result = reactive({
  orderId: '' as any,
  payStatus: 0,
  payChannel: '',
  tradingOrderNo: '' as any,
  customerName: ''
})
// 线下收款/模拟支付提交后会生成交易单但订单仍待支付：没有可调的线上支付动作，按钮不应再点
const localSubmitted = computed(
  () =>
    (payChannel.value === 'OFFLINE' || payChannel.value === 'MOCK') &&
    !!result.tradingOrderNo
)
const customerLabel = (item: any) => {
  const name = item.nickname || item.name || '未命名客户'
  const phone = item.phone ? ` · ${item.phone}` : ''
  return `${name}${phone}`
}

const addressLabel = (item: any) => {
  const region = `${item.province || ''}${item.city || ''}${item.county || ''}`
  return `${item.name || ''} ${item.phone || ''} ${region}${
    item.address || ''
  }`.trim()
}

// request 层对 POST 返回业务包、对 PUT/PATCH 返回原生响应，这里统一成 { code, msg, data }
const unwrap = (raw: any) => {
  if (raw && typeof raw === 'object' && raw.code !== undefined) return raw
  if (
    raw &&
    typeof raw === 'object' &&
    raw.data &&
    typeof raw.data === 'object' &&
    raw.data.code !== undefined
  ) {
    return raw.data
  }
  return raw || {}
}

// 客户一次性拉取（运营代客下单量级小，本地过滤即可；客户量大时改远程搜索）
const loadCustomers = async () => {
  try {
    const res: any = await getCustomList({ pageNo: 1, pageSize: 100 } as any)
    const list = res?.list || res?.data?.list || []
    customerOptions.value = list.map((item: any) => ({
      label: customerLabel(item),
      value: String(item.id)
    }))
  } catch (e) {
    MessagePlugin.error('客户列表加载失败，请刷新重试')
  }
}

const loadRegions = async () => {
  try {
    const res: any = await regionOpenList()
    const list = res?.list || res?.data || []
    regionOptions.value = list.map((item: any) => ({
      label: item.name,
      value: String(item.id)
    }))
  } catch (e) {
    MessagePlugin.error('区域列表加载失败，请刷新重试')
  }
}

const loadServes = async (regionId: string) => {
  if (!regionId) {
    serveOptions.value = []
    return
  }
  serveLoading.value = true
  try {
    const res: any = await serviceList({ regionId, pageNo: 1, pageSize: 100 } as any)
    const list = res?.list || res?.data?.list || []
    serveOptions.value = list
      .filter((item: any) => Number(item.saleStatus) === 2)
      .map((item: any) => ({
        label: `${item.serveTypeName || ''} / ${item.serveItemName || ''}（¥${
          item.price
        }）`,
        value: String(item.id)
      }))
    if (!serveOptions.value.length) {
      MessagePlugin.warning('该区域暂无已上架服务，请先在服务管理里上架')
    }
  } catch (e) {
    MessagePlugin.error('服务列表加载失败，请稍后重试')
  } finally {
    serveLoading.value = false
  }
}

const loadAddresses = async (userId: string) => {
  if (!userId) {
    addressOptions.value = []
    return
  }
  addressLoading.value = true
  try {
    const res: any = await getAddressByUser(userId)
    const list = res?.list || res?.data || []
    addressOptions.value = list.map((item: any) => ({
      label: addressLabel(item),
      value: String(item.id)
    }))
    if (!addressOptions.value.length) {
      MessagePlugin.warning('该客户还没有服务地址，请先在客户端新增地址')
    }
  } catch (e) {
    MessagePlugin.error('地址加载失败，请稍后重试')
  } finally {
    addressLoading.value = false
  }
}

const handleRegionChange = (value: any) => {
  formData.serveId = null
  loadServes(value)
}

const handleCustomerChange = (value: any) => {
  formData.addressBookId = null
  const item = customerOptions.value.find((c) => c.value === value)
  result.customerName = item ? item.label : ''
  loadAddresses(value)
}

const handleSubmit = async ({ validateResult }: any) => {
  if (validateResult !== true) return
  submitting.value = true
  try {
    const res: any = unwrap(
      await placeOperationOrder({
        consumerUserId: String(formData.consumerUserId),
        serveId: String(formData.serveId),
        addressBookId: String(formData.addressBookId),
        serveStartTime: formData.serveStartTime,
        purNum: formData.purNum
      } as any)
    )
    if (Number(res?.code) !== 200) throw new Error(res?.msg || '下单失败')
    result.orderId = String(res?.data?.id || '')
    if (!result.orderId) throw new Error('下单失败，未返回订单号')
    result.payStatus = 0
    result.payChannel = ''
    MessagePlugin.success(`订单已生成：${result.orderId}`)
  } catch (e: any) {
    MessagePlugin.error(e?.message || '下单失败，请检查客户地址与服务是否可用')
  } finally {
    submitting.value = false
  }
}

const handlePay = async () => {
  paying.value = true
  try {
    const res: any = unwrap(
      await payOperationOrder(result.orderId, {
        tradingChannel: payChannel.value
      })
    )
    if (Number(res?.code) !== 200) throw new Error(res?.msg || '支付失败')
    const data = res?.data || {}
    result.payStatus = data?.payStatus ?? 4
    result.payChannel = data?.tradingChannel || ''
    result.tradingOrderNo = data?.tradingOrderNo || ''
    if (payChannel.value === 'OFFLINE') {
      MessagePlugin.success('线下收款单已创建，到账后在订单详情点“确认收款”')
    } else if (payChannel.value === 'MOCK') {
      MessagePlugin.success('模拟支付单已创建，请扫码完成模拟支付')
    } else {
      MessagePlugin.success('模拟支付成功，订单已进入派单')
    }
  } catch (e: any) {
    MessagePlugin.error(e?.message || '支付失败，请稍后重试')
  } finally {
    paying.value = false
  }
}

const handleViewOrder = () => {
  router.push(`/order/orderList/orderDetail/${result.orderId}`)
}

const handleCreateAgain = () => {
  result.orderId = ''
  result.payStatus = 0
  result.payChannel = ''
}

const handleReset = () => {
  formRef.value?.reset()
  serveOptions.value = []
  addressOptions.value = []
  result.orderId = ''
  result.payStatus = 0
  result.payChannel = ''
  result.customerName = ''
}

onMounted(async () => {
  await Promise.all([loadCustomers(), loadRegions()])
})
</script>

<style scoped lang="less">
.create-order {
  display: flex;
  flex-direction: column;
  gap: var(--space-5);
  min-height: 100%;
  padding: var(--space-4);
  background: var(--surface-page);
}

.panel {
  padding: var(--space-4);
  background: var(--surface-card);
  border: 1px solid var(--line);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-card);
}

.panel-head {
  margin-bottom: var(--space-5);
}

.panel-title {
  margin: 0;
  color: var(--text-title);
  font-size: 16px;
  font-weight: 600;
  line-height: 24px;
}

.panel-desc {
  margin: var(--space-2) 0 0;
  color: var(--text-caption);
  font-size: 13px;
  line-height: 20px;
}

.order-form {
  max-width: 720px;
}

.full-width {
  width: 100%;
}

.result-line {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: var(--space-2);
  margin-bottom: var(--space-2);
}

.result-label {
  color: var(--text-caption);
  font-size: 13px;
}

.result-value {
  color: var(--text-title);
  font-size: 14px;
  font-weight: 600;
}

.result-actions {
  margin-top: var(--space-5);
}

.result-tip {
  margin: var(--space-3) 0 0;
  color: var(--text-caption);
  font-size: 13px;
  line-height: 20px;
}
</style>
