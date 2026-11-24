<h1 align="center">心飞家政 · xfjz</h1>

<h4 align="center">四端一体的家政 O2O 平台服务端 —— 用户下单、机构接单、平台抽成，一条链路跑完</h4>

<p align="center">
  <a href="https://gitee.com/itxinfei/xfjz/stargazers"><img src="https://gitee.com/itxinfei/xfjz/badge/star.svg?theme=gvp" alt="star"></a>
  <a href="https://gitee.com/itxinfei/xfjz/members"><img src="https://gitee.com/itxinfei/xfjz/badge/fork.svg?theme=gvp" alt="fork"></a>
  <a href="https://gitee.com/itxinfei/xfjz/releases"><img src="https://img.shields.io/badge/release-v1.0.0-2563eb.svg" alt="release"></a>
  <img src="https://img.shields.io/badge/%E4%B8%9A%E5%8A%A1-%E5%AE%B6%E6%94%AC%20O2O-important.svg" alt="business">
  <img src="https://img.shields.io/badge/status-%E5%AD%A6%E4%B9%A0%E5%BD%92%E6%A1%A3-lightgrey.svg" alt="status">
  <img src="https://img.shields.io/badge/license-Apache--2.0-blue.svg" alt="license">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/JDK-25-ED8B00.svg?logo=openjdk&logoColor=white" alt="jdk">
  <img src="https://img.shields.io/badge/Spring%20Boot-4.1.3-6DB33F.svg?logo=springboot&logoColor=white" alt="spring">
  <img src="https://img.shields.io/badge/Spring%20Cloud%20Alibaba-2025.1.0.0-6DB33F.svg?logo=spring&logoColor=white" alt="sca">
  <img src="https://img.shields.io/badge/Nacos-registry-2B6CB0.svg" alt="nacos">
  <img src="https://img.shields.io/badge/Redis-cache-DC382D.svg?logo=redis&logoColor=white" alt="redis">
  <img src="https://img.shields.io/badge/Elasticsearch-search-FEC514.svg?logo=elasticsearch&logoColor=white" alt="es">
  <img src="https://img.shields.io/badge/ShardingSphere-sharding-2B6CB0.svg" alt="sharding">
  <img src="https://img.shields.io/badge/Seata-distributed%20tx-2B6CB0.svg" alt="seata">
  <img src="https://img.shields.io/badge/RabbitMQ-mq-FF6600.svg?logo=rabbitmq&logoColor=white" alt="mq">
  <img src="https://img.shields.io/badge/XXL--JOB-schedule-2B6CB0.svg" alt="job">
</p>

<p align="center">
  <a href="#一亮点">亮点</a> ·
  <a href="#二业务模型">业务模型</a> ·
  <a href="#三服务拆分">服务拆分</a> ·
  <a href="#五前端工程">前端</a> ·
  <a href="#六快速开始">快速开始</a> ·
  <a href="#七版本与发行">发版</a> ·
  <a href="#八文档与版权">文档</a>
</p>

---

## 一、亮点

- **订单按压力分层**：`orders-manager` 管生命周期、`orders-seize` 管抢单、`orders-dispatch` 管派单、`orders-history` 管历史。抢单是秒级并发，订单管理是低频事务，混在一个工程里只能互相拖死，拆开才能各调各的。
- **状态机驱动流转**：订单每一跳都由 `spring-statemachine` 约束，不靠散落的 if-else 拼状态。
- **全链路微服务**：10 个可部署服务 + 14 个框架组件，Nacos 注册与配置、网关统一入口、Feign 远程调用。
- **数据层不糊弄**：ShardingSphere 分库分表、Seata 分布式事务、Canal + RabbitMQ 异构数据同步、Elasticsearch 同时承担检索与地理定位。
- **四端一体**：运营后台 / 机构端（Vue 3 + TS + TDesign）、用户端（uni-app 一套代码出 H5 / 小程序 / App），后端一套接口全撑住。
- **整套升到 SDK 天花板**：从课程版的 Spring Boot 2.7 / JDK 11 硬升到 **Spring Boot 4.1.3 + JDK 25**，javax→jakarta、ES 客户端重写、MyBatis-Plus 与 sa-token 换 boot4 starter，坑怎么踩、怎么填全记录在 [改造与升级记录](docs/改造与升级记录.md)。

