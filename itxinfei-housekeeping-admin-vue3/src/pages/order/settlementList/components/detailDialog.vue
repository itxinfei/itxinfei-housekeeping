<!-- 结算单详情与运营处理弹窗 -->
<template>
  <t-dialog
    v-model:visible="formVisible"
    :header="title"
    :width="820"
    :footer="false"
    top="6vh"
    :on-close="onClickCloseBtn"
  >
    <template v-if="detail" #body>
      <div class="body">
        <div class="card">
          <div class="tagBox">
            <div class="leftBox">
              <div class="tag">
                <span class="label">结算单号</span
                ><span class="item">{{ settlement.settlementNo || '-' }}</span>
              </div>
              <div class="tag">
                <span class="label">主体类型</span
                ><span class="item">{{
                  subjectLabel(settlement.subjectType)
                }}</span>
              </div>
              <div class="tag">
                <span class="label">城市编码</span
                ><span class="item">{{ settlement.cityCode || '-' }}</span>
              </div>
              <div class="tag">
                <span class="label">结算周期</span>
                <span class="item"
                  >{{ settlement.periodStart ?? '-' }} ~
                  {{ settlement.periodEnd ?? '-' }}</span
                >
              </div>
              <div class="tag">
                <span class="label">订单数</span
                ><span class="item">{{ settlement.orderCount ?? 0 }}</span>
              </div>
              <div class="tag">
                <span class="label">状态</span>
                <span class="item">{{ statusLabel(settlement.status) }}</span>
              </div>
            </div>
            <div class="rightBox">
              <div class="tag">
                <span class="label">佣金基数</span
                ><span class="item"
                  >{{ formatAmount(settlement.grossAmount) }} 元</span
                >
              </div>
              <div class="tag">
                <span class="label">佣金合计</span
                ><span class="item"
                  >{{ formatAmount(settlement.commissionAmount) }} 元</span
                >
              </div>
              <div class="tag">
                <span class="label">退款扣回</span
                ><span class="item"
                  >{{ formatAmount(settlement.refundAmount) }} 元</span
                >
              </div>
              <div class="tag">
                <span class="label">违规罚金</span
                ><span class="item"
                  >{{ formatAmount(settlement.penaltyAmount) }} 元</span
                >
              </div>
              <div class="tag">
                <span class="label">人工调整</span
                ><span class="item"
                  >{{ formatAmount(settlement.adjustAmount) }} 元</span
                >
              </div>
              <div class="tag">
                <span class="label">应结净额</span>
                <span class="item net-amount"
                  >{{ formatAmount(settlement.netAmount) }} 元</span
                >
              </div>
            </div>
          </div>
        </div>

        <div class="card">
          <div class="tagBox">
            <div class="leftBox">
              <div class="tag">
                <span class="label">平台补贴</span
                ><span class="item"
                  >{{ formatAmount(settlement.platformSubsidy) }} 元</span
                >
              </div>
              <div class="tag">
                <span class="label">券分摊额</span
                ><span class="item"
                  >{{ formatAmount(settlement.couponShare) }} 元</span
                >
              </div>
              <div class="tag">
                <span class="label">结转下期</span
                ><span class="item"
                  >{{ formatAmount(settlement.carryForward) }} 元</span
                >
              </div>
            </div>
            <div class="rightBox">
              <div class="tag">
                <span class="label">确认时间</span
                ><span class="item">{{
                  formatDate(settlement.confirmAt)
                }}</span>
              </div>
              <div class="tag">
                <span class="label">确认人</span
                ><span class="item">{{ settlement.confirmBy || '-' }}</span>
              </div>
              <div class="tag">
                <span class="label">打款时间</span
                ><span class="item">{{ formatDate(settlement.payAt) }}</span>
              </div>
              <div class="tag">
                <span class="label">凭证号</span
                ><span class="item">{{ settlement.payVoucher || '-' }}</span>
              </div>
              <div class="tag">
                <span class="label">打款操作人</span
                ><span class="item">{{ settlement.payOperator || '-' }}</span>
              </div>
            </div>
          </div>
          <div v-if="settlement.disputeReason" class="disputeReason">
            <div class="sectionTitle">异议原因</div>
            <div class="contentText">{{ settlement.disputeReason }}</div>
          </div>
        </div>

        <div class="card">
          <div class="sectionTitle">结算明细</div>
          <base-table-list
            :columns="ITEM_COLUMNS"
            :list-data="items"
            row-key="id"
            min-height="auto"
            :with-sort="false"
            empty-text="暂无明细"
          ></base-table-list>
        </div>

        <!-- 操作区 -->
        <div v-if="mode === 'idle'" class="op">
          <template v-if="canAdjust">
            <button class="bt-grey" @click="enterAdjust">人工调整</button>
          </template>
          <template v-if="canDispute">
            <button class="bt-grey" @click="enterDispute">处理异议</button>
          </template>
          <template v-if="canPay">
            <button class="bt" @click="enterPay">打款登记</button>
          </template>
          <template v-if="canArchive">
            <button class="bt" @click="handleArchive">归档</button>
          </template>
        </div>

        <!-- 人工调整表单 -->
        <div v-else-if="mode === 'adjust'" class="formPanel">
          <t-form :data="adjustForm" :label-width="90">
            <t-form-item label="调整金额：">
              <t-input-number
                v-model="adjustForm.adjustAmount"
                :step="0.01"
                :precision="2"
                class="amount-input"
                placeholder="可为负，单位元"
              />
            </t-form-item>
            <t-form-item label="调整原因：">
              <t-textarea
                v-model="adjustForm.reason"
                :maxlength="500"
                :autosize="{ minRows: 3, maxRows: 6 }"
                placeholder="必填，说明调整依据"
              />
            </t-form-item>
          </t-form>
          <div class="opBtns">
            <button class="bt-grey" @click="cancelForm">取消</button>
            <button class="bt" :loading="submitting" @click="submitAdjust">
              提交调整
            </button>
          </div>
        </div>

        <!-- 打款登记表单 -->
        <div v-else-if="mode === 'pay'" class="formPanel">
          <t-form :data="payForm" :label-width="90">
            <t-form-item label="应结净额：">
              <span class="readonly-amount"
                >{{ formatAmount(settlement.netAmount) }} 元</span
              >
            </t-form-item>
            <t-form-item label="本次打款：">
              <t-input-number
                v-model="payForm.payAmount"
                :step="0.01"
                :precision="2"
                class="amount-input"
                placeholder="须等于应结净额"
              />
            </t-form-item>
            <t-form-item label="凭证号：">
              <t-input
                v-model="payForm.payVoucher"
                placeholder="线下付款凭证号，不可重复"
              />
            </t-form-item>
            <t-form-item label="打款时间：">
              <t-input
                v-model="payForm.payAt"
                placeholder="YYYY-MM-DD HH:mm:ss"
              />
            </t-form-item>
            <t-form-item label="操作人：">
              <t-input v-model="payForm.payOperator" placeholder="打款操作人" />
            </t-form-item>
          </t-form>
          <div class="opBtns">
            <button class="bt-grey" @click="cancelForm">取消</button>
            <button class="bt" :loading="submitting" @click="submitPay">
              提交登记
            </button>
          </div>
        </div>

        <!-- 异议处理表单 -->
        <div v-else-if="mode === 'dispute'" class="formPanel">
          <t-form :data="disputeForm" :label-width="90">
            <t-form-item label="处理结论：">
              <t-radio-group v-model="disputeForm.accepted">
                <t-radio :value="true">认可异议，回待确认</t-radio>
                <t-radio :value="false">驳回异议，维持有异议</t-radio>
              </t-radio-group>
            </t-form-item>
            <t-form-item label="处理回复：">
              <t-textarea
                v-model="disputeForm.reply"
                :maxlength="500"
                :autosize="{ minRows: 3, maxRows: 6 }"
                placeholder="必填，告知主体处理结论"
              />
            </t-form-item>
          </t-form>
          <div class="opBtns">
            <button class="bt-grey" @click="cancelForm">取消</button>
            <button class="bt" :loading="submitting" @click="submitDispute">
              提交处理
            </button>
          </div>
        </div>
      </div>
    </template>
  </t-dialog>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import BaseTableList from '@/components/baseTableList/index.vue'
