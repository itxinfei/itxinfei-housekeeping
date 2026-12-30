<p align="center"><img src="docs/brand/banner.png" alt="心飞家政 · ITXINFEI HOUSEKEEPING" width="100%"/></p>

<h1 align="center">心飞家政</h1>

<p align="center">
  <b>用户下单、机构接单、平台抽成，一条链路跑完的家政服务 · 上门维修 O2O 服务端</b><br/>
  四端一体，10 个可部署服务 + 14 个框架组件，B2B2C / C2B2C 两种模式共用一套订单与结算模型
</p>

<p align="center">
  <b>GitHub Pages</b>　
  <a href="https://itxinfei-housekeeping.pages.dev/"><b>🌐 官网</b></a> ·
  <a href="https://itxinfei-housekeeping.pages.dev/demo/admin/"><b>🖥 后台演示</b></a> ·
  <a href="https://itxinfei-housekeeping.pages.dev/demo/staff/"><b>👷 服务人员端</b></a> ·
  <a href="https://itxinfei-housekeeping.pages.dev/demo/user/"><b>📱 用户端</b></a>
</p>

<p align="center">
  <b>Cloudflare</b>　
  <a href="https://itxinfei-housekeeping.pages.dev/"><b>🌐 官网</b></a> ·
  <a href="https://itxinfei-housekeeping.pages.dev/demo/admin/"><b>🖥 后台演示</b></a> ·
  <a href="https://itxinfei-housekeeping.pages.dev/demo/staff/"><b>👷 服务人员端</b></a> ·
  <a href="https://itxinfei-housekeeping.pages.dev/demo/user/"><b>📱 用户端</b></a>
</p>

<p align="center">
  <a href="https://gitee.com/itxinfei/itxinfei-housekeeping" target="_blank">Gitee</a> ·
  <a href="https://github.com/itxinfei/itxinfei-housekeeping" target="_blank">GitHub</a> ·
  <a href="https://gitee.com/itxinfei/itxinfei-housekeeping/releases">版本发布</a>
</p>

<p align="center">
  <a href="https://gitee.com/itxinfei/itxinfei-housekeeping/stargazers"><img src="https://gitee.com/itxinfei/itxinfei-housekeeping/badge/star.svg?theme=gvp" alt="star"></a>
  <a href="https://gitee.com/itxinfei/itxinfei-housekeeping/members"><img src="https://gitee.com/itxinfei/itxinfei-housekeeping/badge/fork.svg?theme=gvp" alt="fork"></a>
</p>

<p align="center">
  <img src="docs/badges/jdk.svg" alt="Java 25"/>
  <img src="docs/badges/spring-boot.svg" alt="Spring Boot 4.0.10"/>
  <img src="docs/badges/spring-cloud.svg" alt="Spring Cloud 2025.1.5"/>
  <img src="docs/badges/spring-cloud-alibaba.svg" alt="Spring Cloud Alibaba 2025.1.0.0"/>
  <img src="docs/badges/license.svg" alt="License Apache-2.0"/>
</p>

<p align="center"><b>简体中文</b> · <a href="README.en.md">English</a></p>

<p align="center"><sub>演示站为静态 mock 数据，不对接真实后端；入口访问码 <code>itxinfei</code>（Cloudflare 与 GitHub Pages 一致），演示账号 <code>admin / 123456</code> 已预填。完整后端需按「快速开始」本地部署。GitHub Pages 为备用镜像。</sub></p>

**是什么：** 一套覆盖用户下单、机构抢单/派单、上门维修、结算抽成的家政服务 · 上门维修 O2O 服务端；运营后台、机构端、用户端共用一套订单模型。

> **⚠️ 先说清楚：克隆下来跑不起来是正常的**
>
> 本仓库只开放源码，不含建库脚本。数据库表结构与初始化数据随商业授权 / 私有化部署交付，克隆后启动连不上数据源属于预期现象，不是文件漏传。
>
> - **只想知道长什么样** → 点上面的演示地址，静态 mock 数据，不用装任何东西。
> - **要能真跑起来** → 拿预置虚拟机镜像（数据库、缓存、注册中心、消息队列全部配好，导入即用），或走私有化交付同时获取建库脚本。
> - **只想读代码、看架构** → 完全不受影响。
>
> 联系方式见文末。