## 二、业务模型

家政 O2O 平台的服务端。三种角色、两种模式，共用一套订单与结算模型。

| 角色 | 干什么 |
|---|---|
| 用户 | 小程序里按定位找服务、下单、支付 |
| 服务人员 / 机构 | 设置服务范围和技能，抢单或接派单，上门服务 |
| 运营方 | 按区域上架服务、定价、管区域、看结算 |

- **B2B2C**：机构挂服务，平台撮合抽成，适合有资质的保洁、维修公司。
- **C2B2C**：用户发需求，机构或个人接单，适合零散需求和非标服务。

两者的唯一区别是服务由谁上架，订单与结算模型完全一致。

**业务闭环**：运营在某区域上架服务 → 用户按定位取到本区域服务并下单支付 → 订单进池，服务人员或机构抢单、或系统派单 → 上门完成、结算、平台按比例抽成。

![核心业务流程](docs/images/项目核心业务流程.png)

![两种模式的区别](docs/images/B2B2C与C2B2C的区别.png)

## 三、服务拆分

| 服务 | 职责 |
|---|---|
| `xfjz-gateway` | 网关：过滤、负载、路由 |
| `xfjz-customer` | 用户、服务人员、机构管理 |
| `xfjz-foundations` | 服务管理、区域管理 |
| `xfjz-orders` | 订单域，内含 manager / seize / dispatch / history 四个工程 |
| `xfjz-trade` | 小程序支付、退款 |
| `xfjz-market` | 优惠券、活动 |
| `xfjz-publics` | 上传、定位等通用能力 |
| `xfjz-api` | 微服务间远程调用接口 |
| `xfjz-framework` | 架构封装：mvc / rabbitmq / es / mysql / redis / statemachine / seata / canal-sync 等 14 个组件 |
| `xfjz-admin-vue3` / `xfjz-app-uniapp` | 前端两套工程，见第五节 |

![架构](docs/images/项目架构.png)

## 四、技术栈

- **框架**：Spring Boot 4.1.3 · Spring Cloud 2025.1.2 · Spring Cloud Alibaba 2025.1.0.0 · JDK 25
- **注册配置**：Nacos
- **数据**：MySQL + MyBatis-Plus · ShardingSphere 5.4 分库分表 · Seata 2.0 分布式事务
- **缓存与检索**：Redis / Redisson · Elasticsearch（检索 + 地理定位）
- **消息与同步**：RabbitMQ · Canal 异构数据同步
- **调度**：XXL-JOB
- **治理与文档**：Sentinel · sa-token · 状态机 · Knife4j

## 五、前端工程

| 工程 | 面向 | 技术栈 | 本地端口 |
|---|---|---|---|
| `xfjz-admin-vue3` | 机构端 / 平台后台 | Vue 3 + TypeScript + TDesign + Vite + Pinia | 5173（Vite 默认） |
| `xfjz-app-uniapp` | 家庭用户（H5 / 小程序 / App） | uni-app（Vue 3）+ Vite + uni-ui | 8080 |

两套前端统一走 `/api` 前缀，Vite 代理到网关 `http://localhost:11500`，后端换地址只改代理一处：`xfjz-admin-vue3/src/config/proxy.ts`、`vite.config.ts` 和 `xfjz-app-uniapp/vite.config.js`。

```bash
cd xfjz-admin-vue3 && npm install && npm run dev     # mock 模式
npm run dev:pro                                      # 连真实后端
```

用户端建议用 HBuilderX 导入后运行到 H5 或微信小程序。

