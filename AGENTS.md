# xfjz 项目约定（心飞家政）

> 本文件是仓库级约定，供人和 AI agent 读取。**改动前先读，改完对照。**

## 一、命名已定版，禁止回退

库名、账号、Nacos 命名空间在 2026-11-25 完成统一，之后**不得改回旧名**：

| 旧名（已废弃并已 DROP） | 现名（唯一合法） |
| --- | --- |
| `xinfei-orders` | `xfjz_orders`（ShardingSphere 逻辑库） |
| `xinfei-orders-0/-1/-2` | `xfjz_orders_0/_1/_2` |
| `xinfei-orders-history` | `xfjz_orders_history` |
| `xinfei-trade` | `xfjz_trade` |
| `xinfei-customer` | `xfjz_customer` |
| `xinfei-foundations` | `xfjz_foundations` |
| `xinfei-market` | `xfjz_market` |
| 账号 `xf`（MySQL） | 账号 `xfjz`（只授上面 9 个库） |
| Nacos namespace `xinfei-jz` | `xfjz` |

规则一句话：**项目代号即全部**。库名 = `xfjz_<微服务子域>`，账号 = 库名，Nacos namespace = `xfjz`，对象存储桶 = `xfjz`，Redis key 前缀 = `xfjz:`。

禁止行为：

- 禁止把 `xfjz_*` 改回 `xinfei-*`。旧库已删除，改回去会 `Unknown database`
- 禁止给库名加前缀后缀（`xf_xfjz`、`xfjz_db`、`xfjz_prod`）
- 禁止把 Nacos namespace 改回 `xinfei-jz`（那份配置是旧库名，已不再维护）
- 禁止使用 `GRANT ALL ON *.*`，一律按库授权

## 二、配置落点（改名/换库时必须同步改的 7 处）

1. `xfjz-orders/xfjz-orders-base/src/main/resources/shardingsphere-jdbc-{dev,test,prod}.yml`
   —— 分片订单库通用规则：`databaseName`、`dataSources`（`xfjz_orders_0/_1/_2`）的 key 与 `url`、`actualDataNodes`、`algorithm-expression`、`username`。**不含历史库**
1a. `xfjz-orders/xfjz-orders-history/src/main/resources/shardingsphere-jdbc-{dev,test,prod}.yml`
   —— orders-history 服务专用规则：单库 `xfjz_orders_history`、不分片、不挂广播表。classpath 同名文件优先于 `xfjz-orders-base` 内的通用文件；改历史库连接只动这一份，不要把 history 节点加回通用 yml
2. 各服务 `src/main/resources/application.yml` 的 `mysql.db-name`
3. Nacos `xfjz` 命名空间下 `shared-mysql.yaml`（`username`）与各服务专属 yaml
4. Nacos `shared-tidb.yaml`（orders-history 专用数据源，直连 `xfjz_orders_history`）
5. `deploy/mysql-init/01-databases.sql`
6. `sql/*.sql` 建表脚本的 `USE` / 库名
7. 各服务 `application-dev.yml` 的 `spring.cloud.nacos.*.namespace`
8. **运行环境变量**：prod profile 的 `application-prod.yml` 里 Nacos 四项全是 `${NACOS_ADDR}` 这类占位符，没有默认值，实际值来自 IDE Run Configuration 或启动脚本。本地 IDEA 里若写过 `NACOS_NAMESPACE=xinfei-jz`，必须改成 `xfjz`，否则改了 yml 也不生效

## 三、端口与账号

- 端口：`xfjz` 占 **11500–11510**（gateway 11500、customer 11502、publics 11503、orders-manager 11504、trade 11505、orders-seize 11506、orders-dispatch 11507、orders-history 11508、foundations 11509、market 11510）。不要再往 8521 段分配
- MySQL：`192.168.20.88:3306`，账号 `xfjz` / `123456`，库见上表
- Nacos：`192.168.20.88:8848`，账号 `nacos` / `123456`，namespace `xfjz`

## 四、存量例外（知道就好，别顺手改）

- Seata 事务组仍叫 `xinfei_tx_group`：已在 Seata namingserver 注册映射，要改必须先改 namingserver 再改 yaml，否则事务起不来
- `jwt-key` 值形如 `xfjz-customer-jwt-key`：换成随机串会让已签发 token 全部失效，生产上线前统一替换
- `xfjz-publics` 里 `bucket-name: xfjz`：服务启动时自动建桶（`MinioStorageServiceImpl` 有 makeBucket 逻辑），不用手工建

## 四·补、运行态与二次复检（2026-11-25）

