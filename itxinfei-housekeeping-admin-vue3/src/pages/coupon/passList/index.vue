<!-- 次卡：模板与发放 / 持有台账（MK-CARD-001、S3-A5） -->
<template>
  <div class="base-up-wapper bgTable">
    <!-- 视图切换 -->
    <t-radio-group
      v-model="activeView"
      variant="default-filled"
      class="view-switch"
    >
      <t-radio-button value="template">模板与发放</t-radio-button>
      <t-radio-button value="ledger">持有台账</t-radio-button>
    </t-radio-group>
    <!-- end -->
    <LedgerPanel v-if="activeView === 'ledger'" />
    <base-table-list
      v-else
      :columns="columns"
      :list-data="listData"
      :loading="loading"
      :with-sort="false"
      row-key="id"
    >
      <!-- 工具栏 -->
      <template #before>
        <div class="pass-toolbar">
          <span class="text-muted">
            支付暂缓期间次卡由运营手动发放；折扣率按模板快照计算（如 0.90 =
            九折）
          </span>
          <t-button theme="primary" @click="openAdd">新增模板</t-button>
        </div>
      </template>
      <template #discountRate="{ row }">
        <span>{{ formatDiscount(row.discountRate) }}</span>
      </template>
      <template #status="{ row }">
        <t-tag
          :theme="row.status === 1 ? 'success' : 'default'"
          variant="light"
        >
          {{ row.status === 1 ? '启用' : '禁用' }}
        </t-tag>
      </template>
      <template #createTime="{ row }">
        <span>{{ formatTime(row.createTime) }}</span>
      </template>
      <template #op="{ row }">
        <t-link theme="primary" @click="openGrant(row)">发放</t-link>
        <t-link theme="danger" class="delete-link" @click="handleDelete(row)"
          >删除</t-link
        >
      </template>
    </base-table-list>
  </div>
  <!-- 新增模板弹窗 -->
  <t-dialog
    :visible="addVisible"
    header="新增次卡模板"
    width="520px"
    @confirm="confirmAdd"
    @close="addVisible = false"
  >
    <t-form label-width="88px">
      <t-form-item label="名称">
        <t-input v-model="form.name" placeholder="如：10 次家电维修卡" clearable />
      </t-form-item>
      <t-form-item label="总次数">
        <t-input-number v-model="form.totalCount" :min="1" class="form-ctl" />
      </t-form-item>
      <t-form-item label="折扣率">
        <t-input-number
          v-model="form.discountRate"
          :min="0"
          :max="1"
          :step="0.01"
          class="form-ctl"
        />
        <span class="form-tip"
          >0.90 表示九折，优惠金额 = 订单金额 × (1 - 折扣率)</span
        >
      </t-form-item>
      <t-form-item label="有效天数">
        <t-input-number v-model="form.validDays" :min="1" class="form-ctl" />
      </t-form-item>
      <t-form-item label="状态">
        <t-select v-model="form.status" class="form-ctl">
          <t-option :value="1" label="启用" />
          <t-option :value="0" label="禁用" />
        </t-select>
      </t-form-item>
    </t-form>
  </t-dialog>
  <!-- end -->
  <!-- 发放弹窗 -->
  <t-dialog
    :visible="grantVisible"
    :header="`发放次卡 - ${currentTemplate.name || ''}`"
    width="640px"
    @confirm="confirmGrant"
    @close="grantVisible = false"
  >
    <div class="grant-search">
      <t-input
        v-model="userQuery.nickname"
        placeholder="用户昵称"
        clearable
        class="grant-input"
      />
      <t-input
        v-model="userQuery.phone"
        placeholder="手机号"
        clearable
        class="grant-input"
      />
      <t-button theme="primary" @click="fetchUsers">查询</t-button>
    </div>
    <base-table-list
      :columns="userColumns"
      :list-data="userList"
      :loading="userLoading"
      :with-sort="false"
      row-key="id"
    >
      <template #op="{ row }">
        <t-link theme="primary" @click="selectUser(row)">选择</t-link>
      </template>
    </base-table-list>
    <p class="grant-selected">
      已选用户：<span class="word-text">{{
        selectedUser.nickname || '未选择'
      }}</span>
    </p>
  </t-dialog>
  <!-- end -->
  <!-- 删除确认 -->
  <t-dialog
    :visible="deleteVisible"
    header="删除次卡模板"
    width="420px"
    @confirm="confirmDelete"
    @close="deleteVisible = false"
  >
    <p>
      确认删除模板「<span class="word-text">{{ currentTemplate.name }}</span
      >」？已发放的用户次卡不受影响。
    </p>
  </t-dialog>
  <!-- end -->
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import {
  getPassTemplateList,
  addPassTemplate,
  deletePassTemplate,
  grantPass
} from '@/api/pass'
import { getCustomList } from '@/api/custom'
import BaseTableList from '@/components/baseTableList/index.vue'
import LedgerPanel from './components/LedgerPanel.vue'

const activeView = ref<'template' | 'ledger'>('template')
const listData = ref<any[]>([])
const loading = ref(false)
const addVisible = ref(false)
const grantVisible = ref(false)
const deleteVisible = ref(false)
const currentId = ref<number | string>('')

