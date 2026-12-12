// 项目入口文件
import { createApp } from 'vue'

import TDesign from 'tdesign-vue-next'
import 'tdesign-vue-next/es/style/index.css'
import 'default-passive-events'

import { store } from './store'
import router from './router'
import '@/style/index.less'
import './permission' // permission是路由权限控制
import App from './App.vue'
import { installDemoMock } from './demo/demo-mock'

// 演示构建（--mode mock）全部数据来自 mock/index.ts 的假数据，不连任何后端；
// release 构建时这个分支被静态裁掉，不会影响真实环境。
if (import.meta.env.MODE === 'mock') {
  installDemoMock()
}

const app = createApp(App)

app.use(TDesign)
app.use(store)
app.use(router)

app.mount('#app')