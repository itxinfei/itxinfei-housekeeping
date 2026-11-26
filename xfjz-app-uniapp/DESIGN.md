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

## 五·补、两个待确认项与一条方法论

**1. `::v-deep` 是有效的，别清（2026-11-26 已用真实产物推翻前一版结论）**

前一版写的是「全局样式里的 `::v-deep` 大概率一条都没生效」，**这个结论是错的**。错因是拿 `@vue/compiler-sfc` 的 `compileStyle` 做了裸测试：非 scoped 时它确实会原样输出 `::v-deep .x`，但那不是 uni 的编译链。

真实证据在仓库自带的历史构建产物里：

```
unpackage/dist/dev/mp-weixin/app.wxss:2413
  .uni-switch-input:before { background-color: var(--color-gray-9) !important; }
  .uni-switch-input:after  { width: 46rpx !important; height: 46rpx !important; top: 6rpx !important; left: 10rpx !important; }
```

`::v-deep` 前缀被剥离干净，选择器是合法的，规则**正在生效**。对 `unpackage` 下所有 `*.wxss`/`*.css` grep `::v-deep`，命中 0。

所以：**存量 86 处 `::v-deep` 不用动**。新代码仍建议写 `:deep()`（这是 Vue 3 的正式写法，`::v-deep` 作组合符已被标记 deprecated），但不要把存量当 bug 去改。

方法论记在这里：判断「某段样式到底生不生效」，**看仓库里的真实产物**（`unpackage/dist/dev/mp-weixin`、`app-plus`），不要用通用编译器的裸测试代替——编译器插件各有自己的 style 处理，裸测试的结论套过来会得出相反答案。

**2. `components/gscosmosDateSelect/index.vue` 的 `<style lang="scss" scope>` 少了个 d**

`scope` 不是 Vue 认的关键字，写了等于没写 `scoped`。后果是该组件全部样式变成**全局泄漏**，里面 `.popup-content`、`.date-select`、`.left`、`.sure` 这些通用类名会污染其他页面。该组件被 `pages/history/index.vue` 用了 2 次，属于真实在用的代码路径。改成 `scoped` 是对的，但泄漏消失后其他页面可能有变化，需要逐页看一遍——产物里没有这个组件的 wxss（`unpackage` 是较早的构建，不含该页），所以这一条没法用产物先行验证。

**3. `!important` 的 120 处：不动**

`common.scss` 里 `.btn-default`、`.disabled`、`.concelBtn`、`.redBtn` 这些自定义按钮类带的一堆 `!important`，多数是为了压 uni-button 默认样式。理论上去掉也能压（`.btn-default` 0,1,0 高于元素选择器），但按钮每个页面都用，改错一个全站按钮都歪。上一轮的结论「必须逐条真机点验」仍然成立，在拿到真机确认之前维持现状。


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

两项目共用一条入口：`pwsh scripts/ui-check.ps1`（仓库根）。它会跑体检分、后台 `stylelint` 的 error 计数、本项目的 scss 语法校验，加 `-Build` 附带后台构建。改完样式先过这一条，再决定要不要开真机。

## 七、与 admin 端的关系

`xfjz-admin-vue3/DESIGN.md` 是运营后台的规范，两端的**令牌命名与语义保持对齐**（`--brand` 系列、`--state-*`、`--space-*`），但单位不同（后台 `px`，这里 `rpx`），不要互相照搬数值。
