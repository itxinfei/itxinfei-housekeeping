# itxinfei-housekeeping · Gitee 项目自荐文案

> 用途：在 Gitee 仓库页点项目名旁的 ⭐ 自荐入口，把下面对应字段复制进去。
> 文案只写仓库内可核实的事实，不含无法验证的形容词。

---

## 一、自荐弹窗字段（直接复制）

**项目名称**
心飞家政 · 家政服务 · 上门维修 O2O（itxinfei-housekeeping）

**仓库地址**
https://gitee.com/itxinfei/itxinfei-housekeeping

**开源协议**
Apache-2.0（项目由心飞 itxinfei／心飞为你飞 开发维护，第三方依赖许可以各自上游发布物为准，归属声明见 README「版权与 License」与 NOTICE）

**一句话简介**
用户下单、机构接单、平台抽成一条链路跑完的家政服务 · 上门维修 O2O 系统：运营后台、机构端、服务人员端、用户端四端一体；订单用状态机驱动、按压力拆服务，支持 B2B2C 与 C2B2C 两种业务模式。

**项目亮点**（对应 README「60 秒看懂」「关键数字」「为什么选它」，均有仓库内证据）

- 订单按压力分层：manager 管生命周期、seize 管抢单、dispatch 管派单、history 管历史，秒级并发与低频事务互不拖死。
- 状态机驱动：spring-statemachine 约束订单每一跳，状态推进可查、可回放。
- 两种业务模式：B2B2C 与 C2B2C 只在「服务由谁上架」上有区别，共用一套订单与结算模型。
- 规模：10 个可部署服务、14 个框架组件、4 类前端端（运营后台 / 机构端 / 用户 H5 / 小程序·App）。
- 数据层完整：ShardingSphere 分库分表、Seata 分布式事务、Canal + RabbitMQ 异构同步、Elasticsearch 检索与地理定位。
- 框架升级记录：早期版本 Spring Boot 2.7 / JDK 11 升到 4.0.10 / JDK 25，踩坑与修法都留了记录。

**在线体验**
- 官网：https://itxinfei-housekeeping.pages.dev/itxinfei-housekeeping/
- 运营后台演示：https://itxinfei-housekeeping.pages.dev/itxinfei-housekeeping/demo/admin/
- 机构端：https://itxinfei-housekeeping.pages.dev/itxinfei-housekeeping/demo/staff/
- 用户端：https://itxinfei-housekeeping.pages.dev/itxinfei-housekeeping/demo/user/
- GitHub Pages 备用：https://itxinfei.github.io/itxinfei-housekeeping/
- 演示站为静态假数据；机构端 build 先跑 vue-tsc 类型检查，用户端 H5 定位不可靠时有兜底坐标。

**项目文档**
README 已按「是什么 → 60 秒看懂 → 三条主线 → 关键数字 → 为什么选它 → 功能 → 界面 → 架构 → 技术栈 → 启动 → 边界」组织；`docs/` 下有业务模块图、核心业务流程与交互流程图、架构图。版权边界在 README 与 NOTICE 中如实写明。

---

## 二、三条审核规则的应对说明

| 规则 | 本项目的应对 |
| --- | --- |
| 人工审核，介绍完善、质量高才推荐 | README 结构完整、有真实工作台与登录截图、关键数字注明统计口径；本文件把证据集中摆出 |
| 编辑可能调整描述 | 全文只写可核实事实，无夸大形容词；版权与授权边界如实写明，不隐瞒二次开发来源 |
| 一个工作日未推荐视为拒绝 | 建议工作日 9:00–11:00 提交；若未过，隔几天核对仓库活跃度后重试 |

---

## 三、提交前自查（逐项确认再点提交）

- [ ] 仓库为公开可见（已核实 Gitee 侧 `private=false`）
- [ ] 仓库根目录有 LICENSE 文件（Apache-2.0，附 NOTICE 说明版权边界）
- [ ] 上面演示地址在本机浏览器能打开、能看到界面
- [ ] 文案里的数字与 README「关键数字」一致（10 / 14 / 2 / 4）
- [ ] Gitee 网页端「开源许可证」字段已补选（当前未设置，见优化清单）
- [ ] 提交时间落在工作日白天

---

## 四、若首次未获推荐

1. 不追问审核员主观判断（官方未公开量化标准）。
2. 先确认仓库近期有提交、Issue 有响应——社区经验里反复出现的加分项。
3. 对照 README 优化指南补证据：演示地址是否真能进、截图是否真实、启动命令是否跑得通。
4. 隔几天换工作日时段重试一次；社区有同一项目多次提交后通过的先例。
