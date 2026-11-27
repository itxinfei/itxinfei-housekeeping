<!-- 敏感词库（GAP-EVL-001） -->
<template>
  <div class="base-up-wapper bgTable">
    <base-table-list
      :columns="columns"
      :list-data="listData"
      :loading="loading"
      :with-sort="false"
      row-key="id"
    >
      <!-- 工具栏 -->
      <template #before>
        <div class="word-toolbar">
          <span class="text-muted">
            评价内容提交前命中词库的文本将被拦截；删除为逻辑删除，同名可再次新增自动复活
          </span>
          <t-button theme="primary" @click="openAdd">新增敏感词</t-button>
        </div>
      </template>
      <template #createTime="{ row }">
        <span>{{ formatTime(row.createTime) }}</span>
      </template>
      <template #updateTime="{ row }">
        <span>{{ formatTime(row.updateTime) }}</span>
      </template>
      <template #op="{ row }">
        <t-link theme="danger" @click="handleDelete(row)">删除</t-link>
      </template>
    </base-table-list>
  </div>
  <!-- 新增弹窗 -->
  <t-dialog
    :visible="addVisible"
    header="新增敏感词"
    width="480px"
    @confirm="confirmAdd"
    @close="addVisible = false"
  >
    <t-form label-width="72px">
      <t-form-item label="敏感词">
        <t-input v-model="form.word" placeholder="请输入敏感词" clearable />
      </t-form-item>
      <t-form-item label="备注">
        <t-input v-model="form.remark" placeholder="选填，便于运营识别来源" />
      </t-form-item>
    </t-form>
  </t-dialog>
  <!-- end -->
  <!-- 删除确认 -->
  <t-dialog
    :visible="deleteVisible"
    header="删除敏感词"
    width="420px"
    @confirm="confirmDelete"
    @close="deleteVisible = false"
  >
    <p>
      确认删除敏感词「<span class="word-text">{{ currentWord }}</span
      >」？删除后评价提交将不再拦截该词。
    </p>
  </t-dialog>
  <!-- end -->
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { MessagePlugin } from 'tdesign-vue-next'
import {
  getSensitiveWordList,
  addSensitiveWord,
  deleteSensitiveWord
} from '@/api/sensitiveWord'
import BaseTableList from '@/components/baseTableList/index.vue'

const listData = ref<any[]>([])
const loading = ref(false)
const addVisible = ref(false)
const deleteVisible = ref(false)
const currentId = ref<number | string>('')
const currentWord = ref('')
const form = ref<{ word: string; remark: string }>({ word: '', remark: '' })

const columns = [
  { colKey: 'word', title: '敏感词', width: 220 },
  { colKey: 'remark', title: '备注', minWidth: 200, ellipsis: true },
  {
    colKey: 'createTime',
    title: '创建时间',
    width: 190,
    minWidth: '190px',
    cell: 'createTime'
  },
  {
    colKey: 'updateTime',
    title: '更新时间',
    width: 190,
    minWidth: '190px',
    cell: 'updateTime'
  },
  { colKey: 'op', title: '操作', width: 110, fixed: 'right', cell: 'op' }
]

function formatTime(time: string | undefined) {
  if (!time) return '—'
  return String(time).replace('T', ' ').slice(0, 19)
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getSensitiveWordList()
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
  form.value = { word: '', remark: '' }
  addVisible.value = true
}

async function confirmAdd() {
  if (!form.value.word.trim()) {
    MessagePlugin.warning('请输入敏感词')
    return
  }
  try {
    const res = await addSensitiveWord({
      word: form.value.word,
      remark: form.value.remark
    })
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

function handleDelete(row: any) {
  currentId.value = row.id
  currentWord.value = row.word
  deleteVisible.value = true
}

async function confirmDelete() {
  try {
    const res = await deleteSensitiveWord(currentId.value)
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
.word-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--space-3);
  margin-bottom: var(--space-4);
}
.text-muted {
  color: var(--td-text-color-placeholder, var(--text-placeholder));
}
.word-text {
  font-weight: 600;
}
</style>
