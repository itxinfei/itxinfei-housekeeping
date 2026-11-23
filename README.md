<h1 align="center">心飞家政 · xfjz</h1>

<h4 align="center">家政 O2O 平台的服务端 —— 用户下单、机构接单、平台抽成，一条链路走完</h4>

<p align="center">
  <a href="https://gitee.com/itxinfei/xfjz/stargazers"><img src="https://gitee.com/itxinfei/xfjz/badge/star.svg?theme=gvp" alt="star"></a>
  <a href="https://gitee.com/itxinfei/xfjz/members"><img src="https://gitee.com/itxinfei/xfjz/badge/fork.svg?theme=gvp" alt="fork"></a>
  <img src="https://img.shields.io/badge/status-%E5%AD%A6%E4%B9%A0%E5%BD%92%E6%A1%A3-lightgrey.svg" alt="status">
  <img src="https://img.shields.io/badge/%E4%B8%9A%E5%8A%A1-%E5%AE%B6%E6%94%BF%20O2O-important.svg" alt="business">
  <img src="https://img.shields.io/badge/license-Apache--2.0-blue.svg" alt="license">
  <a href="https://gitee.com/itxinfei/xfjz/releases"><img src="https://img.shields.io/badge/release-v1.0.0-2563eb.svg" alt="release"></a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/JDK-25-ED8B00.svg?logo=openjdk&logoColor=white" alt="jdk">
  <img src="https://img.shields.io/badge/Spring%20Boot-4.1.1-6DB33F.svg?logo=springboot&logoColor=white" alt="spring">
  <img src="https://img.shields.io/badge/Spring%20Cloud%20Alibaba-2025.1.2-6DB33F.svg?logo=spring&logoColor=white" alt="sca">
  <img src="https://img.shields.io/badge/Nacos-registry-2B6CB0.svg" alt="nacos">
  <img src="https://img.shields.io/badge/Redis-cache-DC382D.svg?logo=redis&logoColor=white" alt="redis">
  <img src="https://img.shields.io/badge/Elasticsearch-search-FEC514.svg?logo=elasticsearch&logoColor=white" alt="es">
  <img src="https://img.shields.io/badge/ShardingSphere-sharding-2B6CB0.svg" alt="sharding">
  <img src="https://img.shields.io/badge/Seata-distributed%20tx-2B6CB0.svg" alt="seata">
  <img src="https://img.shields.io/badge/RabbitMQ-mq-FF6600.svg?logo=rabbitmq&logoColor=white" alt="mq">
  <img src="https://img.shields.io/badge/XXL--JOB-schedule-2B6CB0.svg" alt="job">
</p>

<p align="center">
  <a href="#一这是什么">这是什么</a> ·
  <a href="#二三方角色">角色</a> ·
  <a href="#三两种运营模式">模式</a> ·
  <a href="#五服务拆分">拆分</a> ·
  <a href="#六快速开始">快速开始</a> ·
  <a href="#九版本与发行">版本与发行</a> ·
  <a href="#八来源与版权">版权</a>
</p>

---

## 一、这是什么

家政 O2O 平台的服务端。用户下单、机构与阿姨接单、平台抽成，一条链路走完。

![logo](docs/images/logo.png)

## 二、三方角色

平台上有三种人，各有各的界面和权限：

- **用户** —— 在小程序里按定位找服务、下单、支付
- **服务人员 / 机构** —— 设置服务范围和技能，抢单或接派单，上门干活
- **运营方** —— 在运营区域上架服务、定价格、管区域、看结算

## 三、两种运营模式

**B2B2C**：机构挂服务，平台撮合抽成。适合有正规资质的保洁、维修公司。

**C2B2C**：用户发需求，机构或个人接单。适合零散需求和非标服务。

两种模式共用同一套订单和结算模型，区别在服务是谁上架的。

![模式区别](docs/images/B2B2C与C2B2C的区别.png)

## 四、业务闭环

1. 运营端在某区域上架家政服务（比如北京上架日常保洁、空调维修）
2. 用户端按定位取到本区域的服务，选一项，下单支付
3. 订单进池，服务人员或机构抢单，或者系统派单
4. 上门完成，订单结算，平台按比例抽成

![核心流程](docs/images/项目核心业务流程.png)

## 五、服务拆分

| 服务 | 职责 |
|---|---|
| `xfjz-api` | 微服务间远程调用接口 |
| `xfjz-customer` | 用户、服务人员、机构管理 |
| `xfjz-foundations` | 服务管理、区域管理 |
| `xfjz-orders` | 订单生命周期、抢单、派单、历史 |
| `xfjz-trade` | 小程序支付、退款 |
| `xfjz-market` | 优惠券、活动 |
| `xfjz-publics` | 上传、定位等通用能力 |
| `xfjz-framework` | 架构封装（mvc / rabbitmq / es / mysql / redis） |
| `xfjz-gateway` | 网关：过滤、负载、路由 |

订单这块拆成了三个工程：`orders-manager` 管生命周期，`orders-seize` 管抢单，`orders-dispatch` 管派单。分开是因为抢单的并发压力和普通订单管理完全不是一个量级，混在一起会被拖死。

![架构](docs/images/项目架构.png)

### 1、技术栈

