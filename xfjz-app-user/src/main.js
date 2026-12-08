import { createApp } from 'vue'
import App from './App.vue'
import store from './store'
// 演示站构建（VITE_DEMO_MOCK=1）才注入假数据；正常构建本行无副作用
import './demo-mock.js'

const app = createApp(App)
app.use(store)
app.mount('#app')