命名迁移完成后做过一次独立复检，结论记在这里，避免后人重复劳动或误判：

- **数据库层全过**：9 库 138 表与改名前备份逐库比对一致；旧库 `xinfei-%` 计数 0；账号 `xfjz` 只有 `USAGE ON *.*` + 9 条库级授权，越权查别人的库被 `ERROR 1142` 拒
- **Nacos 全过**：`xfjz` 空间 16 条，旧名扫描唯一命中 `shared-rabbitmq.yaml` 的 `username: xf`——那是 RabbitMQ 账号，**不许改**
- **test 分片曾错位，已修**（commit `2a07f57`）：原 `shardingsphere-jdbc-test.yml` 三个节点 URL 整体错一格（`_0` 连 `_1` 库、`_2` 连不存在的 `_3`），账号 root、指向 K8s 测试集群，且缺历史库数据源。现通用三份 yml 数据源统一为 `_0/_1/_2`、账号 `xfjz`、指向 `192.168.20.88`；历史库规则已下沉到 history 模块专用 yml（见第二节 1a），通用 yml 不再挂 `xfjz_orders_history` 节点
- **运行态（2026-11-25 15:28 更新）**：12:05 旧批 customer/publics/trade/seize/dispatch/market 已逐个停服→离线重打 fat jar→prod 重启，10 端口全部在线、主链路复测 200。注意两点：① 旧 jar 内固化了迁移前口径（customer/trade 主 yml 旧 `db-name`，seize/dispatch 内嵌 orders-base 包内分片 yml 旧库名+旧账号 `xf`），**单纯重启不刷新 jar 内固化值，必须重打**；② **改完 yml 不等于生效**，仍须停服务 → `mvn clean package` → 重启。服务在跑时 `mvn package` 会报 `Unable to rename jar to .jar.original`，先停再打。Seata 服务本机绕缺 okhttp3 的 Namingserver：命令行加 `--seata.registry.type=file --seata.config.type=file --seata.service.vgroup-mapping.xinfei_tx_group=default --seata.service.grouplist.default=192.168.20.88:8091`。③ **prod 启动必须四项 NACOS_* 环境变量全注入**，缺 `NACOS_NAMESPACE` 时占位符解析为空，实例静默注册到 Nacos 默认空间：直连服务 200，但网关订阅 `xfjz` 空间发现不到 → 503。manager/history/foundations 曾踩此坑，带 env 重启后恢复。
- **并发是真实存在的**：复检期间仓库被另一进程推了 2 个 commit。进仓库先 `git pull`，改完先看 `git log` 有没有别人动过同一批文件

## 五、待办（未完成，别当成已完成）

- `xfjz_health` 库只有脚本原型（`sql/xfjz_health.sql`），实例里没建
- 支付宝/微信商户号仍是 0（`xfjz-orders-manager.yaml` 的 `trade.ali-enterprise-id` / `wechat-enterprise-id`）
- 小程序 `appId` / `secret`、高德 `key` 均为空

## 六、提交约定

- commit 中文 `type: 简述`（`feat:` / `fix:` / `chore:` / `docs:` / `refactor:`）
- 一次改动 ≤ 10–15 个文件；跨服务改造分开提交
- 改配置的提交，在正文里写明"影响哪些服务、是否需要重启"

## 七、决策请求（需要用户拍板时怎么写）

真源在 `~/.aiglobal/.rulesync/rules/CLAUDE.md` 的 `[GATE-ASK]` 一节，本节是项目内落点，口径一致：

1. **先给结论**：一句话说清要拍什么，并直接写"我推荐 X"。
2. **选项 2–4 个**，推荐项排第一并标「（推荐）」；每项必须写全 `做法`（改哪个文件、哪个开关、哪条命令，能照着做）、`优点`、`缺点/代价`。只给优缺点不给做法，等于没提。
3. **必须有「保持现状（不做）」选项**，并写清不做的后果（死代码堆积 / 风险可控 / 菜单膨胀）。
4. **提方案前先核实事实**：路由、开关、接口、菜单是否真的如描述，现场查一遍；上一轮的结论不算证据，发现错了先纠正再提。
5. 用户拍板后**直接执行，不再二次确认**；执行中出现新的取舍才允许再提。

禁止：只抛问题不给方案；开放式提问（"你想怎么办""要我处理吗"）；把猜测写成事实。

## UI 硬约束（全局注入）

> 本节由 agent-kit/init-project.ps1 从 ~/.aiglobal/.rulesync/rules/CLAUDE.md 第 7 节注入。
> 改规则请改真源后重新分发，不要手改本节。工具链：~/.aiglobal/ui-kit/（体检 audit.py、安装 init.ps1）。