## 60 秒看懂

| 你关心的 | 这套系统怎么处理 |
| --- | --- |
| 订单状态乱 | `spring-statemachine` 管生命周期，每一跳都有约束，不靠散落的 if-else |
| 抢单和订单管理互相拖累 | 按压力拆成 manager / seize / dispatch / history 四个工程，秒级抢单和低频事务分开跑 |
| 区域服务怎么隔离 | 运营按区域上架服务，用户按定位取本区域服务，机构/服务人员设服务范围和技能 |
| 用户、机构、平台怎么协同 | 用户下单进池 → 机构抢单或系统派单 → 上门完成 → 结算 → 平台按比例抽成 |
| 一套后端怎么撑多端 | 运营后台 / 机构端 Vue 3，用户端 uni-app 出 H5 / 小程序 / App，共用接口 |
| 老框架升级怎么落地 | 早期版本 Spring Boot 2.7 / JDK 11 升到 4.0.10 / JDK 25，踩坑和修法都留了记录 |

## 三条主线

```text
用户侧：定位 → 选服务 → 下单支付 → 订单进池 → 上门服务 → 完成 / 评价
机构侧：设服务范围与技能 → 抢单 / 接派单 → 上门 → 结算
平台侧：区域上架 → 定价 → 调度 / 抽成 → 对账
```

三条线共用一套订单与结算模型，B2B2C 和 C2B2C 只在“服务由谁上架”上有区别。

## 关键数字

| 指标 | 结果 |
| --- | --- |
| 可部署服务 | **10 个** |
| 框架组件 | **14 个** |
| 业务模式 | **2 种**（B2B2C / C2B2C） |
| 前端形态 | **4 类端**（运营后台 / 机构端 / 用户 H5 / 小程序·App） |

<sub>按仓库模块与文档统计，不是宣传口径。</sub>

## 为什么选它

| 差异点 | 做到什么 |
| --- | --- |
| 订单按压力分层 | manager 管生命周期、seize 管抢单、dispatch 管派单、history 管历史；秒级并发和低频事务互不拖死 |
| 状态机驱动 | 订单每一跳由 `spring-statemachine` 约束，状态推进可查、可回放 |
| 数据层完整 | ShardingSphere 分库分表、Seata 分布式事务、Canal + RabbitMQ 异构同步、Elasticsearch 检索与地理定位 |
| 四端一体 | 运营后台 / 机构端 / 用户端共用一套接口，用户端一套代码出 H5 / 小程序 / App |
| 版本升到新基线 | Spring Boot 4.0.10 + JDK 25；javax→jakarta、ES 客户端重写、Boot 4 starter 替换都有记录 |
| 发版可复现 | `build.ps1` → `package.ps1` → `release.ps1`，产物固定为 `release/itxinfei-housekeeping-<版本>.zip` |

## 界面

<div align="center">
<img src="docs/images/screens/admin-login.png" width="78%" alt="运营后台登录">
</div>

<p align="center"><sub>运营后台登录 · 机构端与平台后台共用</sub></p>

<div align="center">
<img src="docs/images/screens/admin-dashboard.png" width="100%" alt="运营后台工作台">
</div>

<p align="center"><sub>工作台 · 今日订单、经营分析、订单趋势（mock 数据）</sub></p>

<div align="center">
<img src="docs/itxinfei-housekeeping-workbench.png" width="100%" alt="运营工作台实拍">
</div>

<p align="center"><sub>运营工作台 · 快捷入口、经营分析、订单 / 营业分析（本地演示数据）</sub></p>

<div align="center">
<img src="docs/screenshots/demo-staff.png" width="100%" alt="服务人员端接单大厅">
</div>

<p align="center"><sub>服务人员端 · 接单大厅（在线演示站实拍，静态演示数据）</sub></p>

<div align="center">
<img src="docs/screenshots/demo-user-01.png" width="100%" alt="用户端首页">
</div>