import {
  getSettlementDetail,
  paySettlement,
  adjustSettlement,
  archiveSettlement,
  resolveSettlementDispute
} from '@/api/settlement'
import {
  statusLabel,
  subjectLabel,
  itemTypeLabel,
  formatAmount,
  formatDate
} from '../constants'

const props = defineProps({
  visible: { type: Boolean, default: false },
  data: { type: Object, default: () => ({}) },
  title: { type: String, default: '结算单详情' }
})

const emit: Function = defineEmits(['handleClose', 'fetchData'])

const formVisible = ref(false)
const detail = ref<any>(null)
const submitting = ref(false)
const mode = ref<'idle' | 'adjust' | 'pay' | 'dispute'>('idle')

const settlement = ref<any>({})
const items = ref<any[]>([])

const adjustForm = ref({ adjustAmount: null, reason: '' })
const payForm = ref({
  payAmount: null,
  payVoucher: '',
  payAt: '',
  payOperator: ''
})
const disputeForm = ref({ accepted: false, reply: '' })

const ITEM_COLUMNS = [
  {
    title: '明细类型',
    width: 110,
    minWidth: '110px',
    colKey: 'itemType',
    cell: (h, { row }) => h('span', itemTypeLabel(row.itemType))
  },
  {
    title: '佣金基数',
    width: 120,
    minWidth: '120px',
    colKey: 'gross',
    cell: (h, { row }) => h('span', formatAmount(row.gross))
  },
  {
    title: '佣金率',
    width: 100,
    minWidth: '100px',
    colKey: 'commissionRate',
    cell: (h, { row }) => h('span', row.commissionRate ?? '-')
  },
  {
    title: '佣金',
    width: 110,
    minWidth: '110px',
    colKey: 'commission',
    cell: (h, { row }) => h('span', formatAmount(row.commission))
  },
  {
    title: '本明细净额',
    width: 120,
    minWidth: '120px',
    colKey: 'net',
    cell: (h, { row }) => h('span', formatAmount(row.net))
  },
  {
    title: '备注',
    minWidth: '160px',
    colKey: 'remark',
    cell: (h, { row }) => h('span', row.remark || '-')
  },
  {
    title: '创建时间',
    width: 170,
    minWidth: '170px',
    colKey: 'createTime',
    cell: (h, { row }) => h('span', formatDate(row.createTime))
  }
]