### UI 硬约束（细则）

#### 7.1 三条铁律（不可协商）
1. **只用 token，不写字面量**：颜色用 `var(--brand)`、间距用 `var(--space-4)`、圆角用 `var(--radius-md)`。禁止裸 `#F74346`、`padding: 18px`、`border-radius: 10px`，禁止模板里写 `style="..."`。
2. **不跟组件库打架**：改主题只改组件库自己的变量（TDesign `--td-*`、Element Plus `--el-*`）；禁止新增 `:deep()` 穿透，禁止 `!important`。组件不满足需求就在项目内包一层，不在页面里硬压。
3. **先规范后页面**：项目根没有 `DESIGN.md` 就先建，且以它为准；没有规范不许开始写页面。

#### 7.2 动手前 30 秒
- 读项目根 `DESIGN.md`（色彩/间距/圆角/字号/组件规范）；不存在就 `pwsh ~/.aiglobal/ui-kit/init.ps1 -Project <项目路径>` 生成骨架。
- 体检存量：`python ~/.aiglobal/ui-kit/audit.py <项目路径>`（扫全部 `--scan D:\MyCode`）。得分 <60 说明存量脏，只改当前这一屏，禁止顺手全局重构。

#### 7.3 写完必查
- `npx stylelint "src/**/*.{vue,less}"`：本次新增的裸值与 `!important` 必须为 0。
- 五态齐全：空态、加载态、错误态、超长文本、超多数据。
- 同一动作全站只有一个名字（"保存"就是"保存"，不混"确定/提交/确认"）。
- 截图自查：playwright 截桌面 + 手机宽度各一张，看过再交付。

#### 7.4 禁止清单（AI 味来源）
渐变文字、紫蓝渐变按钮、毛玻璃、emoji 当图标、假状态徽章与闪烁小圆点、卡片套卡片超过两层、左侧彩色竖条当强调、所有元素同一个圆角、编造数据冒充真实、"现代化/简洁/优雅"这类空话、"以上就是…"式结尾。

#### 7.5 设计 skill 的定位
- `design-taste-frontend` 定视觉方向、`/baoyu-design` 出 HTML 原型、`/ui-ux-pro-max` 查配色字体、`playwright` 截图验收 —— 都是"怎么更好看"的辅助。
- 它们**不能替代** 7.1 的铁律与 lint 守卫；多套设计理念在场时一律以 `DESIGN.md` 为准。
- `impeccable`、`hallmark`、`ui-ux-pro-max` 保持显式 `/` 调用，同一任务只用一个。

#### 7.6 自适应布局（防右侧裁切）
- 断点只认 CSS 视口 `window.innerWidth`，不认显示器物理分辨率或截图像素宽。Windows 150% 缩放下 1920 物理屏只有 1280 CSS 宽；把 1366 当"笔记本宽度"会让这类机器全部误判成窄屏。
- 侧栏/菜单默认常显：`>=1280` 必须保留完整菜单，只有 `<1280` 才允许自动折叠成图标栏，且汉堡可手动展开。禁止用"1280–1365 自动折叠"给表格腾位置，那只是把表格溢出换成导航消失。
- 布局链每层都要能收缩：flex 主列写 `flex: 1 1 0; width: 0; min-width: 0; max-width: 100%`；内容区与页面根写 `width: 100%; max-width: 100%; min-width: 0`。
- grid 一律用 `repeat(n, minmax(0, 1fr))`；grid/flex 子项补 `min-width: 0`，禁止子项按内容最小宽度把整页顶宽。
- 表格先做列宽预算：`Σ(min-width) + 左右单元格 padding + 边框 <= 最小支持视口下的内容区宽度`。超预算按顺序处理：合并从属字段为双行主副信息 → 下沉到详情抽屉 → 减列；禁止把列压到文字截断，禁止靠横向滚动把操作列甩到屏幕外。
- `el-table` 的 `width: 100%` 只表示跟随容器；每列 `min-width` 是硬下限，总和超了照样溢出。操作列不要默认 `fixed="right"`，它会盖住下方列；先消掉溢出，确实需要横向滚动时才固定。
- 验收按 CSS 视口量 1280、1366、1440、1920，并各看 125%/150% 缩放：`document.body.scrollWidth <= window.innerWidth`；侧栏宽度是否符合断点；`table.scrollWidth === table.clientWidth`；最后一列右边界不超出容器；表头不换行、无隐藏列。截图右边缘裁切或被按钮遮挡一律不算通过。
- 自动门禁：`node "$HOME/.aiglobal/ui-kit/layout-gate/audit.mjs" --config ui-layout.json`，有 FAIL 不许交付；`--inject-overflow` 只用于自检门禁是否真的能抓到溢出。配置、自检、自动登录见 `$HOME/.aiglobal/ui-kit/layout-gate/README.md`。
- 弹窗正文禁止底部横向滚动条：`.ant-modal-body { overflow-x: clip }` 收掉 Ant 栅格负 gutter 的 8px 透明溢出；弹窗宽度按内容分级（480–560 确认/简单 2×2，560–720 常规双列，820–960 复杂表单），不要为消滚动条一味加宽。
- 禁止只靠 `overflow: hidden` 遮住溢出；先修宽度链，遮罩只能兜底。

