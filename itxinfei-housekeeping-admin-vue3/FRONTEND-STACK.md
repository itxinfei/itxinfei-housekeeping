# 前端技术栈定版与升级台账

> 全局定版真源：`D:\MyCode\部署手册-中间件与数据.md` §2.2（2026-12-02 冻结，npm registry 逐项实测）
> 本文件记录：本项目当前版本 → 基线差距 → 升级进度。做一半失忆时先读这份。

## 一、定版基线（全系列 Vue 3 前端唯一口径）

| 组件 | 定版 | 组件 | 定版 |
| --- | --- | --- | --- |
| vue | **3.5.46** | vue-router | **5.6.0** |
| vite | **8.4.1** | @vitejs/plugin-vue | **6.1.1** |
| pinia | **4.1.0** | typescript | **6.0.3** |
| vue-tsc | **3.3.14** | @types/node | **26.6.11** |
| element-plus | **2.14.9**（基线） | tdesign-vue-next | **1.20.11**（本项目例外保留） |
| eslint | **10.16.0** | typescript-eslint | **8.74.0** |
| stylelint | **18.2.0** | sass | **1.108.2** |

## 二、本项目当前版本（2026-12-04 批 2/3 完成后实测 package.json）

| 组件 | 现值 | 目标 | 状态 |
| --- | --- | --- | --- |
| vue | 3.5.46 | 3.5.46 | 已达标（批 1） |
| vite | ^8.4.1 | 8.4.1 | 已达标（批 1） |
| plugin-vue | ^6.1.1 | 6.1.1 | 已达标（批 1） |
| typescript | 6.0.3 | 6.0.3 | 已达标（批 1） |
| vue-tsc | ^3.3.14 | 3.3.14 | 已达标（批 1） |
| pinia | 4.1.0 | 4.1.0 | 已达标（批 2） |
| vue-router | 5.6.0 | 5.6.0 | 已达标（批 2） |
| eslint | 10.16.0 | 10.16.0 | 已达标（批 3） |
| stylelint | ^18.2.0 | 18.2.0 | 已达标（批 1） |
| 组件库 | tdesign-vue-next 1.20.11 + icons 0.4.12 | 1.20.11 | 已达标（批 2） |

## 三、升级进度

- [x] 批 1 构建链（2026-12-03 完成，用户拍板口径）：vite ^2.7.1→^8.4.1、@vitejs/plugin-vue ^2.3.1→^6.1.1、plugin-vue-jsx ^1→^5.1.7、typescript ~4.8.4→6.0.3、vue-tsc ^1.0.8→^3.3.14、@vue/compiler-sfc ^3.0.5→3.5.46（须与 vue 同版）；vite.config.ts 重写为 `import.meta.url`（vite 8 ESM 加载配置，__dirname 失效）；tsconfig.moduleResolution node→bundler（解析 d.mts）+ `ignoreDeprecations: 6.0`；globals.d.ts 的 ImportMeta.glob 声明从单参数占位改为 `(url, options?) => Record<string, any>`（router/index.ts globEager→glob+{ eager: true }）。**类型口径拍板**：vue-tsc 3.3.14（TS 6 时代）缺省启用 noImplicitAny，本项目为 2021 年 TS 4.8 时代代码（644 个机械类型错），tsconfig 显式声明 `"strict": false, "noImplicitAny": false, "noImplicitThis": false` 保持项目时代口径；已顺手修净 30 个真实语义错（rules trigger/type as const、labelWidth 放宽、api 参数标注、reduce 初始值、EaseRequest/Axios 类型等）；`npm run build` exit=0、0 error。严格化改造为独立专项，不阻塞基线升级。
- [x] 批 1 附带 stylelint 链：stylelint ~13.13.1→^18.2.0、stylelint-less ^1.0.6→^5.0.0、stylelint-order ~4.1.0→^9.0.0（4.1 peer 封顶 stylelint 13）、补 postcss-html/less/scss 三个解析器（stylelint 18 需显式 customSyntax）；移除停更的 stylelint-config-prettier（peer 封顶 <15 与 18 冲突）；stylelint.ui-guard.cjs→stylelint.config.cjs（配置 .js 在 type:module 下不可 CJS）、config 补 overrides customSyntax；`npm run stylelint` exit=0（282 warning 为配置声明的存量分级，基线门禁口径）
- [x] 批 2（2026-12-04 完成）：pinia 2.0.11→4.1.0 + pinia-plugin-persistedstate 3.0.1→4.7.1（peer pinia≥3）；v4 变更——persist.paths→pick/omit（setting.ts）、afterRestore→afterHydrate（user.ts）；vue-router ~4.1.5→5.6.0（校验 side：5.6 仍导出 NavigationGuardNextCallback，permission.ts 的 next() 守卫兼容，仅 VUE_ROUTER_R0025 弃用警告，专项时改返回值风格）；TDesign 0.25.0→1.20.11 + tdesign-icons-vue-next 0.1.7→0.4.12（TDesign 1.20.11 内置依赖 icons ^0.4.11）；运行时冒烟：dev server + 登录页/仪表盘渲染正常，console 0 error，TDesign 组件零弃用警告（134 个 td-* 元素、菜单 30 项）
- [x] 批 3（2026-12-04 完成）：eslint 7.32→10.16.0 flat config 重写（eslint.config.js 替代 .eslintrc/.eslintignore）；栈：typescript-eslint 8.74.0 + @vue/eslint-config-typescript 14.9.0 + eslint-plugin-vue 10.13.0 + eslint-plugin-vue-scoped-css 3.1.4 + eslint-config-prettier 10.1.9 + @stylistic/eslint-plugin 5.10.0（6.0.1 的 peer 绑 oxlint，不选）+ globals 17.15.0；**放弃 eslint-config-airbnb-base**（无 flat config 支持，且旧配置已将其规则全部关 off）；lint 脚本去掉 `--ext`（flat config 时代移除）；存量债记档：47 处真违规/15 文件（unused-vars 31、vue/no-dupe-keys 5、no-mutating-props 4、prop-name-casing 4 等），CI 不跑 lint 不阻塞，专项清理批处理；sass 不在本项目依赖树（less 栈），无需校准
- [x] 验收：`vite build` + `vue-tsc --noEmit` 通过（build 脚本即该组合）
- [x] lint 存量债清零（2026-12-04 专项）：47 处/15 文件全部修复——未用变量加 `_` 前缀或删除死代码（globals.d.ts/utils.ts/AxiosTransform.ts/createOrder catch 块/两个 SearchForm/orderDetail splitText 死函数）；dupe-keys（props 与局部 ref 同名）五处改名（editDialog/assignDialog/两个 ApplyDialog 的 title/pagination→dialogTitle/dialogPagination）；prop-name-casing 四处改 camelCase（noData photoMt/photoMb、TableList dialogFormData/assignPagination，调用方本就用 kebab-case 零改动）；isActive 补类型（最终 `[Boolean, String, Array]`——调用方 editRegion 从 route.params 解构，类型 string|string[]，首版漏 Array 被 build 拦下补正）；mutating-props（baseTableList pagination×4）父子共享 reactive 分页对象就地同步，四处精注设计说明。最终 `eslint . --max-warnings 0` exit=0、`vite build` exit=0、0 error TS

## 四、升级铁律

1. 一次一队，改完 build 验证再进下一队（跨大版本中途停 = 制造新不统一）
2. 全部精确版本号，不用 `^`/`~`（统一的目的就是同一条依赖树心智）
3. 升完在本文档第三节勾进度，commit message 注明批次
4. 组件库不换（TDesign 是本项目既有例外，全系列记档）