const status = computed(() => settlement.value.status)
const canAdjust = computed(() => status.value === 2 || status.value === 6)
const canPay = computed(() => status.value === 3)
const canArchive = computed(() => status.value === 4)
const canDispute = computed(() => status.value === 6)

async function loadDetail(id) {
  try {
    const res = await getSettlementDetail(id)
    if (res.code === 200) {
      detail.value = res.data
      settlement.value = res.data.settlement || {}
      items.value = res.data.items || []
    } else {
      MessagePlugin.error(res.message || res.msg || '查询详情失败')
    }
  } catch (err) {
    console.error(err)
    MessagePlugin.error('查询详情失败')
  }
}

watch(
  () => props.visible,
  (val) => {
    formVisible.value = val
    mode.value = 'idle'
    adjustForm.value = { adjustAmount: null, reason: '' }
    payForm.value = {
      payAmount: null,
      payVoucher: '',
      payAt: '',
      payOperator: ''
    }
    disputeForm.value = { accepted: false, reply: '' }
    if (val && props.data?.id) {
      loadDetail(props.data.id)
    }
  }
)

const onClickCloseBtn = () => {
  formVisible.value = false
  emit('handleClose')
}

function enterAdjust() {
  mode.value = 'adjust'
}
function enterPay() {
  payForm.value.payAmount = settlement.value.netAmount
  mode.value = 'pay'
}
function enterDispute() {
  mode.value = 'dispute'
}
function cancelForm() {
  mode.value = 'idle'
}

async function submitAdjust() {
  if (
    adjustForm.value.adjustAmount === null ||
    adjustForm.value.adjustAmount === undefined
  ) {
    MessagePlugin.error('请填写调整金额')
    return
  }
  if (!adjustForm.value.reason?.trim()) {
    MessagePlugin.error('请填写调整原因')
    return
  }
  submitting.value = true
  try {
    const res = await adjustSettlement(settlement.value.id, {
      adjustAmount: adjustForm.value.adjustAmount,
      reason: adjustForm.value.reason.trim()
    })
    if (res.code === 200) {
      MessagePlugin.success('调整成功')
      mode.value = 'idle'
      await loadDetail(settlement.value.id)
      emit('fetchData')
    } else {
      MessagePlugin.error(res.message || '调整失败')
    }
  } catch (err) {
    console.error(err)
    MessagePlugin.error('调整失败')
  } finally {
    submitting.value = false
  }
}