<p align="center"><sub>用户端 · 服务首页（在线演示站实拍，静态演示数据）</sub></p>

## 业务模型

家政服务 · 上门维修 O2O 平台的服务端。三种角色、两种模式，共用一套订单与结算模型。

| 角色 | 干什么 |
| --- | --- |
| 用户 | 小程序 / H5 里按定位找服务、下单、支付 |
| 服务人员 / 机构 | 设置服务范围和技能，抢单或接派单，上门服务 |
| 运营方 | 按区域上架服务、定价、管区域、看结算 |

- **B2B2C**：机构挂服务，平台撮合抽成，适合有资质的家电维修、水电维修、管道疏通等上门维修公司。
- **C2B2C**：用户发需求，机构或个人接单，适合零散需求和非标服务。

两者的唯一区别是服务由谁上架，订单与结算模型完全一致。

**业务闭环：** 运营在某区域上架服务 → 用户按定位取到本区域服务并下单支付 → 订单进池 → 服务人员或机构抢单、或系统派单 → 上门完成、结算、平台按比例抽成。

完整流程图见 [项目核心业务流程](docs/images/项目核心业务流程.png)，两种模式对比：

<div align="center">
<img src="docs/images/B2B2C与C2B2C的区别.png" width="72%" alt="B2B2C 与 C2B2C 的区别">
</div>

## 服务拆分

| 服务 | 职责 |
| --- | --- |
| `itxinfei-housekeeping-gateway` | 网关：过滤、负载、路由 |
| `itxinfei-housekeeping-customer` | 用户、服务人员、机构管理 |
| `itxinfei-housekeeping-foundations` | 服务管理、区域管理 |
| `itxinfei-housekeeping-orders` | 订单域，内含 manager / seize / dispatch / history 四个工程 |
| `itxinfei-housekeeping-trade` | 小程序支付、退款 |
| `itxinfei-housekeeping-market` | 优惠券、活动 |
| `itxinfei-housekeeping-publics` | 上传、定位等通用能力 |
| `itxinfei-housekeeping-api` | 微服务间远程调用接口 |
| `itxinfei-housekeeping-framework` | 架构封装：mvc / rabbitmq / es / mysql / redis / statemachine / seata / canal-sync 等 14 个组件 |
| `itxinfei-housekeeping-admin-vue3` / `itxinfei-housekeeping-app-uniapp` | 前端两套工程，见“前端工程” |

<div align="center">
<img src="docs/images/项目架构.png" width="88%" alt="心飞家政 系统架构">
</div>

## 技术栈

| 层 | 选型 |
| --- | --- |
| 后端 | JDK 25 · Spring Boot 4.0.10 · Spring Cloud 2025.1.5 · Spring Cloud Alibaba 2025.1.0.0 |
| 注册配置 | Nacos 3.3.1 |
| 数据 | MySQL 8.4.13 · MyBatis-Plus · ShardingSphere 5.5.3 · Seata 2.6.0 |
| 缓存与检索 | Redis 8.10.3 · Redisson · Elasticsearch（检索 + 地理定位） |
| 消息与同步 | RabbitMQ · Canal 异构数据同步 |
| 调度与治理 | XXL-JOB · Sentinel · sa-token · 状态机 · Knife4j |

## 前端工程

| 工程 | 面向 | 技术栈 | 本地端口 |
| --- | --- | --- | --- |
| `itxinfei-housekeeping-admin-vue3` | 机构端 / 平台后台 | Vue 3 + TypeScript + TDesign + Vite + Pinia | 5173 |
| `itxinfei-housekeeping-app-uniapp` | 家庭用户（H5 / 小程序 / App） | uni-app（Vue 3）+ Vite + uni-ui | 8080 |

两套前端统一走 `/api` 前缀，Vite 代理到网关 `http://localhost:11500`。后端换地址只改代理一处：`itxinfei-housekeeping-admin-vue3/src/config/proxy.ts`、`vite.config.ts` 和 `itxinfei-housekeeping-app-uniapp/vite.config.js`。

