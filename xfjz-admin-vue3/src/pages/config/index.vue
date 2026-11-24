<!-- 参数中心（GAP-CFG-005） -->
<template>
  <div class="base-up-wapper bgTable min-h">
    <!-- 搜索区域 -->
    <div class="config-search">
      <t-input
        v-model="keyword"
        placeholder="按配置键 / 中文名搜索"
        clearable
        style="width: 260px"
        @enter="fetchData"
      />
      <t-button theme="primary" @click="fetchData">查询</t-button>
      <t-button theme="default" variant="outline" @click="handleReset"
        >重置</t-button
      >
    </div>
    <!-- end -->
    <!-- 表格 -->
    <t-table
      :data="listData"
      :columns="columns"
      row-key="id"
      :loading="loading"
      hover
    >
      <template #value="{ row }">
        <span :class="row.sensitive ? 'text-muted' : ''">
          {{ row.sensitive ? '******' : row.value }}
        </span>
      </template>
      <template #status="{ row }">
        <t-tag
          :theme="row.status === 1 ? 'success' : 'default'"
          variant="light"
        >
          {{ row.status === 1 ? '启用' : '停用' }}
        </t-tag>
      </template>
      <template #op="{ row }">
        <t-link theme="primary" @click="handleEdit(row)">编辑</t-link>
        <t-link theme="primary" class="log-link" @click="handleLog(row)"
          >变更历史</t-link
        >
      </template>
    </t-table>
    <!-- end -->
  </div>
  <!-- 编辑弹窗 -->
  <t-dialog
    :visible="visible"
    :header="`编辑配置 - ${formData.nameCn || formData.configKey}`"
    width="640px"
    @confirm="confirmEdit"
    @close="visible = false"
  >
    <t-form label-width="96px">
      <t-form-item label="当前值">
        <t-input v-model="formData.value" placeholder="请输入新的配置值" />
      </t-form-item>
      <t-form-item label="生效范围">
        <t-select v-model="formData.scopeType" style="width: 160px">
          <t-option value="GLOBAL" label="平台级" />
          <t-option value="CITY" label="城市级" />
          <t-option value="CHANNEL" label="渠道级" />
        </t-select>
        <t-input
          v-if="formData.scopeType !== 'GLOBAL'"
          v-model="formData.scopeValue"
          placeholder="城市码 / 渠道码"
          style="width: 180px"
          class="scope-input"
        />
      </t-form-item>
      <t-form-item label="变更原因">
        <t-input v-model="formData.reason" placeholder="必填，写入变更审计" />
      </t-form-item>
      <t-form-item label="取值约束">
        <span class="text-muted">{{ constraintText }}</span>
      </t-form-item>
    </t-form>
  </t-dialog>
  <!-- end -->
  <!-- 变更历史 -->
  <t-drawer
    :visible="logVisible"
    header="变更历史"
    size="520px"
    @close="logVisible = false"
  >
    <t-table
      :data="logList"
      :columns="logColumns"
      row-key="id"
      :loading="logLoading"
      hover
    >
      <template #oldValue="{ row }">
        <span>{{ row.oldValue ?? '—' }}</span>
      </template>
      <template #newValue="{ row }">
        <span>{{ row.newValue ?? '—' }}</span>
      </template>
      <template #op="{ row }">
        <t-link theme="primary" @click="handleRollback(row)">回滚到此值</t-link>
      </template>
    </t-table>
  </t-drawer>
  <!-- end -->
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import {
  getSysConfigList,
  saveSysConfig,
  getConfigChangeLog,
  rollbackConfig
} from '@/api/config'

const keyword = ref('')
const listData = ref<any[]>([])
const loading = ref(false)
const visible = ref(false)
const logVisible = ref(false)
const logList = ref<any[]>([])
const logLoading = ref(false)
const currentKey = ref('')
const formData = ref<any>({})

const columns = [
  { colKey: 'configKey', title: '配置键', width: 220 },
  { colKey: 'nameCn', title: '中文名', width: 140 },
  { colKey: 'value', title: '当前值', width: 120, cell: 'value' },
  { colKey: 'valueType', title: '类型', width: 80 },
  { colKey: 'unit', title: '单位', width: 70 },
  { colKey: 'description', title: '说明', minWidth: 220, ellipsis: true },
  { colKey: 'status', title: '状态', width: 80, cell: 'status' },
  { colKey: 'op', title: '操作', width: 160, cell: 'op' }
]

const logColumns = [
  { colKey: 'updateTime', title: '时间', width: 160 },
  { colKey: 'updateBy', title: '操作人', width: 100 },
  { colKey: 'oldValue', title: '旧值', cell: 'oldValue' },
  { colKey: 'newValue', title: '新值', cell: 'newValue' },
  { colKey: 'reason', title: '原因', minWidth: 140, ellipsis: true },
  { colKey: 'op', title: '操作', width: 110, cell: 'op' }
]

const constraintText = computed(() => {
  const row = formData.value
  if (!row || !row.configKey) return ''
  const parts: string[] = [`默认 ${row.defaultValue ?? '—'}`]
  if (row.minValue != null) parts.push(`最小 ${row.minValue}`)
  if (row.maxValue != null) parts.push(`最大 ${row.maxValue}`)
  if (row.enumOptions) parts.push(`可选项 ${row.enumOptions}`)
  return parts.join(' / ')
})

async function fetchData() {
  loading.value = true
  try {
    const res = await getSysConfigList({ keyword: keyword.value })
    listData.value = res.data || []
  } finally {
    loading.value = false
  }
}

function handleReset() {
  keyword.value = ''
  fetchData()
}

function handleEdit(row: any) {
  formData.value = {
    configKey: row.configKey,
    nameCn: row.nameCn,
    value: row.value,
    scopeType: row.scopeType || 'GLOBAL',
    scopeValue: row.scopeValue || '',
    reason: '',
    defaultValue: row.defaultValue,
    minValue: row.minValue,
    maxValue: row.maxValue,
    enumOptions: row.enumOptions
  }
  visible.value = true
}

async function confirmEdit() {
  if (!String(formData.value.reason || '').trim()) {
    MessagePlugin.warning('请填写变更原因')
    return
  }
  await saveSysConfig({
    configKey: formData.value.configKey,
    scopeType: formData.value.scopeType,
    scopeValue:
      formData.value.scopeType === 'GLOBAL' ? '' : formData.value.scopeValue,
    value: formData.value.value,
    reason: formData.value.reason
  })
  MessagePlugin.success('保存成功，≤5 秒生效')
  visible.value = false
  fetchData()
}

async function handleLog(row: any) {
  currentKey.value = row.configKey
  logVisible.value = true
  logLoading.value = true
  try {
    const res = await getConfigChangeLog({ key: row.configKey })
    logList.value = res.data || []
  } finally {
    logLoading.value = false
  }
}

async function handleRollback(row: any) {
  await rollbackConfig({
    key: currentKey.value,
    logId: row.id,
    reason: `页面一键回滚：${row.updateTime}`
  })
  MessagePlugin.success('已回滚')
  logVisible.value = false
  fetchData()
}

fetchData()
</script>

<style scoped>
.config-search {
  display: flex;
  gap: var(--space-3);
  margin-bottom: var(--space-4);
}
.log-link {
  margin-left: var(--space-3);
}
.scope-input {
  margin-left: var(--space-3);
}
.text-muted {
  color: var(--td-text-color-placeholder, #bbb);
}
</style>
