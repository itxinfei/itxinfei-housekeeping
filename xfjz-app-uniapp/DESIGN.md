# xfjz-app-uniapp 设计规范

> 心飞家政用户端（uni-app）。改样式前先读本文件；本文件与代码冲突时以本文件为口径，先改代码。

## 一、事实基线

| 项 | 值 |
| --- | --- |
| 框架 | uni-app + Vue 3（HBuilderX 工程，仓库内无 `@dcloudio` CLI 依赖） |
| 令牌真源 | `styles/theme.scss`（唯一，其他文件只允许引用） |
| 公共基座 | `styles/common.scss`（`App.vue` 里全局引入） |
| 单位 | `rpx` 为主；`1px` 只用于发丝边框；不写 `rem`/`vw` |
| 设计稿宽度 | 750rpx |

## 二、令牌清单

颜色分两套命名，**新代码只用语义层，旧色板只为兼容存量**：

- 语义层（推荐）：`--brand` `--brand-hover` `--brand-active` `--brand-tint`、`--text-title` `--text-body` `--text-caption`、`--surface-page` `--surface-card`、`--line` `--fill-hover`、`--state-success` `--state-warning` `--state-danger` `--state-info`
- 旧色板（兼容）：`--neutral-color-*`、`--essential-color-red`、`--assist-color-*`、`--color-gray-*`、`--color-black-*`、`--color-red-*`

尺寸：`--space-1..6`（8/16/24/32/48/64rpx）、`--radius-sm/md/lg/full`（8/16/24/999rpx）、`--control-sm/md`（56/88rpx）、`--shadow-card` `--shadow-float`、`--font-size-12..16`（24/26/28/32rpx）。

## 三、四条硬规矩

1. **颜色、间距、圆角、阴影一律走令牌**，不写字面量。`styles/theme.scss` 与 `uni_modules/**` 豁免（那里本来就该写字面量）。
2. **不新增 `!important`**。确需压 uni-ui 内部样式时，选择器限定到 `.uni-*`/`uni-*` 元素并在行尾写注释说明为什么权重不够。
3. **不新增 `::v-deep`**。判据同 admin 端：目标元素是否出现在同一文件的 `<template>` 里。出现就不需要穿透；没出现（uni-ui 内部渲染）才需要穿透。
4. **不给组件 prop 传 `var()`**。`color=`、`active-color=`、`placeholder-style=`、`confirmColor` 这类最终是字符串字面值或原生属性，写 `var(--brand)` 不生效也不会报错，只会静默变成默认色。

## 四、已经踩过的坑（改之前先记住）

- **根选择器必须写 `page, :root`**：小程序没有 `:root`，只有 `page`。只写 `:root` 时 H5 正常、真机上整套变量解析失败、颜色回落初始值，而且 H5 调试看不出来。
- **`font-family: PingFangSC-Regular` 这类是无效声明**：那是字体的 PostScript 名，CSS 只认家族名 `PingFang SC`。项目里 9 处已删除，删掉后系统默认字体（iOS 即 PingFang SC）不受影响。
- **`var()` 不能塞进 `rgba()` 的第一个参数**：`rgba(var(--x), .5)` 全是非法值。要半透明就写完整 `rgba(255,255,255,.5)` 或单独建一个带透明的令牌。
- **`::v-deep` 在 scss 里不要写成 `::v-deep(.x)`**：uni-app 认的是 `::v-deep .x`（空格形式），括号形式只在 Vue 3 SFC 编译链里成立，小程序端不保证。

## 五、存量现状（2026-11-26）

| 指标 | 现值 | 说明 |
| --- | --- | --- |
| 裸色 | 27 种 / 约 117 处 | 等值归一已做 63 处，剩近似色与半透明色 |
| 裸 `px` | 10 种 | 多为 `1px` 边框，属白名单 |
| 内联 `:style` | 9 处 | 逐一核过，均为运行时值驱动（弹层高度、拖拽） |
| `::v-deep` | 86 处 | 目标基本是 uni-ui 内部元素，不整体清 |
| `!important` | 120 处（巡检口径 41） | 集中在 `common.scss` 的按钮与弹层样式，删之前必须真机验证 |
| 无效字体 | 0 | 已清完 |