- Spring Boot 4.1.1 + Spring Cloud 2025.1.2 + Spring Cloud Alibaba 2025.1.2（JDK 25）
- Nacos 注册与配置
- Redis 缓存，Elasticsearch 检索与地理定位
- ShardingSphere 分库分表，Seata 分布式事务
- Canal + RabbitMQ 异构数据同步
- XXL-JOB 调度
- 状态机驱动订单流转
- Knife4j 接口文档

### 2、前端工程

后端跑起来之后，前端两套工程都在仓库根目录。

| 工程 | 面向 | 技术栈 | 本地端口 |
|---|---|---|---|
| `xfjz-admin-vue3` | 机构端 / 平台后台 | Vue 3 + TypeScript + TDesign + Vite + Pinia | 5173（Vite 默认） |
| `xfjz-app-uniapp` | 家庭用户（H5 / 小程序 / App） | uni-app（Vue 3）+ Vite + uni-ui | 8080 |

两套前端统一走 `/api` 前缀，由 Vite 代理到网关 `http://localhost:11500`，换后端地址只改代理一处：

- `xfjz-admin-vue3/src/config/proxy.ts` 和 `vite.config.ts`
- `xfjz-app-uniapp/vite.config.js`

```bash
cd xfjz-admin-vue3 && npm install && npm run dev
```

机构端 `npm run dev` 默认是 mock 模式，要连真实后端用 `npm run dev:pro`。用户端建议用 HBuilderX 导入后运行到 H5 或微信小程序。

两个容易踩的点：

- 机构端是 TypeScript 工程，`npm run build` 会先跑 `vue-tsc --noEmit`，类型不过就不出包。
- 用户端 H5 浏览器定位不可靠，`utils/h5Data.js` 里有兜底坐标，拿不到定位也不会白屏。

## 六、快速开始

环境：JDK 25、Maven 3.9+、MySQL、Redis、Nacos、RabbitMQ、Elasticsearch、Canal、XXL-JOB。中间件不少，全起一遍对机器有要求。

1. 拉代码并构建
2. 按顺序起服务
3. 访问接口文档

```bash
git clone https://gitee.com/itxinfei/xfjz.git
cd xfjz
mvn clean install
```

启动顺序有讲究，跟着来：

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

Canal 有个坑：起之前要先在 MySQL 执行 `reset master`，并删掉旧的 `meta.dat`，否则位点对不上，同步不生效。

接口文档（Knife4j，服务起来后访问）：

| 服务 | 地址 |
|---|---|
| 客户管理 | `http://localhost:8080/doc.html` |
| 订单 | `http://localhost:8081/doc.html` |
| 基础 | `http://localhost:8082/doc.html` |
| 营销 | `http://localhost:8083/doc.html` |
| 交易 | `http://localhost:8084/doc.html` |

本项目没有公共演示环境，只能本地部署。

![交互流程](docs/images/项目核心交互流程.jpg)

## 七、贡献

提交前跑通本地测试、pull 最新代码、按 Conventional Commits 写信息、用中文注释。

Issue 请写清是 bug、需求还是文档问题；提 PR 关联对应 issue。

## 八、来源与版权

本项目基于公开的家政 O2O 课程项目二次开发，原始代码著作权归原课程机构所有。

作者改造与新增的部分——服务拆分调整、品牌更名、文档、配置与部署脚本——以 **Apache-2.0** 授权，全文见 [LICENSE](LICENSE)。该授权不覆盖原始课程代码，也不构成对原始代码的再许可；完整归属说明见 [NOTICE](NOTICE)。

## 九、版本与发行

当前版本 **v1.0.0**，版本号唯一真源是根 `pom.xml` 的 `<version>`，标签格式 `v<主>.<次>.<修订>`。发版后开发线已推进到 `1.0.1-SNAPSHOT`，不要在正式号上继续堆改动。

发行版在 [Gitee Releases](https://gitee.com/itxinfei/xfjz/releases) 查看，每个版本附发行说明与升级注意；变更历史见 [CHANGELOG.md](CHANGELOG.md)。

构建与打包（10 个服务 JAR + 外置配置 + 管理端静态产物 + SQL + 启停脚本）：

```powershell
.\scripts\build.ps1 -JdkHome "C:\Program Files\Java\jdk-25"
.\scripts\package.ps1 -Version 1.0.0 -SkipBuild
```

产物落在 `release/xfjz-1.0.0.zip`，`release/` 已被忽略，不进仓库。

发行版不需要手点网页，脚本按 `CHANGELOG.md` 自动组装说明并调用 Gitee OpenAPI（已发布则更新，重复执行安全）：

```powershell
$env:GITEE_TOKEN = "<Gitee 私人令牌>"   # 或写入 .gitee/token，已在 .gitignore 忽略
.\scripts\release.ps1 -DryRun           # 先看将要提交的内容
.\scripts\release.ps1                   # 创建 v1.0.0 发行版
```

发版动作、检查清单、发行说明模板与回滚约定见 [发版与发行流程](docs/发版与发行流程.md)；参与方式与提交规范见 [CONTRIBUTING.md](CONTRIBUTING.md)，社区准则见 [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md)，漏洞报告见 [SECURITY.md](SECURITY.md)。

## 十、联系

维护者 [itxinfei](https://gitee.com/itxinfei) ｜ 仓库 [gitee.com/itxinfei/xfjz](https://gitee.com/itxinfei/xfjz) ｜ 邮箱 itxinfei@163.com
