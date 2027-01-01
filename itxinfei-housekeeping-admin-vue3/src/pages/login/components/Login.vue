<!-- 用户名密码登录 -->
<template>
  <t-form
    ref="form"
    :class="['item-container', `login-${type}`]"
    :data="formData"
    :rules="FORM_RULES"
    label-width="0"
    @submit="onSubmit"
  >
    <!-- 密码登录 -->
    <template v-if="type == 2">
      <t-form-item name="username">
        <t-input
          v-model="formData.username"
          size="large"
          placeholder="账户"
          autocomplete="both"
          :format="formataccount"
          clearable
        >
          <template #prefix-icon>
            <t-icon name="user" />
          </template>
        </t-input>
      </t-form-item>

      <t-form-item name="password">
        <t-input
          v-model="formData.password"
          size="large"
          :type="showPsw ? 'text' : 'password'"
          clearable
          placeholder="密码"
          :format="formataccount"
          autocomplete="both"
        >
          <template #prefix-icon>
            <t-icon name="lock-on" />
          </template>
          <template #suffix-icon>
            <t-icon
              :name="showPsw ? 'browse' : 'browse-off'"
              @click="showPsw = !showPsw"
            />
          </template>
        </t-input>
      </t-form-item>
    </template>

    <t-form-item class="btn-container">
      <t-loading v-if="loadSt" indicator class="bt load"></t-loading>
      <button v-else class="bt" type="submit">登录</button>
    </t-form-item>
  </t-form>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { MessagePlugin } from 'tdesign-vue-next'
import type { FormInstanceFunctions, FormRule } from 'tdesign-vue-next'
import { useUserStore } from '@/store'
import { userLogins } from '@/api/user'

const userStore = useUserStore()
const loadSt = ref(false)

// 演示账号不再写死在源码里：原预填明文口令已移除，演示环境请用部署时注入的账号登录
const INITIAL_DATA = {
  username: '',
  password: ''
}

const FORM_RULES: Record<string, FormRule[]> = {
  username: [{ required: true, message: '账号必填', type: 'error' as const }],
  password: [{ required: true, message: '密码必填', type: 'error' as const }]
}

const type = ref(2)
const form = ref<FormInstanceFunctions>()
const formData = ref({ ...INITIAL_DATA })
const showPsw = ref(false)

const router = useRouter()
const route = useRoute()

const onSubmit = async ({ validateResult, firstError }: any) => {
  if (validateResult === true) {
    loadSt.value = true
    try {
      const res: any = await userLogins(formData.value)
      if (res.code === 200) {
        const token = typeof res.data === 'string' ? res.data : res.data?.token
        await userStore.login(token)
        MessagePlugin.success('登录成功')
        const redirect = route.query.redirect as string
        const redirectUrl = redirect
          ? decodeURIComponent(redirect)
          : '/dashboard'
        router.push(redirectUrl)
      } else {
        MessagePlugin.error(res.msg || '登录失败')
      }
    } catch (err) {
      console.error(err)
      MessagePlugin.error('登录失败，请稍后重试')
    } finally {
      loadSt.value = false
    }
  } else if (firstError) {
    MessagePlugin.error(firstError)
  }
}

// 格式化账号：去除空白
const formataccount = (val: string) => val.replace(/\s/g, '')
</script>

<style lang="less" scoped>
@import '../index.less';
</style>