```bash
cd itxinfei-housekeeping-admin-vue3
npm install
npm run dev       # mock 模式，不依赖后端
npm run dev:pro   # 连真实网关
```

用户端建议用 HBuilderX 导入后运行到 H5 或微信小程序。

两个容易踩的点：机构端是 TS 工程，`npm run build` 会先跑 `vue-tsc --noEmit`，类型不过不出包；用户端 H5 浏览器定位不可靠，`utils/h5Data.js` 里有兜底坐标，拿不到定位也不会白屏。

## 快速开始

环境：JDK 25、Maven 3.9+、MySQL、Redis、Nacos、RabbitMQ、Elasticsearch、Canal、XXL-JOB。中间件不少，全起一遍对机器有要求，完整清单与部署步骤见 [环境与部署手册](docs/环境与部署手册.md)。

```bash
git clone https://gitee.com/itxinfei/itxinfei-housekeeping.git
cd itxinfei-housekeeping
mvn clean install
```

启动顺序有讲究，按“网关 → 客户 → 通用 → 基础 → 订单 → 交易 → 营销”来。下面每行开一个终端，在仓库根目录执行：

```bash
mvn -f itxinfei-housekeeping-gateway/pom.xml spring-boot:run
mvn -f itxinfei-housekeeping-customer/pom.xml spring-boot:run
mvn -f itxinfei-housekeeping-publics/pom.xml spring-boot:run
mvn -f itxinfei-housekeeping-foundations/pom.xml spring-boot:run
mvn -f itxinfei-housekeeping-orders/itxinfei-housekeeping-orders-manager/pom.xml spring-boot:run
mvn -f itxinfei-housekeeping-orders/itxinfei-housekeeping-orders-seize/pom.xml spring-boot:run
mvn -f itxinfei-housekeeping-orders/itxinfei-housekeeping-orders-dispatch/pom.xml spring-boot:run
mvn -f itxinfei-housekeeping-orders/itxinfei-housekeeping-orders-history/pom.xml spring-boot:run
mvn -f itxinfei-housekeeping-trade/pom.xml spring-boot:run
mvn -f itxinfei-housekeeping-market/pom.xml spring-boot:run
```

Canal 有个坑：起之前先在 MySQL 执行 `reset master` 并删掉旧的 `meta.dat`，否则位点对不上，同步不生效。

数据库脚本在 `sql/` 目录。服务起来后，Knife4j 接口文档：

| 服务 | 地址 |
| --- | --- |
| 客户管理 | `http://localhost:8080/doc.html` |
| 订单 | `http://localhost:8081/doc.html` |
| 基础 | `http://localhost:8082/doc.html` |
| 营销 | `http://localhost:8083/doc.html` |
| 交易 | `http://localhost:8084/doc.html` |

在线演示站（`docs/demo/`，入口访问码 `itxinfei`、演示账号 `admin / 123456`）为静态 mock 数据，不连真实后端；完整服务端需按上面的启动顺序本地部署。

## 版本与发行

当前版本 **v1.0.0**，版本号唯一真源是根 `pom.xml` 的 `<version>`，标签格式 `v<主>.<次>.<修订>`。发版后开发线已推进到 `1.0.1-SNAPSHOT`，不要在正式号上继续堆改动。

发版三件套：`scripts/build.ps1` → `scripts/package.ps1` → `scripts/release.ps1`；产物为 `release/itxinfei-housekeeping-1.0.0.zip`。详细步骤见 [发版与发行流程](docs/发版与发行流程.md)，变更历史见 [CHANGELOG.md](CHANGELOG.md)。

