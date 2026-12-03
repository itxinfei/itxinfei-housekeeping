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

## 二、本项目当前版本（2026-12-02 实测 package.json）

| 组件 | 现值 | 目标 | 差距性质 |
| --- | --- | --- | --- |
| vue | ^3.2.31 | 3.5.46 | 大跳（跨 3 个小版本线） |
| vite | ^2.7.1 | 8.4.1 | **跨 5 个大版本，最大负债** |
| plugin-vue | ^2.3.1 | 6.1.1 | 大跳 |
| typescript | ~4.8.4 | 6.0.3 | 大跳 |
| vue-tsc | ^1.0.8 | 3.3.14 | 大跳 |
| pinia | ^2.0.11 | 4.1.0 | 大跳 |
| vue-router | ~4.1.5 | 5.6.0 | 跨大版本 |
| eslint | ^7.32.0 | 10.16.0 | 大跳 |
| stylelint | ~13.13.1 | 18.2.0 | 大跳 |
| 组件库 | tdesign-vue-next ^0.25.0 | 1.20.11（例外记档，不换 EP） | 中 |

## 三、升级进度

- [x] 批 1 构建链（2026-12-03 完成，用户拍板口径）：vite ^2.7.1→^8.4.1、@vitejs/plugin-vue ^2.3.1→^6.1.1、plugin-vue-jsx ^1→^5.1.7、typescript ~4.8.4→6.0.3、vue-tsc ^1.0.8→^3.3.14、@vue/compiler-sfc ^3.0.5→3.5.46（须与 vue 同版）；vite.config.ts 重写为 `import.meta.url`（vite 8 ESM 加载配置，__dirname 失效）；tsconfig.moduleResolution node→bundler（解析 d.mts）+ `ignoreDeprecations: 6.0`；globals.d.ts 的 ImportMeta.glob 声明从单参数占位改为 `(url, options?) => Record<string, any>`（router/index.ts globEager→glob+{ eager: true }）。**类型口径拍板**：vue-tsc 3.3.14（TS 6 时代）缺省启用 noImplicitAny，本项目为 2021 年 TS 4.8 时代代码（644 个机械类型错），tsconfig 显式声明 `"strict": false, "noImplicitAny": false, "noImplicitThis": false` 保持项目时代口径；已顺手修净 30 个真实语义错（rules trigger/type as const、labelWidth 放宽、api 参数标注、reduce 初始值、EaseRequest/Axios 类型等）；`npm run build` exit=0、0 error。严格化改造为独立专项，不阻塞基线升级。
- [x] 批 1 附带 stylelint 链：stylelint ~13.13.1→^18.2.0、stylelint-less ^1.0.6→^5.0.0、stylelint-order ~4.1.0→^9.0.0（4.1 peer 封顶 stylelint 13）、补 postcss-html/less/scss 三个解析器（stylelint 18 需显式 customSyntax）；移除停更的 stylelint-config-prettier（peer 封顶 <15 与 18 冲突）；stylelint.ui-guard.cjs→stylelint.config.cjs（配置 .js 在 type:module 下不可 CJS）、config 补 overrides customSyntax；`npm run stylelint` exit=0（282 warning 为配置声明的存量分级，基线门禁口径）
- [ ] 批 2：vue 3.2→3.5、pinia 2.0→4.1（store 用法核对）、TDesign 0.25→1.20.11（跨大版本，风险最高，专项验证）
- [ ] 批 3：eslint 7→10 配置（.eslintrc 是 eslintrc 格式，flat config 需重写）、sass 校准
- [ ] 验收：`vite build` + `vue-tsc --noEmit` 通过（build 脚本即该组合）

## 四、升级铁律

1. 一次一队，改完 build 验证再进下一队（跨大版本中途停 = 制造新不统一）
2. 全部精确版本号，不用 `^`/`~`（统一的目的就是同一条依赖树心智）
3. 升完在本文档第三节勾进度，commit message 注明批次
4. 组件库不换（TDesign 是本项目既有例外，全系列记档）
