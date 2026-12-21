// 把 `npm run build:demo` 的产物部署到 <repo>/docs/demo/user
// 只做四件事：拷 assets、拷 static、生成带门禁的 index.html、清掉上一轮的静态壳残留。
// 产物路径前缀来自 .env.demo 的 VITE_BASE，脚本不自行拼接。
import fs from 'node:fs'
import path from 'node:path'

const appDir = path.resolve(import.meta.dirname, '..')
const repoDir = path.resolve(appDir, '..')
const distDir = path.join(appDir, 'dist')
const staticSrc = path.join(distDir, 'build', 'h5', 'static')
const outDir = path.join(repoDir, 'docs', 'demo', 'user')

const gate =
  '<script src="../assets/gate/demo-gate.js" data-demo-project="itxinfei-housekeeping" data-demo-title="心飞家政" data-demo-code="itxinfei" data-demo-qrcode="../assets/gate/qrcode.jpg" data-demo-mp-name="心飞为你飞" data-demo-standalone="1"></script>'

// 项目规则：演示站打开第一个画面必须是登录页。pages.json 的第一页是首页，
// 所以空 hash 进站时先把路由钉到登录页，再让门禁浮在上面；深链（已有 hash）不受影响。
const firstScreenLogin =
  '<script>(function(){if(!location.hash||location.hash==="#/"||location.hash==="#"){location.replace("#/pages/login/index")}})();</script>'

if (!fs.existsSync(path.join(distDir, 'index.html'))) {
  console.error('dist/index.html 不存在，先跑 npm run build:demo')
  process.exit(1)
}

// 1) 清掉本轮会重写的三样，其余（例如旧静态壳遗留）单独判断
for (const name of ['assets', 'static', 'index.html', 'login.html']) {
  const p = path.join(outDir, name)
  if (fs.existsSync(p)) fs.rmSync(p, { recursive: true, force: true })
}
fs.mkdirSync(outDir, { recursive: true })

// 2) 拷贝产物
fs.cpSync(path.join(distDir, 'assets'), path.join(outDir, 'assets'), { recursive: true })
if (fs.existsSync(staticSrc)) {
  fs.cpSync(staticSrc, path.join(outDir, 'static'), { recursive: true })
} else {
  console.warn('未找到 dist/build/h5/static，跳过')
}

// 3) 生成入口页：保留 uni 产物里的资源标签，换掉 title/meta 并插入门禁
//    门禁用 standalone —— 真 Vue 产物自带登录页，不再套一层静态 login.html
const html = fs.readFileSync(path.join(distDir, 'index.html'), 'utf8')
const out = html
  .replace(/<html[^>]*>/, '<html lang="zh-CN">')
  .replace(
    /<meta name="viewport"[^>]*>/,
    '<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />'
  )
  .replace(
    /<title>[\s\S]*?<\/title>/,
    [
      '<title>心飞家政 · 用户端演示</title>',
      '<meta name="description" content="心飞家政用户端演示：选服务、下单、我的订单。">',
      '<meta name="robots" content="noindex,nofollow">',
      firstScreenLogin,
      gate
    ].join('\n')
  )

if (!out.includes('demo-gate.js')) {
  console.error('门禁未插入 index.html，中止')
  process.exit(1)
}
fs.writeFileSync(path.join(outDir, 'index.html'), out, 'utf8')

// 4) 自检：产物里不允许残留未带前缀的 /static/
let bad = 0
const walk = (dir) => {
  for (const e of fs.readdirSync(dir, { withFileTypes: true })) {
    const p = path.join(dir, e.name)
    if (e.isDirectory()) walk(p)
    else if (/\.(js|css)$/.test(e.name)) {
      const c = fs.readFileSync(p, 'utf8')
      bad += (c.match(/["'`]\/static\//g) || []).length
      bad += (c.match(/url\(\/static\//g) || []).length
    }
  }
}
walk(path.join(outDir, 'assets'))
if (bad > 0) {
  console.error(`仍有 ${bad} 处未带前缀的 /static/ 引用`)
  process.exit(1)
}

const count = (dir) => fs.readdirSync(dir, { withFileTypes: true }).reduce((n, e) => n + (e.isDirectory() ? count(path.join(dir, e.name)) : 1), 0)
console.log(`部署完成: ${count(outDir)} 个文件 → docs/demo/user`)