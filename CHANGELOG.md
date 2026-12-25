# 变更日志

本文件记录每个发行版本的主要变化，格式参照 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.1.0/)，版本号遵循语义化版本。

## [1.0.2] - 2026-12-25

### 修复

- fix: canal.client由1.1.6升至1.1.8
- fix: fastjson2内联版本对齐2.0.66
- fix: 页脚版权去 Tencent 改心飞家政，官网页脚换本仓文档入口
- fix(orders): 分片数据源账号与测试文件语法，订单 4 服务可启动
- fix(config): 自动装配声明里的旧包名 com.xinfei.* 改为 com.itxinfei.housekeeping.*
- fix(config): 数据源库名对齐 88 实际库 itxinfei_housekeeping_*
- fix: 修正家政 Redis 自动配置注册与分片数据源账号
- fix: 修正 ShardingSphere 自动配置注册名（旧包名 com.xinfei 改为实际包名）

### 文档与维护

- docs: 官网与演示链接切换到 Cloudflare Pages
- docs: 官网与演示链接切换到 Cloudflare Pages
- chore: 补齐开源协作基建（CODEOWNERS / dependabot / 行为准则）
- docs(readme): 开头点明克隆后跑不起来是正常的，避免重复提问
- build: 加 .mvn/jvm.config 抑制 lombok 在 JDK25 的 Unsafe 弃用告警
- style: 清理代码中的他人署名，统一为 itxinfei
- style: 全站字体改用免费可商用的思源黑体（Noto Sans SC），清除商业字体声明
- style: 全站字体改用免费可商用的思源黑体（Noto Sans SC），清除商业字体声明
- chore: 清理后端旧代号与启动脚本命名
- docs: SQL 注释与脚本内 jar 名去旧代号 xfjz
- chore(env): 清掉最后一个失效主机地址，导入脚本默认值对齐 88
- chore(env): 部署环境口径统一到 192.168.20.88，移除已下线主机引用
- docs(trade): PayApp 注释里的旧简称改为 itxinfei-takeout / itxinfei-finance
- chore: 部署脚本与代码内品牌文案统一为心飞家政（xxl-job 执行器标题/支付备注/审核文案）
- docs: 业务定位统一为「家政服务 · 上门维修」，品牌定稿心飞家政
- docs: 清理家政设计与支付沙箱脚本旧项目名
- chore: 同步 lockfile（依赖去 ^/~ 钉版后）
- chore: 同步 admin-vue3 lockfile（TDesign 钉版 1.20.11）
- chore: 前端依赖去 ^/~，钉精确版本
- chore: 删除误建的嵌套重复目录（内层仅一个孤立 package-lock）
- …… 另 7 条

### 其它

- rules: AGENTS.md 按规则源刷新（版本基线指针 + 文档入口注入）


## [1.0.1] - 2026-12-20

### 变更

- build: Spring Boot 基线保持 `4.0.10`（2026-11-30 定版），不采用 `4.1.3`/`4.2.0`：Spring Cloud 2025.1.x 适配线与 2026.0（配 4.2）仍在 RC，本仓分库分表 + ShardingSphere 组合仅在 4.0.x 验证过。基线见 `docs/方案设计/02-技术栈选型与架构.md` §1。

### 新增

- `scripts/release.ps1`：读取根 POM 版本与 CHANGELOG 段落，经 Gitee OpenAPI 自动创建或更新发行版，重复执行幂等
- `CODE_OF_CONDUCT.md`、`SECURITY.md`：社区行为准则与漏洞报告流程

### 优化

- 发版流程改为脚本自动化优先，网页表单降为无令牌时的保底路径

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
- 品牌：`itxinfei-housekeeping` / 心飞家政
- 版本号由 `1.0-SNAPSHOT` 收敛为 `1.0.0`，各 `itxinfei-housekeeping-framework` 子模块补齐父 POM 相对路径，首次克隆即可构建，无需先安装父 POM

### 优化

- 登录背景改 WebP（3.33MB → 150KB），头像与文档配图批量压缩，前端图片总量约从 12MB 降至 2MB
- 清理课程模板残留：物流项目 README、历史截图、演示 GIF、空文件与微信私有配置

### 修复

- 订单服务与基础服务的日终对账缺口：以 `serve_sync` 为真源补齐缺失索引、删除幽灵文档、覆盖漂移数据
- 支付 / 退款日终对账的僵死单渠道复核回写与补偿通知，差异落 `reconciliation_diff` 表
- 服务下架状态回退草稿入口，同步清理同步表与缓存