## 五·补、必须真机验证才能动的三件事（别在本地盲改）

这三件都属于「改了会影响全站视觉、但本地没有构建链可以验证」的类别。谁要动，先在 HBuilderX 里跑一遍再提交。

**1. 全局样式里的 `::v-deep` 大概率是一条都没生效的**

`App.vue` 的 `<style lang="scss">` 没有 `scoped`，`common.scss` 里的 21 处 `::v-deep` 就落在全局样式中。用 `@vue/compiler-sfc` 的 `compileStyle` 实测过：

- 带 `scoped` + `id`：`::v-deep .uni-switch-input:before` → `[data-v-xxx] .uni-switch-input:before`（合法）
- 不带 `scoped`：**原样输出 `::v-deep .uni-switch-input:before`**（`::v-deep` 不是合法伪元素，浏览器与 wxss 都会丢弃整条规则）

同样落在无 `scoped` 样式里的还有：`pages/login/user.vue`（引入 `login/index.scss`，10 处）、`pages/setting/index.vue`（2 处）、`pages/{index,evaluate,history,pickup}/components/*.vue` 里引入 `../index.scss` 的那几块。

**这正是它危险的地方**：这些规则覆盖的是 switch 尺寸、导航栏高度、弹层文字、textarea 占位色。如果它们一直没生效，删掉 `::v-deep` 前缀会让它们**突然全部生效**，页面会明显变化；如果 uni 的编译链另有处理（HBuilderX 的 vue2 编译模式对 `::v-deep` 处理不同），删了可能反而破坏。两种可能都指向同一个动作：**先真机确认当前是否生效**（改一个 switch 尺寸，看真机有没有变），再决定是删前缀还是整段删除。

**2. `components/gscosmosDateSelect/index.vue` 的 `<style lang="scss" scope>` 少了个 d**

`scope` 不是 Vue 认的关键字，写了等于没写 `scoped`。后果是该组件全部样式变成**全局泄漏**，里面 `.popup-content`、`.date-select`、`.left`、`.sure` 这些通用类名会污染其他页面。改成 `scoped` 是正确的，但泄漏消失后其他页面可能有变化（现在某些页面可能正依赖着这份泄漏），需要逐个页面看一遍。

**3. `!important` 的 120 处**

`common.scss` 里 `.btn-default`、`.disabled`、`.concelBtn`、`.redBtn` 这些自定义按钮类带的一堆 `!important`，多数是为了压 uni-button 默认样式。理论上去掉也能压（`.btn-default` 0,1,0 高于元素选择器），但按钮是每个页面都用的东西，改错一个全站按钮都会歪。逐条删必须一条一条在真机上点过去。


## 六、守卫怎么跑

`.stylelintrc.json` 已启用两条规则：**禁止颜色/背景/边框/阴影写裸 hex 与 `rgb()`**、**禁止 `!important`**。两条都是 warning 级——存量没清完，现在全量报都是基线噪声，判断依据是「本次改动是否新增告警」。

```bash
# 首次需要安装 lint 依赖（不装也能开发，只是没有守卫）
npm i -D stylelint postcss-scss

# 只查改了哪些文件
npx stylelint "pages/**/*.scss" "components/**/*.vue" --formatter compact
```

**没有 CLI 构建链**（仓库无 `@dcloudio/uni-app` 依赖，运行靠 HBuilderX），所以样式改动的验收分两级：

1. 语法级：`npx sass <file> --no-source-map /dev/null` 全绿（不依赖 uni 环境，本地即可跑）。
2. 真机级：HBuilderX 运行到微信开发者工具，看改动页面的颜色、间距、文字是否与设计稿一致。**这一级目前没有自动化，涉及视觉变化的改动必须人工过一遍。**

## 七、与 admin 端的关系

`xfjz-admin-vue3/DESIGN.md` 是运营后台的规范，两端的**令牌命名与语义保持对齐**（`--brand` 系列、`--state-*`、`--space-*`），但单位不同（后台 `px`，这里 `rpx`），不要互相照搬数值。