async function submitPay() {
  if (
    payForm.value.payAmount === null ||
    payForm.value.payAmount === undefined
  ) {
    MessagePlugin.error('请填写本次打款金额')
    return
  }
  if (!payForm.value.payVoucher?.trim()) {
    MessagePlugin.error('请填写凭证号')
    return
  }
  if (!payForm.value.payAt?.trim()) {
    MessagePlugin.error('请填写打款时间')
    return
  }
  if (!payForm.value.payOperator?.trim()) {
    MessagePlugin.error('请填写打款操作人')
    return
  }
  submitting.value = true
  try {
    const res = await paySettlement(settlement.value.id, {
      payVoucher: payForm.value.payVoucher.trim(),
      payAt: payForm.value.payAt.trim(),
      payOperator: payForm.value.payOperator.trim(),
      payAmount: payForm.value.payAmount
    })
    if (res.code === 200) {
      MessagePlugin.success('打款登记成功')
      mode.value = 'idle'
      await loadDetail(settlement.value.id)
      emit('fetchData')
    } else {
      MessagePlugin.error(res.message || '打款登记失败')
    }
  } catch (err) {
    console.error(err)
    MessagePlugin.error('打款登记失败')
  } finally {
    submitting.value = false
  }
}

async function submitDispute() {
  if (!disputeForm.value.reply?.trim()) {
    MessagePlugin.error('请填写处理回复')
    return
  }
  submitting.value = true
  try {
    const res = await resolveSettlementDispute(settlement.value.id, {
      reply: disputeForm.value.reply.trim(),
      accepted: disputeForm.value.accepted
    })
    if (res.code === 200) {
      MessagePlugin.success('异议处理成功')
      mode.value = 'idle'
      await loadDetail(settlement.value.id)
      emit('fetchData')
    } else {
      MessagePlugin.error(res.message || '异议处理失败')
    }
  } catch (err) {
    console.error(err)
    MessagePlugin.error('异议处理失败')
  } finally {
    submitting.value = false
  }
}

async function handleArchive() {
  submitting.value = true
  try {
    const res = await archiveSettlement(settlement.value.id)
    if (res.code === 200) {
      MessagePlugin.success('归档成功')
      await loadDetail(settlement.value.id)
      emit('fetchData')
    } else {
      MessagePlugin.error(res.message || '归档失败')
    }
  } catch (err) {
    console.error(err)
    MessagePlugin.error('归档失败')
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="less" scoped>
.body {
  padding: 0 var(--space-6);
  margin-top: var(--space-5);
  margin-bottom: var(--space-5);
  max-height: 560px;
  overflow-y: auto;
  .card {
    padding: var(--space-4) 0;
    background: var(--color-white);
    border-bottom: 1px solid var(--line);
    &:last-child {
      border-bottom: none;
    }
  }
  .sectionTitle {
    font-size: var(--font-base);
    color: var(--text-body);
    margin-bottom: var(--space-2);
  }
  .contentText {
    font-size: var(--font-base);
    color: var(--text-title);
    margin-bottom: var(--space-4);
    line-height: 1.6;
  }
  .tagBox {
    display: flex;
    .leftBox,
    .rightBox {
      width: 50%;
    }
    .leftBox {
      border-right: 1px solid var(--line);
    }
    .rightBox {
      margin-left: 31.5px;
    }
    .tag {
      margin-bottom: var(--space-4);
      .label {
        width: 72px;
        display: inline-block;
        font-size: var(--font-base);
        color: var(--text-body);
        margin-right: var(--space-4);
      }
      .item {
        font-size: var(--font-base);
        color: var(--text-title);
      }
    }
  }
  .disputeReason {
    margin-top: var(--space-2);
  }
  .op {
    margin-top: var(--space-5);
    display: flex;
    justify-content: flex-end;
    gap: var(--space-3);
  }
  .formPanel {
    width: 100%;
    .opBtns {
      display: flex;
      justify-content: flex-end;
      gap: var(--space-3);
      margin-top: var(--space-4);
    }
  }
}
.readonly-amount {
  font-weight: 600;
}
.amount-input {
  width: 200px;
}
.net-amount {
  font-weight: 600;
}
</style>