#### 7.7 样式与组件守卫（存量基线）
- 已有项目先接"存量基线"：stylelint 只抓裸色、裸 px、裸字号、圆角、间距、`!important`，违规按"文件 + 规则 + 该行声明文本"生成指纹，基线内放行，新增即失败。
- 同时统计模板内联 `style=` 与直写 `<el-table>` 的文件数/处数，只降不升；能复用列表组件就走组件，不在页面里各拼一套工具栏和表格。
- 基线是债务清单，不是许可证：清一页下调一次；禁止用 `--update-baseline` / `ui:baseline` 把新违规洗成存量。
- 交付前同时跑布局门禁与样式守卫：任一 FAIL 都不算完成。没有现成脚本时，用 `~/.aiglobal/ui-kit/init.ps1` 生成配置，再补基线比较。

#### 7.8 整屏页与分栏页的垂直居中（登录 / 404 / 空态）
- 全屏分栏（左品牌右表单）时，两栏各自独立居中：栏内内容用 flex/grid 居中（`justify-content: center` 或 `place-self: center`）。**禁止**用 `position: absolute; top: 44%; margin-top: -100px`、`left: 80%; margin: -180px 0 0 -160px` 这类硬顶坐标手动对位，字号或内容一变就偏。
- 内容块高度写 `min-height` + 自适应，**禁止写死** `height: 440px`：多租户、验证码、语言切换任何一个开关打开就会溢出被裁。
- 居中容器外面再包一层 `margin-block: auto` 的内层：剩余空间为正时自动均分居中，为负时 auto 归零、内容回落顶部，不会像 `justify-content: center` + `overflow: hidden` 那样把顶部裁掉。
- 矮屏另写 `@media (max-height: 760px)` 收紧间距与装饰，不要靠缩字号救。
- 验收用 Playwright 量 `getBoundingClientRect()`，标准是**内容块中心 = 所属栏中心，误差 ≤ 2px**；至少在 1920×1080 / 1440×900 / 1366×768 / 390×844 四档量，肉眼"看着还行"不算过。
- 登录页模板复制到新项目后必须重新量：换文案长度、换主色深浅都会改变块高，别假设"同一个模板复制过去还是居中的"。
- 事故留档：心飞呼叫 1920×1080 左栏内容压在 `y=80→610`、下方空 470px；xfqx 表单固定 `height:440px` + 绝对定位，1440×900 下偏低 40px 且内容一多就溢出。

# 8. 支付技术栈锁定（心飞系列，定版后不许另选）

唯一真源：`D:\MyCode\xfjz\docs\方案设计\10-支付技术栈定版-ADR.md`。改支付先改它，再改代码。

- 渠道 SDK 只有两个：微信 **WxJava**（`wx-java-pay-spring-boot-starter` 4.8.0）、支付宝 **`alipay-sdk-java-all`**。禁止 `wechatpay-java`、`wechatpay-apache-httpclient`、`antom-sdk`、任何聚合支付 SDK
- 接入点只有一个：`xfjz-trade` 的 `/trade/inner/*`。业务项目禁止引渠道 SDK、禁止持有私钥/证书/AppSecret、禁止自写验签与回调
- 渠道编码固定 `ALI_PAY` / `WECHAT_PAY` / `MOCK` / `OFFLINE`；`ANTOM` 已停用
- 金额口径：库内与 Java 内部一律 `long` 分；跨系统 HTTP DTO 用 `BigDecimal` 元两位小数。禁止 `double`/`float`
- 支付成功只认 `tradingState=4` + `transactionId` 非空 + 金额与本地订单一致；禁止信任前端回传的「支付成功」
- 业务方回调失败必须进 `pay_notify_task` 重试（上限 6 次指数退避）；禁止在渠道回调线程里做重业务
- 业务项目下单必须带 `Idempotency-Key`；服务端按 `(app_id, product_order_no)` 唯一索引兜底
- 本地一律 MOCK 渠道联调（`pay.realEnabled=false`），不碰真实资金；沙箱仅用于验证渠道协议
- 已否决且不得重选：各项目直连渠道、Jeepay 作为底座、Antom 跨境、官方新 SDK 与 WxJava 双轨、聚合平台代收再清算
- 变更流程：改 ADR → xfjz 提交（`docs:` 前缀）→ 同步本节 → 跑 `sync-rules.ps1` 分发 → 各项目改造。只改代码不改文档 = 违规
## 技术栈版本基线（2026-11-30 现场实测，禁止凭记忆改）