两个容易踩的点：机构端是 TS 工程，`npm run build` 会先跑 `vue-tsc --noEmit`，类型不过不出包；用户端 H5 浏览器定位不可靠，`utils/h5Data.js` 里有兜底坐标，拿不到定位也不会白屏。

## 六、快速开始

环境：JDK 25、Maven 3.9+、MySQL、Redis、Nacos、RabbitMQ、Elasticsearch、Canal、XXL-JOB。中间件不少，全起一遍对机器有要求，完整清单与部署步骤见 [环境与部署手册](docs/环境与部署手册.md)。

```bash
git clone https://gitee.com/itxinfei/xfjz.git
cd xfjz
mvn clean install
```

启动顺序有讲究，跟着来（网关 → 客户 → 通用 → 基础 → 订单 → 交易 → 营销）：

```bash
cd xfjz-gateway && mvn spring-boot:run
cd ../xfjz-customer && mvn spring-boot:run
cd ../xfjz-publics && mvn spring-boot:run
cd ../xfjz-foundations && mvn spring-boot:run
cd ../xfjz-orders/xfjz-orders-manager && mvn spring-boot:run
cd ../xfjz-orders-seize && mvn spring-boot:run
cd ../xfjz-trade && mvn spring-boot:run
cd ../xfjz-market && mvn spring-boot:run
```

Canal 有个坑：起之前先在 MySQL 执行 `reset master` 并删掉旧的 `meta.dat`，否则位点对不上，同步不生效。

服务起来后接口文档（Knife4j）：

| 服务 | 地址 |
|---|---|
| 客户管理 | `http://localhost:8080/doc.html` |
| 订单 | `http://localhost:8081/doc.html` |
| 基础 | `http://localhost:8082/doc.html` |
| 营销 | `http://localhost:8083/doc.html` |
| 交易 | `http://localhost:8084/doc.html` |

没有公共演示环境，只能本地部署。

![交互流程](docs/images/项目核心交互流程.jpg)

## 七、版本与发行

当前版本 **v1.0.0**，版本号唯一真源是根 `pom.xml` 的 `<version>`，标签格式 `v<主>.<次>.<修订>`。发版后开发线已推进到 `1.0.1-SNAPSHOT`，不要在正式号上继续堆改动。

发行版见 [Gitee Releases](https://gitee.com/itxinfei/xfjz/releases)，变更历史见 [CHANGELOG.md](CHANGELOG.md)，流程细则见 [发版与发行流程](docs/发版与发行流程.md)。

```powershell
.\scripts\build.ps1 -JdkHome "C:\Program Files\Java\jdk-25"
.\scripts\package.ps1 -Version 1.0.0 -SkipBuild     # 产物 release/xfjz-1.0.0.zip
$env:GITEE_TOKEN = "<Gitee 私人令牌>"
.\scripts\release.ps1 -DryRun                       # 先看将提交的内容
.\scripts\release.ps1                               # 建发行版，重复执行安全
```

`release/` 与令牌文件均已被忽略，不进仓库。

## 八、文档与版权

文档入口 [docs/README.md](docs/README.md)：方案设计、需求基线、环境部署、改造记录都在里面。参与方式见 [CONTRIBUTING.md](CONTRIBUTING.md)，社区准则 [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md)，漏洞报告 [SECURITY.md](SECURITY.md)。

本项目基于公开的家政 O2O 课程项目二次开发，原始代码著作权归原课程机构所有。作者改造与新增的部分（服务拆分调整、品牌更名、文档、配置与部署脚本）以 **Apache-2.0** 授权，见 [LICENSE](LICENSE)；该授权不覆盖原始课程代码，也不构成对其再许可，完整归属见 [NOTICE](NOTICE)。

维护者 [itxinfei](https://gitee.com/itxinfei) ｜ [gitee.com/itxinfei/xfjz](https://gitee.com/itxinfei/xfjz) ｜ itxinfei@163.com
