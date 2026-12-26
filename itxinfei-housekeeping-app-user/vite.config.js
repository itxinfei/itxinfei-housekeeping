import { defineConfig, loadEnv } from 'vite'
import path from 'node:path'
import { readFileSync } from 'node:fs'
import uni from "@dcloudio/vite-plugin-uni";

// @ 指向 src（uni-app 官方 Vite 工程结构）
const srcDir = path.resolve(process.cwd(), 'src')

// 版本号从 package.json 注入，与工作区基线口径一致。
const pkg = JSON.parse(readFileSync(path.resolve(process.cwd(), 'package.json'), 'utf8'))

// 演示构建专用：uni-app 的 static 资源在代码里以 /static/ 绝对路径引用，
// vite 的 base 只改写 index.html，不改这些字符串字面量。这里在构建期补上子路径前缀，
// 免掉产物出来后再用脚本正则改写一遍。VITE_BASE 为空时（正常 build:h5 / dev:h5）不介入任何代码。
function demoStaticBase(base) {
  const prefix = (base || '').replace(/\/+$/, '')
  if (!prefix) return null
  return {
    name: 'itxinfei-housekeeping-demo-static-base',
    apply: 'build',
    enforce: 'post',
    // 只在 chunk 生成后改字符串，不碰模块源码——否则 .vue 里的 src="/static/x.png"
    // 会被 Rollup 当成模块去 resolve，直接构建失败。
    renderChunk(code) {
      if (!code.includes('/static/')) return null
      const next = code.replace(/(["'`])\/static\//g, `$1${prefix}/static/`)
      return next === code ? null : { code: next, map: null }
    },
    // CSS 里的 url(/static/...) 走 asset，不经过 renderChunk。
    // CSS 文件位于 assets/ 目录，url() 相对 CSS 文件解析：相对 base（prefix='.'）时
    // 需回退一级到 static/（../static/）；绝对 base 时直接用 prefix 拼绝对路径。
    generateBundle(_options, bundle) {
      const cssPrefix = prefix === '.' ? '../' : prefix
      for (const item of Object.values(bundle)) {
        if (item.type === 'asset' && item.fileName.endsWith('.css')) {
          const src = String(item.source)
          if (src.includes('/static/')) {
            item.source = src.replace(/url\(\/static\//g, `url(${cssPrefix}/static/`)
          }
        }
      }
    }
  }
}

export default defineConfig(({ mode }) => {
  // VITE_BASE 只由 .env.demo 提供给 `vite build --mode demo`；
  // 常规 build:h5 / dev:h5 读不到它，base 回落到 '/'，真实部署行为不变。
  const env = loadEnv(mode, process.cwd(), '')
  return {
    base: env.VITE_BASE || '/',
    define: {
      __APP_VERSION__: JSON.stringify(pkg.version),
    },
    resolve: {
      alias: {
        '@': srcDir
      }
    },
    plugins: [
      uni(),
      demoStaticBase(env.VITE_BASE)
    ].filter(Boolean),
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
  }
})