所有版本均逐台取证。改版本必须走：改 pom → 打包 → 解压 fat jar 验 `BOOT-INF/lib` 内真实版本 → 改本节。

| 组件 | 定版 | 取证方式 |
| --- | --- | --- |
| JDK | 25.0.5.1 LTS | `java -version` |
| Spring Boot | 4.0.10 | pom parent + jar 内 `spring-boot-4.0.10.jar` |
| Spring Boot Admin | 4.0.4 | jar；第一位跟随 Boot 小版本，Boot 4.0 只能用 4.0.x |
| Spring Cloud | 2025.1.5（解析 5.0.5 / openfeign 5.0.4） | BOM + jar |
| Spring Cloud Alibaba | 2025.1.0.0 | BOM + jar |
| Nacos 服务端 | 3.3.1 | `:8080/v3/console/server/state` 返回 `"version":"3.3.1"` |
| Nacos 客户端 | 3.3.1（pom 显式钉版，覆盖 SCA BOM 默认的 3.1.1） | jar 内 `nacos-client-3.3.1.jar` |
| MyBatis-Plus | 3.5.18.1 | jar |
| MySQL | 8.4.13 | `select version()` |
| MySQL 驱动 | mysql-connector-j 26.10.0 | jar |
| Redis | 8.10.3 | `INFO server` |
| RabbitMQ | 4.4.1 / Erlang 29.1.3 | 15672 `/api/overview` |
| Elasticsearch | 9.5.7（服务端与客户端同版） | `:9200` + jar |
| xxl-job | 3.5.0（core 与 admin 同版；官方无 3.7.3，中央 latest=3.5.0） | jar + admin 页面 `admin_version` |
| ShardingSphere | 5.5.3 | 本地仓库 |
| Seata | 2.6.0 | 仓库 + `8091` 可连 |
| Seata Namingserver | 2.7.0（官方镜像只发 latest，digest 固定） | 7091 Console + TC 注册 healthy |
| MongoDB | 8.2.12 | 27017 |
| Kafka | 4.4.0（KRaft，无 ZK） | 9092 |
| RocketMQ | 5.5.0（broker+namesrv 同版） | 9876/10911 + Dashboard 8088 |
| Kibana | 9.5.7（必须与 ES 同版） | 5601 |
| Neo4j | 2026.10.2 | 7474/7687 |
| Qdrant | v1.20.0 | 6333/6334 |
| InfluxDB | 3.12.1-core | 8181 |
| EMQX | 6.3.0 | 1883/8883/18083 |
| Zookeeper | 3.9.3（仅 RocketMQ 老组件依赖，不用来选主） | 2181 |
| 对象存储 | RustFS / MinIO `RELEASE.2026-06-06T02-44-06Z` | 9000/9001 |
| Redisson | 4.8.0 | jar |
| Sa-Token | 1.46.0（starter 与插件统一，禁止残留 1.45.0） | 本地仓库 |
| Knife4j | 4.5.0 | jar |
| 微信 SDK | WxJava `weixin-java-pay` 4.8.0 | jar |
| 支付宝 SDK | `alipay-sdk-java` 4.40.1097.ALL（xfwm 已由 4.40.1044 对齐） | jar |

- Maven 3.9.16；本地仓库 `D:\devops\repository`；dev/test 共用 `192.168.20.88` 一套中间件
- 禁止：把 Spring Boot 升到 4.1.x/4.2.0（中央已有但定版 4.0.10）、把 nacos-client 退回 3.1.1、把 xxl-job 换成不存在的 3.7.3
- 唯一口径：**容器镜像 tag 一律以 `D:\MyCode\.compose-88.yml` 为准**（88 运行态真源，2026-11-30 实测全项无 latest）；各仓库 compose 与之不一致时改仓库，不改 88
- 禁止：把 Spring Boot Admin 填成 4.1.x（要 Boot 4.1，4.0.10 下启动报 `NoClassDefFoundError: InetAddressFilter`）；也不存在 `4.0.10` 这个 SBA 版本，Boot 4.0 只用 4.0.4
