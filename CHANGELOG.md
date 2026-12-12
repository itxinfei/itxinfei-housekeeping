# 变更日志

本文件记录每个发行版本的主要变化，格式参照 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.1.0/)，版本号遵循语义化版本。

## [未发布]

### 变更

- build: Spring Boot `4.1.1` → `4.1.3` 补丁位统一（**2026-11-30 定版 4.0.10 覆盖本节，4.1.3 作废**）（4.1 线最新补丁，2026-11-19 发布，4.1.x 开源支持至 2027-07-31）。不选刚 GA 的 `4.2.0`：Spring Cloud 2025.1.x 适配线与 2026.0（配 4.2）仍在 RC，本仓分库分表 + ShardingSphere 组合仅在 4.1 验证过。**禁止回退到 4.1.1/4.1.2**，基线见 `docs/方案设计/02-技术栈选型与架构.md` §1。

下一个版本 `1.0.1` 的开发线，版本号已推进为 `1.0.1-SNAPSHOT`。

### 新增

- `scripts/release.ps1`：读取根 POM 版本与 CHANGELOG 段落，经 Gitee OpenAPI 自动创建或更新发行版，重复执行幂等
- `CODE_OF_CONDUCT.md`、`SECURITY.md`：社区行为准则与漏洞报告流程

### 变更

- 发版流程第四节改为脚本自动化优先，网页表单降为无令牌时的保底路径

## [1.0.0] - 2026-11-23

首个发行版。家政 O2O 服务端与两端前端在同一仓库交付。

### 新增

- 后端 10 个可启动服务的完整打包链路：网关、客户、基础、公众、营销、交易、订单管理、抢单、派单、订单历史
- 机构端 `itxinfei-housekeeping-admin-vue3`（Vue 3 + TypeScript + TDesign）与用户端 `itxinfei-housekeeping-app-uniapp`（uni-app）纳入主仓库统一管理
- `scripts/build.ps1`：后端全量编译、管理端构建、用户端可选构建
- `scripts/package.ps1`：一键生成 `release/itxinfei-housekeeping-<版本>.zip`，含 10 个 JAR、外置配置、静态前端、建库脚本、启停脚本与版本清单
- 开源协作文件：`CONTRIBUTING.md`、`.gitee` 的 Issue / PR 模板、[发版与发行流程](docs/发版与发行流程.md)
- `.gitattributes` 统一换行与二进制标记，`.gitignore` 覆盖前端产物、IDE 私有配置与本地备份文件

### 变更

- 技术栈升级到 Spring Boot 4.1.1 + Spring Cloud 2025.1.2 + JDK 25，组件映射与踩坑记录见 [改造与升级记录](docs/改造与升级记录.md)
- 品牌由 `jzo2o` / 云岚到家改造为 `itxinfei-housekeeping` / 心飞家政
- 版本号由 `1.0-SNAPSHOT` 收敛为 `1.0.0`，各 `itxinfei-housekeeping-framework` 子模块补齐父 POM 相对路径，首次克隆即可构建，无需先安装父 POM

### 优化

- 登录背景改 WebP（3.33MB → 150KB），头像与文档配图批量压缩，前端图片总量约从 12MB 降至 2MB
- 清理课程模板残留：物流项目 README、课程截图、演示 GIF、空文件与微信私有配置

### 修复

- 订单服务与基础服务的日终对账缺口：以 `serve_sync` 为真源补齐缺失索引、删除幽灵文档、覆盖漂移数据
- 支付 / 退款日终对账的僵死单渠道复核回写与补偿通知，差异落 `reconciliation_diff` 表
- 服务下架状态回退草稿入口，同步清理同步表与缓存
