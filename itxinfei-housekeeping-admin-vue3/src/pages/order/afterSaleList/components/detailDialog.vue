<!-- 售后工单详情与处理弹窗 -->
<template>
  <t-dialog
    v-model:visible="formVisible"
    :header="title"
    :width="720"
    :footer="false"
    top="8vh"
    :on-close="onClickCloseBtn"
  >
    <template v-if="detail" #body>
      <div class="body">
        <div class="card">
          <div class="tagBox">
            <div class="leftBox">
              <div class="tag">
                <span class="label">工单号</span
                ><span class="item">{{ detail.ticketNo || '-' }}</span>
              </div>
              <div class="tag">
                <span class="label">订单编号</span
                ><span class="item">{{ detail.ordersCode || '-' }}</span>
              </div>
              <div class="tag">
                <span class="label">类型</span>
                <span class="item">{{
                  detail.typeDesc || typeLabel(detail.type)
                }}</span>
              </div>
              <div class="tag">
                <span class="label">状态</span>
                <span class="item">{{
                  detail.statusDesc || statusLabel(detail.status)
                }}</span>
              </div>
              <div class="tag">
                <span class="label">优先级</span>
                <span class="item">{{ priorityLabel(detail.priority) }}</span>
              </div>
              <div class="tag">
                <span class="label">创建时间</span
                ><span class="item">{{ formatTime(detail.createTime) }}</span>
              </div>
            </div>
            <div class="rightBox">
              <div class="tag">
                <span class="label">期望处理</span>
                <span class="item">{{ expectLabel(detail.expectType) }}</span>
              </div>
              <div class="tag">
                <span class="label">受理人</span
                ><span class="item">{{ detail.handlerName || '-' }}</span>
              </div>
              <div class="tag">
                <span class="label">首次响应</span
                ><span class="item">{{
                  formatTime(detail.firstResponseAt)
                }}</span>
              </div>
              <div class="tag">
                <span class="label">结案结论</span>
                <span class="item">{{
                  closeResultLabel(detail.closeResult)
                }}</span>
              </div>
              <div class="tag">
                <span class="label">补偿金额</span>
                <span class="item">{{
                  detail.compensateAmount != null
                    ? detail.compensateAmount + ' 元'
                    : '-'
                }}</span>
              </div>
              <div class="tag">
                <span class="label">结案时间</span
                ><span class="item">{{ formatTime(detail.closedAt) }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="card">
          <div class="sectionTitle">工单标题</div>
          <div class="contentText">{{ detail.title || '-' }}</div>
          <div class="sectionTitle">问题描述</div>
          <div class="contentText">{{ detail.content || '-' }}</div>
          <div class="sectionTitle">凭证图片</div>
          <t-image-viewer
            v-if="imageList.length"
            :images="imageList"
            class="imgList"
          />
          <div v-else class="contentText">-</div>
        </div>

        <div v-if="detail.handlerNote" class="card">
          <div class="sectionTitle">受理人回复</div>
          <div class="contentText">{{ detail.handlerNote }}</div>
        </div>

        <div v-if="detail.refundNo || detail.insurancePolicyNo" class="card">
          <div class="sectionTitle">资金 / 保障凭证</div>
          <div class="tagBox">
            <div class="leftBox">
              <div class="tag">
                <span class="label">退款单号</span
                ><span class="item">{{ detail.refundNo || '-' }}</span>
              </div>
            </div>
            <div class="rightBox">
              <div class="tag">
                <span class="label">保障单号</span
                ><span class="item">{{ detail.insurancePolicyNo || '-' }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 操作区 -->
        <div v-if="canOperate" class="op">
          <template v-if="mode === 'idle'">
            <button v-if="detail.status === 0" class="bt" @click="handleAccept">
              受理
            </button>
            <template v-if="detail.status === 1 || detail.status === 2">
              <button class="bt-grey" @click="enterReply">回复</button>
              <button class="bt" @click="enterResolve">结案</button>
            </template>
          </template>

          <!-- 回复表单 -->
          <div v-else-if="mode === 'reply'" class="formPanel">
            <t-form :data="replyForm" :label-width="90">
              <t-form-item label="回复内容：">
                <t-textarea
                  v-model="replyForm.note"
                  :maxlength="1000"
                  :autosize="{ minRows: 3, maxRows: 6 }"
                  placeholder="请填写回复内容"
                />
              </t-form-item>
              <t-form-item label="索要材料：">
                <t-switch v-model="replyForm.needSupplement" />
                <span class="hint">开启后工单转待客户补充</span>
              </t-form-item>
            </t-form>
            <div class="opBtns">
              <button class="bt-grey" @click="cancelForm">取消</button>
              <button class="bt" :loading="submitting" @click="submitReply">
                提交回复
              </button>
            </div>
          </div>

          <!-- 结案表单 -->
          <div v-else-if="mode === 'resolve'" class="formPanel">
            <t-form :data="resolveForm" :label-width="90">
              <t-form-item label="结案结论：">
                <t-select
                  v-model="resolveForm.closeResult"
                  :options="CLOSE_RESULT"
                  placeholder="请选择"
                  clearable
                />
              </t-form-item>
              <t-form-item
                v-if="resolveForm.closeResult === 2"
                label="退款单号："
              >
                <t-input
                  v-model="resolveForm.refundNo"
                  placeholder="先走既有退款流程，填写退款单号"
                />
              </t-form-item>
              <t-form-item
                v-if="resolveForm.closeResult === 3"
                label="补偿金额："
              >
                <t-input-number
                  v-model="resolveForm.compensateAmount"
                  :min="0"
                  :step="0.01"
                  class="amount-input"
                  placeholder="补偿金额（元）"
                />
              </t-form-item>
              <t-form-item label="结案说明：">
                <t-textarea
                  v-model="resolveForm.remark"
                  :maxlength="1000"
                  :autosize="{ minRows: 3, maxRows: 6 }"
                  placeholder="请填写结案说明"
                />
              </t-form-item>
            </t-form>
            <div class="opBtns">
              <button class="bt-grey" @click="cancelForm">取消</button>
              <button class="bt" :loading="submitting" @click="submitResolve">
                提交结案
              </button>
            </div>
          </div>
        </div>
      </div>
    </template>
  </t-dialog>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import {
  getAfterSaleTicketDetail,
  acceptAfterSaleTicket,
  replyAfterSaleTicket,
  resolveAfterSaleTicket
} from '@/api/afterSale'
import {
  CLOSE_RESULT,
  EXPECT_TYPE,
  PRIORITY,
  statusLabel,
  typeLabel
} from '../constants'
import { formatDateTimeToDateTimeString } from '@/utils/date'

const props = defineProps({
  visible: { type: Boolean, default: false },
  data: { type: Object, default: () => ({}) },
  title: { type: String, default: '售后工单详情' }
})

const emit: Function = defineEmits(['handleClose', 'fetchData'])

const formVisible = ref(false)
const detail = ref<any>(null)
const submitting = ref(false)
const mode = ref<'idle' | 'reply' | 'resolve'>('idle')

const replyForm = ref({ note: '', needSupplement: false })
const resolveForm = ref({
  closeResult: null,
  compensateAmount: null,
  refundNo: '',
  remark: ''
})

const imageList = computed(() =>
  (detail.value?.imageUrls || []).filter(Boolean)
)

const canOperate = computed(() => {
  const s = detail.value?.status
  return s === 0 || s === 1 || s === 2
})

const CLOSE_MAP = Object.fromEntries(
  CLOSE_RESULT.map((i) => [i.value, i.label])
)
const EXPECT_MAP = Object.fromEntries(
  EXPECT_TYPE.map((i) => [i.value, i.label])
)
const PRIORITY_MAP = Object.fromEntries(PRIORITY.map((i) => [i.value, i.label]))

function closeResultLabel(v) {
  return v == null ? '-' : CLOSE_MAP[v] ?? '-'
}
function expectLabel(v) {
  return v == null ? '-' : EXPECT_MAP[v] ?? '-'
}
function priorityLabel(v) {
  return v == null ? '-' : PRIORITY_MAP[v] ?? '-'
}
function formatTime(t) {
  return t ? formatDateTimeToDateTimeString(new Date(t)) : '-'
}

async function loadDetail(id) {
  try {
    const res = await getAfterSaleTicketDetail(id)
    if (res.code === 200) {
      detail.value = res.data
    }
  } catch (err) {
    console.error(err)
  }
}

watch(
  () => props.visible,
  (val) => {
    formVisible.value = val
    mode.value = 'idle'
    replyForm.value = { note: '', needSupplement: false }
    resolveForm.value = {
      closeResult: null,
      compensateAmount: null,
      refundNo: '',
      remark: ''
    }
    if (val && props.data?.id) {
      loadDetail(props.data.id)
    }
  }
)

const onClickCloseBtn = () => {
  formVisible.value = false
  emit('handleClose')
}

function enterReply() {
  mode.value = 'reply'
}
function enterResolve() {
  mode.value = 'resolve'
}
function cancelForm() {
  mode.value = 'idle'
}

async function handleAccept() {
  submitting.value = true
  try {
    const res = await acceptAfterSaleTicket(detail.value.id)
    if (res.code === 200) {
      MessagePlugin.success('已受理')
      mode.value = 'idle'
      await loadDetail(detail.value.id)
      emit('fetchData')
    } else {
      MessagePlugin.error(res.msg || res.message || '受理失败')
    }
  } catch (err) {
    console.error(err)
    MessagePlugin.error('受理失败')
  } finally {
    submitting.value = false
  }
}

async function submitReply() {
  if (!replyForm.value.note.trim()) {
    MessagePlugin.error('请填写回复内容')
    return
  }
  submitting.value = true
  try {
    const res = await replyAfterSaleTicket(detail.value.id, {
      note: replyForm.value.note.trim(),
      needSupplement: replyForm.value.needSupplement
    })
    if (res.code === 200) {
      MessagePlugin.success('回复成功')
      mode.value = 'idle'
      await loadDetail(detail.value.id)
      emit('fetchData')
    } else {
      MessagePlugin.error(res.msg || res.message || '回复失败')
    }
  } catch (err) {
    console.error(err)
    MessagePlugin.error('回复失败')
  } finally {
    submitting.value = false
  }
}

async function submitResolve() {
  if (resolveForm.value.closeResult == null) {
    MessagePlugin.error('请选择结案结论')
    return
  }
  if (
    resolveForm.value.closeResult === 2 &&
    !resolveForm.value.refundNo?.trim()
  ) {
    MessagePlugin.error('退款结案请填写退款单号')
    return
  }
  if (
    resolveForm.value.closeResult === 3 &&
    (resolveForm.value.compensateAmount == null ||
      resolveForm.value.compensateAmount <= 0)
  ) {
    MessagePlugin.error('补偿金额必须大于 0')
    return
  }
  submitting.value = true
  try {
    const res = await resolveAfterSaleTicket(detail.value.id, {
      closeResult: resolveForm.value.closeResult,
      compensateAmount: resolveForm.value.compensateAmount,
      refundNo: resolveForm.value.refundNo?.trim(),
      remark: resolveForm.value.remark?.trim()
    })
    if (res.code === 200) {
      MessagePlugin.success('结案成功')
      mode.value = 'idle'
      await loadDetail(detail.value.id)
      emit('fetchData')
    } else {
      MessagePlugin.error(res.msg || res.message || '结案失败')
    }
  } catch (err) {
    console.error(err)
    MessagePlugin.error('结案失败')
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="less" scoped>
// 结案补偿金额输入框宽度（原为模板内联样式）
.amount-input {
  width: var(--input-num-width);
}

.body {
  padding: 0 var(--space-6);
  margin-top: var(--space-5);
  margin-bottom: var(--space-5);
  max-height: 540px;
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
    &:last-child {
      margin-bottom: 0;
    }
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
  .imgList {
    display: flex;
    flex-wrap: wrap;
    gap: var(--space-2);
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
    .hint {
      margin-left: var(--space-3);
      font-size: var(--font-xs);
      color: var(--text-placeholder);
    }
  }
}
</style>
