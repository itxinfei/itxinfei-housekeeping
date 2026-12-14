# 心飞家政 · Wiki

面向使用者与二次开发者的操作手册。仓库 README 讲「这是什么」，这里讲「怎么跑起来、怎么发到服务器、怎么改」。

## 入口

| 内容 | 链接 |
|---|---|
| 30 分钟跑起来 | [01-快速开始.md](./01-快速开始.md) |
| 部署与运维 | [02-部署与运维.md](./02-部署与运维.md) |
| 二次开发 | [03-二次开发.md](./03-二次开发.md) |
| 项目约定（仓库根） | [AGENTS.md](https://gitee.com/itxinfei/itxinfei-housekeeping/blob/master/AGENTS.md)（命名定版 / 配置落点 / 版本基线） |
| 运维与改造记录 | `环境与部署手册.md`、`改造与升级记录.md`、`工程质量与规范建设.md`（仓库本地维护，未随仓库公开） |
| 方案设计与需求基线 | `docs/方案设计/`、`docs/需求文档/`（仓库本地维护，未随仓库公开） |
| 源码 | <https://gitee.com/itxinfei/itxinfei-housekeeping> |
| 发行版 | <https://gitee.com/itxinfei/itxinfei-housekeeping/releases>（当前 v3.0.0） |
| 项目官网 | <https://itxinfei.github.io/itxinfei-housekeeping/> · <https://itxinfei-housekeeping.pages.dev/> |

## 适用读者

- 想本地跑通：看 [01-快速开始](./01-快速开始.md)。
- 要上测试/生产机：看 [02-部署与运维](./02-部署与运维.md)。
- 要加服务或改链路：先看 [03-二次开发](./03-二次开发.md)，再读仓库根 `AGENTS.md`（命名定版、配置落点、版本基线都以它为准）。

## 一句话定位

家政 O2O 平台的服务端：三种角色（用户 / 服务人员与机构 / 运营）、两种模式（B2B2C / C2B2C），共用一套订单与结算模型。Spring Boot 4.0.10 + JDK 25 微服务架构，10 个可启动服务 + 2 套前端（Vue 3 管理端 / uni-app 用户端）。**支付保持测试模式，无公共演示环境。**
