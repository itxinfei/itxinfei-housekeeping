import { defineConfig } from 'vite'
import path from 'node:path'
import uni from "@dcloudio/vite-plugin-uni";

// @ 指向 src（uni-app 官方 Vite 工程结构）
const srcDir = path.resolve(process.cwd(), 'src')

export default defineConfig({
  resolve: {
    alias: {
      '@': srcDir
    }
  },
  plugins: [
    uni()
  ],
  server: {
    // 8081 已被其它 dev server 占用，Windows 保留段也会导致 EACCES，固定 8099 避免自动 +1
    port: 8099,
    strictPort: true,
    // 显式绑 IPv4：默认 localhost 在部分机器只监听 ::1，代理/截图工具走 127.0.0.1 会连不上
    host: '127.0.0.1',
    proxy: {
      "/api": {
        target: 'http://127.0.0.1:11500',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, "")
      }
    }
  }
})