发行版见 [Gitee Releases](https://gitee.com/itxinfei/itxinfei-housekeeping/releases)。

## 文档

| 内容 | 路径 |
| --- | --- |
| 文档总览 | [`docs/README.md`](docs/README.md) |
| 环境与部署 | [`docs/环境与部署手册.md`](docs/环境与部署手册.md) |
| 改造与升级 | [`docs/改造与升级记录.md`](docs/改造与升级记录.md) |
| 方案设计 | [`docs/方案设计/`](docs/方案设计) |
| 需求基线 | [`docs/需求文档/README.md`](docs/需求文档/README.md) |

- [模块与接口.md](docs/模块与接口.md)
- [api.html](docs/api.html)
- [doc.html](docs/doc.html)
- [02-部署与运维.md](docs/wiki/02-部署与运维.md)
- [03-中间件与数据部署方案.md](docs/方案设计/03-中间件与数据部署方案.md)
- [04-中间件部署实录-192.168.20.88.md](docs/方案设计/04-中间件部署实录-192.168.20.88.md)
- [10-数据模型与接口契约.md](docs/需求文档/10-数据模型与接口契约.md)

## 上游来源与归属

本项目并非从零原创，包含源自以下公开项目的代码或设计元素（上游名称依据本地提交记录、包结构与代码特征核对）：

- **云岚到家（jzo2o，黑马 / 传智课程体系项目）**：二次开发。该部分原始著作权归原作者所有，许可以其上游发布时附带的许可证为准（原始许可尚待核实，需人工确认后方可再许可）。

本仓 LICENSE 仅覆盖我方改写与新增的部分，不构成对上游代码的再许可。如需将上游部分用于闭源商用，请自行联系原作者取得授权；来源说明另见根目录 NOTICE。

## 边界

- 当前是学习归档项目，基于公开的家政 O2O 公开项目二次开发，不是从零原创。
- 没有公共演示环境，需要本地部署。
- 支付保持测试模式：`pay.realEnabled=false`，沙箱直通，不产生真实扣款；真实商户号、私钥、证书、V3 密钥、回调域名上线前再填并联调。
- 未做生产部署和长时间稳定性压测。

## 联系

技术问题、bug 反馈、合作与闭源商用授权，都可以直接找我：

- 邮箱：[itxinfei@gmail.com](mailto:itxinfei@gmail.com)
- QQ：747011882 · QQ 群：[661543188](https://qm.qq.com/cgi-bin/qm/qr?k=gNgch-wCkfUu-QbI7DZSudrax2BN7vY0)
- 微信公众号：心飞为你飞 · 扫码关注
  <img src="wechat-qr.jpg" alt="心飞为你飞 公众号二维码" width="160">
- Gitee：[gitee.com/itxinfei](https://gitee.com/itxinfei) · GitHub：[github.com/itxinfei](https://github.com/itxinfei)

## 版权与 License

本项目基于公开的家政 O2O 公开项目二次开发，原始代码著作权归原作者所有。作者改造与新增的部分（服务拆分调整、品牌更名、文档、配置与部署脚本）以 **Apache-2.0** 授权，见 [LICENSE](LICENSE)；该授权不覆盖原始代码，也不构成对其再许可，完整归属见 [NOTICE](NOTICE)。

参与方式见 [CONTRIBUTING.md](CONTRIBUTING.md)，社区准则见 [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md)，漏洞报告见 [SECURITY.md](SECURITY.md)。

维护者 [itxinfei](https://gitee.com/itxinfei) ｜ [gitee.com/itxinfei/itxinfei-housekeeping](https://gitee.com/itxinfei/itxinfei-housekeeping) ｜ itxinfei@gmail.com

---

仓库：[gitee.com/itxinfei/itxinfei-housekeeping](https://gitee.com/itxinfei/itxinfei-housekeeping)　·　[github.com/itxinfei/itxinfei-housekeeping](https://github.com/itxinfei/itxinfei-housekeeping)<br>
官网：[itxinfei-housekeeping.pages.dev](https://itxinfei-housekeeping.pages.dev/)　·　[itxinfei-housekeeping.pages.dev](https://itxinfei-housekeeping.pages.dev/)

## 商业交付方案

本仓源码以 Apache-2.0 协议开源，可自由修改与商用，不收授权费。若需要在此基础上部署上线、按你的业务改造，或由我方承担交付，请先看方案：

- [在线查看方案](docs/paid/商业交付方案-housekeeping.md)　|　[下载 Word 版](docs/paid/商业交付方案-housekeeping.docx)
- 咨询与报价：itxinfei@gmail.com