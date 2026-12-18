# 心飞上门维修 C 端 设计规范（DESIGN.md）

> 本文件是本项目视觉的唯一依据。写页面前先读它；与本文件冲突的"设计建议"一律不改。
> token 真源只有一个：`src/styles/theme.scss`（`page, :root { ... }`，值用 rpx）。
> 页面样式只允许 `var(--*)` 取值，禁止裸色值、裸 px、裸字号、`!important`。

## 1. 定位
- 端类型：用户端（消费者），H5 + 微信小程序同构
- 模式：Persuade 转化型（首页选服务 → 确认订单 → 支付）
- 组件库：uni-app 官方组件 + uni_modules（uni-popup / uni-icons 等），不自研第二套
- 技术栈：uni-app（Vue 3 + vuex4）+ Vite 5

## 2. 色彩
| Token | 值 | 用途 |
|---|---|---|
| `--brand` | #F74346 | 主按钮、链接、选中、关键操作 |
| `--brand-hover` | #FF6F72 | 悬停 |
| `--brand-active` | #DB3235 | 按下 |
| `--brand-tint` | #FFEFEC | 浅底、选中底、浅色标签 |
| `--text-title` | #191919 | 标题、关键数值 |
| `--text-body` | #595959 | 正文 |
| `--text-caption` | #999999 | 次要说明（≥14px 才能用） |
| `--surface-page` | #F8F8F8 | 页面底 |
| `--surface-card` | #FFFFFF | 卡片、底部操作栏 |
| `--line` | #E8E8E8 | 分割线 |
| `--state-success` | #27BA9B | 成功、已完成 |
| `--state-warning` | #FFAB2E | 待处理、预警 |
| `--state-danger` | #E34D59 | 危险、失败、删除 |
| `--state-info` | #0398FF | 信息、进行中 |

规则：全站只有一个强调色；状态色只表达状态，不当装饰；正文对比度 ≥ 4.5:1。

## 3. 字体
- 字族：`"PingFang SC", "Microsoft YaHei", system-ui, sans-serif`
- 字号阶梯：12 辅助 / 13 紧凑 / 14 正文 / 16 区块标题 / 20 卡片数值
- 字重：标题 600，正文 400；金额用 `font-variant-numeric: tabular-nums`

## 4. 间距 / 圆角 / 阴影
- 间距只用 `--space-1` ~ `--space-6`（8/16/24/32/48/64 rpx）
- 圆角：`--radius-sm|md|lg|full`，卡片 md(16rpx)、按钮 full、标签 sm
- 阴影二选一：常驻卡片 `--shadow-card`，浮层 `--shadow-float`
- 控件高度：主按钮 `--control-md`(88rpx)，次级 `--control-sm`

## 5. 组件规范
- 卡片：白底、`--radius-md`、内边距 `--space-3`，卡片内不再嵌卡片
- 底部操作栏：固定在内容区末尾，左侧金额（品牌色）+ 右侧主按钮，禁止悬浮遮挡内容
- 列表：一行一项，图标 96rpx 圆角方块 + 名称 + 行动文案；缺图标时用品牌 logo 兜底，不编造数据
- 底部导航（tabBar）：仅两个入口「首页 / 我的订单」，选中态用 `--brand`，未选中用 `--text-caption`；图标取 `src/static/home*.png`、`user*.png`（42×42）
  - 说明：`pages.json` 的 `tabBar.color/selectedColor` 只接受字面色值，是 uni 原生配置的唯一例外，取值必须与 `--brand`/`--text-caption` 一致
  - 下单页 / 详情页不挂 tabBar（非 tab 页），避免遮住底部提交栏
- 弹层：地址 / 优惠券 / 权益包用底部弹层（uni-popup），标题固定、选项单选高亮
- 空态：一句说明 + 一个引导动作（如"重新加载"），禁止纯图标白屏
- 五态齐全：空态、加载态、错误态、超长文本（省略号）、超多数据（scroll-view 滚动）

## 6. 布局约束（防裁切）
- 页面根 `.page` 为纵向 flex（`height: 100vh`）；内容区写 `flex: 1 1 0; width: 100%; min-width: 0`。
  **禁止在纵向 flex 子项上写 `width: 0`**——那会真把宽度打成 0（只剩 padding），内容被裁掉。
- 顶部导航 / 底部操作栏用 uni 原生导航或 flex 流内元素，不用 `position: fixed` 压住内容。
- 桌面宽度（≥768）内容限宽居中，避免移动端页面被拉成超长行。

## 7. 禁用清单
渐变文字、紫蓝渐变按钮、毛玻璃、emoji 当图标、假状态徽章与闪烁小圆点、
卡片套卡片超过两层、左侧彩色竖条当强调、所有元素同一个圆角、
编造数据冒充真实、"现代化/简洁/优雅"这类空话。

## 8. 落地位置
- token 定义（唯一真源）：`src/styles/theme.scss`
- 全局引入：`src/App.vue` 的 `@import '@/styles/theme.scss'` + `@import '@/uni_modules/uni-scss/index.scss'`
- 页面局部样式：各页面 `src/pages/*/**.scss`，只允许 `var()` 取值
- 守卫：`npm run lint:style`（裸值 0）、`npm run ui:check`（存量基线，新增即失败）

## 9. 验收
```bash
npm run lint:style      # 本次新增裸值与 !important 必须为 0
npm run ui:check        # 基线外违规即失败
npm run build:h5        # 构建通过
```
视口自查覆盖 390 / 768 / 1024 / 1280 / 1366 / 1440 / 1920，要求
`document.body.scrollWidth <= window.innerWidth`。
