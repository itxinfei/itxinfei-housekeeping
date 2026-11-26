<!-- 人工指派服务者/机构弹窗：异常订单池与派单管理共用 -->
<template>
  <t-dialog
    :visible="visible"
    header="人工指派服务者/机构"
    width="860px"
    :footer="false"
    @close="close"
  >
    <div class="assign-body">
      <t-form :data="form" :label-width="96" class="assign-search">
        <t-form-item label="服务方类型：">
          <t-radio-group v-model="form.serveProviderType">
            <t-radio :value="2">服务人员（个体）</t-radio>
            <t-radio :value="3">机构</t-radio>
          </t-radio-group>
        </t-form-item>
        <t-form-item label="名称：">
          <t-input
            v-model="form.name"
            placeholder="服务人员姓名 / 企业名称"
            clearable
          />
        </t-form-item>
        <t-form-item label="手机号：">
          <t-input
            v-model="form.phone"
            placeholder="按手机号检索"
            clearable
          />
        </t-form-item>
        <t-form-item label=" " :label-width="96">
          <t-button theme="primary" variant="outline" @click="queryProviders">
            查询服务方
          </t-button>
        </t-form-item>
      </t-form>
      <base-table-list
        :columns="providerColumns"
        :list-data="providerList"
        :loading="providerLoading"
        row-key="id"
        :with-sort="false"
        min-height="auto"
        empty-text="请输入条件后查询服务方"
      >
        <template #canPickUp="{ row }">
          <span>{{ row.canPickUp === 1 ? '接单中' : '休息中' }}</span>
        </template>
        <template #op="{ row }">
          <t-link theme="primary" @click="chooseProvider(row)">选择</t-link>
        </template>
      </base-table-list>
      <div class="assign-selected">
        已选：<span class="assign-selected-name">{{
          selectedProvider
            ? `${selectedProvider.name}（${selectedProvider.phone}）`
            : '未选择'
        }}</span>
      </div>
      <t-textarea
        v-model="form.remark"
        :maxlength="200"
        placeholder="指派备注（选填）"
        clearable
      />
      <div class="assign-footer">
        <t-button variant="outline" @click="close">取消</t-button>
        <t-button
          theme="primary"
          :loading="submitting"
          @click="confirmAssign"
        >
          确定指派
        </t-button>
      </div>
    </div>
  </t-dialog>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import { assignExceptionOrder } from '@/api/order'
import { servicePersonList, serviceInstitutionList } from '@/api/service'
import BaseTableList from '@/components/baseTableList/index.vue'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  ordersId: {
    type: Number,
    default: null
  }
})

const emit = defineEmits(['update:visible', 'success'])

const form = ref({
  serveProviderType: 2,
  name: '',
  phone: '',
  remark: ''
})
const providerList = ref<any[]>([])
const providerLoading = ref(false)
const selectedProvider = ref<any>(null)
const submitting = ref(false)

const providerColumns = [
  { colKey: 'id', title: '编号', width: 100 },
  { colKey: 'name', title: '名称', minWidth: 180, ellipsis: true },
  { colKey: 'phone', title: '手机号', width: 130 },
  { colKey: 'cityName', title: '城市', width: 110 },
  { colKey: 'canPickUp', title: '接单状态', width: 100, cell: 'canPickUp' },
  { colKey: 'op', title: '操作', width: 80, cell: 'op' }
]

function isSuccess(res: any) {
  return (res?.code ?? res?.data?.code) === 200
}

watch(
  () => props.visible,
  (val) => {
    if (!val) return
    form.value = {
      serveProviderType: 2,
      name: '',
      phone: '',
      remark: ''
    }
    providerList.value = []
    selectedProvider.value = null
  }
)

function close() {
  emit('update:visible', false)
}

async function queryProviders() {
  providerLoading.value = true
  try {
    const api =
      form.value.serveProviderType === 2
        ? servicePersonList
        : serviceInstitutionList
    const res = await api({
      name: form.value.name,
      phone: form.value.phone,
      pageNo: 1,
      pageSize: 20
    })
    if (isSuccess(res)) {
      providerList.value = res.data?.list || []
      if (!providerList.value.length) {
        MessagePlugin.info('未查询到符合条件的服务方')
      }
    } else {
      MessagePlugin.error(res?.msg || '查询失败')
    }
  } catch (e) {
    console.error(e)
    MessagePlugin.error('查询失败')
  } finally {
    providerLoading.value = false
  }
}

function chooseProvider(row: any) {
  selectedProvider.value = row
}

async function confirmAssign() {
  if (!props.ordersId) {
    MessagePlugin.warning('订单信息缺失，请关闭后重试')
    return
  }
  if (!selectedProvider.value) {
    MessagePlugin.warning('请先选择服务方')
    return
  }
  submitting.value = true
  try {
    const res = await assignExceptionOrder({
      ordersId: props.ordersId,
      serveProviderId: selectedProvider.value.id,
      serveProviderType: form.value.serveProviderType,
      remark: form.value.remark
    })
    if (isSuccess(res)) {
      MessagePlugin.success('指派成功')
      emit('update:visible', false)
      emit('success')
    } else {
      MessagePlugin.error(res?.msg || '指派失败')
    }
  } catch (e) {
    console.error(e)
    MessagePlugin.error('指派失败')
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="less" scoped>
.assign-body {
  padding: 0 var(--space-2);
}
.assign-search {
  margin-bottom: var(--space-3);
}
.assign-selected {
  margin-top: var(--space-3);
  color: var(--text-placeholder);
}
.assign-selected-name {
  font-weight: 600;
  color: var(--text-title);
}
.assign-footer {
  display: flex;
  justify-content: flex-end;
  gap: var(--space-3);
  margin-top: var(--space-4);
}
</style>
