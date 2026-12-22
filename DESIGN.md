# itxinfei-housekeeping 设计规范（DESIGN.md）

适用范围：本仓库的静态官网（`docs/site/`）。项目本体是 Spring Boot 微服务 + Vue 3 / uni-app，管理端走 TDesign 默认主题；本文件是对外站点的视觉口径真源，任何位置不出现裸色值、裸尺寸。

## 一、色彩

心飞系列品牌红，与 itxinfei-finance / itxinfei-lottery 站点同色，保证系列辨识一致。

| 用途 | 变量 | 值 |
|---|---|---|
| 品牌主色 | `--brand` | `#F74346` |
| 品牌加深（hover/pressed） | `--brand-dark` | `#D93639` |
| 亮底上的品牌文字 | `--brand-text` | `#D93639` |
| 正文 | `--text-body` | `#2B2F36` |
| 次要文字 | `--text-muted` | `#5C636E` |
| 反白文字 | `--text-invert` | `#FFFFFF` |
| 页面底 | `--surface-page` | `#FFFFFF` |
| 浅底 | `--surface-subtle` | `#F7F8FA` |
| 描边 | `--border-soft` | `#E5E7EB` |
| 代码块底 | `--surface-code` | `#1F2430` |
| 代码文字 | `--text-code` | `#E6E8EC` |
| 成功 | `--state-success` | `#2BA471` |
| 警告 | `--state-warning` | `#ED7B2F` |
| 错误 | `--state-error` | `#F74346` |

## 二、间距

`--space-1: 4px`、`--space-2: 8px`、`--space-3: 12px`、`--space-4: 16px`、`--space-5: 24px`、`--space-6: 32px`、`--space-7: 48px`、`--space-8: 64px`

阶梯只取 4 / 8 / 12 / 16 / 24 / 32 / 48 / 64。

## 三、圆角

`--radius-sm: 4px`（标签）、`--radius-md: 6px`（按钮、输入）、`--radius-lg: 12px`（卡片、区块）

## 四、字号

`--font-size-sm: 13px`、`--font-size-base: 15px`、`--font-size-lg: 18px`、`--font-size-xl: 24px`、`--font-size-2xl: 36px`

字族：`"PingFang SC", "Microsoft YaHei UI", "Microsoft YaHei", system-ui, sans-serif`

## 五、阴影

`--shadow-card: 0 1px 2px rgba(0,0,0,.04), 0 4px 12px rgba(0,0,0,.06)`

## 六、组件约定

- **按钮**：主按钮填充 `--brand`、文字 `--text-invert`；次按钮描边 `--border-soft`、文字 `--text-body`；高度 36，圆角 `--radius-md`
- **卡片**：`--surface-page` 底 + `--border-soft` 描边 + `--radius-lg`，内边距 `--space-5`
- **表格**：行高 48，表头 `--surface-subtle`，数字列右对齐
- **标签**：底色用 `color-mix(in srgb, var(--brand) 12%, transparent)`，文字 `--brand-text`，圆角 `--radius-sm`
- **截图墙**：图片等宽两列（窄屏单列），间距 `--space-4`，圆角 `--radius-lg`
- **代码块**：`--surface-code` 底 + `--text-code`，圆角 `--radius-md`，可横向滚动

## 七、禁用清单

渐变文字、紫蓝渐变按钮、毛玻璃、emoji 当图标、假状态徽章与闪烁小圆点、卡片套卡片超过两层、左侧彩色竖条当强调、所有元素同一个圆角、模板内联 `style="..."`、`!important`、编造数据冒充真实。

## 八、五态

列表与数据区必须覆盖：空态、加载态、错误态、超长文本、超多数据。

## 九、页面范围

- `docs/site/`：官网源文件（`index.html` + `style.css` + 图片 + `.nojekyll` + `_redirects`）