const defaultForm = () => ({
  name: '',
  totalCount: 10,
  discountRate: 0.9,
  validDays: 30,
  status: 1
})
const form = ref(defaultForm())
const currentTemplate = ref<any>({})

const userQuery = ref<{ nickname: string; phone: string }>({
  nickname: '',
  phone: ''
})
const userList = ref<any[]>([])
const userLoading = ref(false)
const selectedUser = ref<any>({})

const columns = [
  { colKey: 'name', title: '名称', minWidth: 180, ellipsis: true },
  { colKey: 'totalCount', title: '总次数', width: 90 },
  { colKey: 'discountRate', title: '折扣率', width: 100, cell: 'discountRate' },
  { colKey: 'validDays', title: '有效天数', width: 100 },
  { colKey: 'status', title: '状态', width: 90, cell: 'status' },
  { colKey: 'createTime', title: '创建时间', width: 190, cell: 'createTime' },
  { colKey: 'op', title: '操作', width: 130, fixed: 'right', cell: 'op' }
]

const userColumns = [
  { colKey: 'nickname', title: '昵称', minWidth: 160, ellipsis: true },
  { colKey: 'phone', title: '手机号', width: 140 },
  { colKey: 'op', title: '操作', width: 90, cell: 'op' }
]

function formatTime(time: string | undefined) {
  if (!time) return '—'
  return String(time).replace('T', ' ').slice(0, 19)
}

function formatDiscount(rate: number | undefined) {
  if (rate == null) return '—'
  return `${(Number(rate) * 10).toFixed(2)} 折`
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getPassTemplateList()
    if (res.code === 200) {
      listData.value = res.data || []
    } else {
      MessagePlugin.error(res.msg || '查询失败')
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

function openAdd() {
  form.value = defaultForm()
  addVisible.value = true
}

async function confirmAdd() {
  if (!form.value.name.trim()) {
    MessagePlugin.warning('请输入模板名称')
    return
  }
  if (!form.value.totalCount || form.value.totalCount <= 0) {
    MessagePlugin.warning('总次数必须大于 0')
    return
  }
  if (form.value.discountRate == null) {
    MessagePlugin.warning('请输入折扣率')
    return
  }
  try {
    const res = await addPassTemplate({ ...form.value })
    if (res.code === 200) {
      MessagePlugin.success('新增成功')
      addVisible.value = false
      fetchData()
    } else {
      MessagePlugin.error(res.msg || '新增失败')
    }
  } catch (e) {
    console.error(e)
  }
}

function openGrant(row: any) {
  currentTemplate.value = row
  currentId.value = row.id
  userQuery.value = { nickname: '', phone: '' }
  selectedUser.value = {}
  userList.value = []
  grantVisible.value = true
}

async function fetchUsers() {
  userLoading.value = true
  try {
    const res = await getCustomList({
      page: 1,
      pageSize: 10,
      nickname: userQuery.value.nickname || undefined,
      phone: userQuery.value.phone || undefined
    } as any)
    if (res.code === 200) {
      userList.value = res.data?.list || []
    } else {
      MessagePlugin.error(res.msg || '查询失败')
    }
  } catch (e) {
    console.error(e)
  } finally {
    userLoading.value = false
  }
}

function selectUser(row: any) {
  selectedUser.value = row
}

async function confirmGrant() {
  if (!selectedUser.value || !selectedUser.value.id) {
    MessagePlugin.warning('请先查询并选择用户')
    return
  }
  try {
    const res = await grantPass({
      userId: selectedUser.value.id,
      templateId: currentId.value
    })
    if (res.code === 200) {
      MessagePlugin.success('发放成功')
      grantVisible.value = false
    } else {
      MessagePlugin.error(res.msg || '发放失败')
    }
  } catch (e) {
    console.error(e)
  }
}

function handleDelete(row: any) {
  currentId.value = row.id
  currentTemplate.value = row
  deleteVisible.value = true
}

async function confirmDelete() {
  try {
    const res = await deletePassTemplate(currentId.value)
    if (res.code === 200) {
      MessagePlugin.success('已删除')
      deleteVisible.value = false
      fetchData()
    } else {
      MessagePlugin.error(res.msg || '删除失败')
    }
  } catch (e) {
    console.error(e)
  }
}

fetchData()
</script>

<style scoped>
.view-switch {
  margin-bottom: var(--space-4);
}
.pass-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--space-3);
  margin-bottom: var(--space-4);
}
.text-muted {
  color: var(--td-text-color-placeholder, var(--text-placeholder));
}
.delete-link {
  margin-left: var(--space-3);
}
.form-tip {
  margin-left: var(--space-3);
  color: var(--td-text-color-placeholder, var(--text-placeholder));
}
.grant-search {
  display: flex;
  gap: var(--space-3);
  margin-bottom: var(--space-4);
}
/* 弹窗表单控件统一宽度（替代模板内联 style） */
.form-ctl {
  width: 160px;
}
.grant-input {
  width: 180px;
}
.grant-selected {
  margin-top: var(--space-3);
}
.word-text {
  font-weight: 600;
}
</style>
