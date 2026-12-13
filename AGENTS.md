# itxinfei-housekeeping 项目约定（心飞家政）

> 本文件是仓库级约定，供人和 AI agent 读取。**改动前先读，改完对照。**

## 一、命名已定版，禁止回退

库名、账号、Nacos 命名空间在 2026-11-25 完成统一，之后**不得改回旧名**：

| 旧名（已废弃并已 DROP） | 现名（唯一合法） |
| --- | --- |
| `xinfei-orders` | `itxinfei-housekeeping_orders`（ShardingSphere 逻辑库） |
| `xinfei-orders-0/-1/-2` | `itxinfei-housekeeping_orders_0/_1/_2` |
| `xinfei-orders-history` | `itxinfei-housekeeping_orders_history` |
| `xinfei-trade` | `itxinfei-housekeeping_trade` |
| `xinfei-customer` | `itxinfei-housekeeping_customer` |
| `xinfei-foundations` | `itxinfei-housekeeping_foundations` |
| `xinfei-market` | `itxinfei-housekeeping_market` |
| 账号 `xf`（MySQL） | 账号 `itxinfei-housekeeping`（只授上面 9 个库） |
| Nacos namespace `xinfei-jz` | `itxinfei-housekeeping` |

规则一句话：**项目代号即全部**。库名 = `itxinfei-housekeeping_<微服务子域>`，账号 = 库名，Nacos namespace = `itxinfei-housekeeping`，对象存储桶 = `itxinfei-housekeeping`，Redis key 前缀 = `itxinfei-housekeeping:`。

禁止行为：

- 禁止把 `itxinfei-housekeeping_*` 改回 `xinfei-*`。旧库已删除，改回去会 `Unknown database`
- 禁止给库名加前缀后缀（`xf_itxinfei-housekeeping`、`itxinfei-housekeeping_db`、`itxinfei-housekeeping_prod`）
- 禁止把 Nacos namespace 改回 `xinfei-jz`（那份配置是旧库名，已不再维护）
- 禁止使用 `GRANT ALL ON *.*`，一律按库授权

## 二、配置落点（改名/换库时必须同步改的 7 处）

1. `itxinfei-housekeeping-orders/itxinfei-housekeeping-orders-base/src/main/resources/shardingsphere-jdbc-{dev,test,prod}.yml`
   —— 分片订单库通用规则：`databaseName`、`dataSources`（`itxinfei-housekeeping_orders_0/_1/_2`）的 key 与 `url`、`actualDataNodes`、`algorithm-expression`、`username`。**不含历史库**
1a. `itxinfei-housekeeping-orders/itxinfei-housekeeping-orders-history/src/main/resources/shardingsphere-jdbc-{dev,test,prod}.yml`
   —— orders-history 服务专用规则：单库 `itxinfei-housekeeping_orders_history`、不分片、不挂广播表。classpath 同名文件优先于 `itxinfei-housekeeping-orders-base` 内的通用文件；改历史库连接只动这一份，不要把 history 节点加回通用 yml
2. 各服务 `src/main/resources/application.yml` 的 `mysql.db-name`
3. Nacos `itxinfei-housekeeping` 命名空间下 `shared-mysql.yaml`（`username`）与各服务专属 yaml
4. Nacos `shared-tidb.yaml`（orders-history 专用数据源，直连 `itxinfei-housekeeping_orders_history`）
5. `deploy/mysql-init/01-databases.sql`
6. `sql/*.sql` 建表脚本的 `USE` / 库名
7. 各服务 `application-dev.yml` 的 `spring.cloud.nacos.*.namespace`
8. **运行环境变量**：prod profile 的 `application-prod.yml` 里 Nacos 四项全是 `${NACOS_ADDR}` 这类占位符，没有默认值，实际值来自 IDE Run Configuration 或启动脚本。本地 IDEA 里若写过 `NACOS_NAMESPACE=xinfei-jz`，必须改成 `itxinfei-housekeeping`，否则改了 yml 也不生效

## 三、端口与账号

- 端口：`itxinfei-housekeeping` 占 **11500–11510**（gateway 11500、customer 11502、publics 11503、orders-manager 11504、trade 11505、orders-seize 11506、orders-dispatch 11507、orders-history 11508、foundations 11509、market 11510）。不要再往 8521 段分配
- MySQL：`192.168.20.88:3306`，账号 `itxinfei-housekeeping` / `123456`，库见上表
- Nacos：`192.168.20.88:8848`，账号 `nacos` / `123456`，namespace `itxinfei-housekeeping`

## 四、存量例外（知道就好，别顺手改）

- Seata 事务组仍叫 `xinfei_tx_group`：已在 Seata namingserver 注册映射，要改必须先改 namingserver 再改 yaml，否则事务起不来
- `jwt-key` 值形如 `itxinfei-housekeeping-customer-jwt-key`：换成随机串会让已签发 token 全部失效，生产上线前统一替换
- `itxinfei-housekeeping-publics` 里 `bucket-name: itxinfei-housekeeping`：服务启动时自动建桶（`MinioStorageServiceImpl` 有 makeBucket 逻辑），不用手工建

## 四·补、运行态与二次复检（2026-11-25）

命名迁移完成后做过一次独立复检，结论记在这里，避免后人重复劳动或误判：

- **数据库层全过**：9 库 138 表与改名前备份逐库比对一致；旧库 `xinfei-%` 计数 0；账号 `itxinfei-housekeeping` 只有 `USAGE ON *.*` + 9 条库级授权，越权查别人的库被 `ERROR 1142` 拒
- **Nacos 全过**：`itxinfei-housekeeping` 空间 16 条，旧名扫描唯一命中 `shared-rabbitmq.yaml` 的 `username: xf`——那是 RabbitMQ 账号，**不许改**
- **test 分片曾错位，已修**（commit `2a07f57`）：原 `shardingsphere-jdbc-test.yml` 三个节点 URL 整体错一格（`_0` 连 `_1` 库、`_2` 连不存在的 `_3`），账号 root、指向 K8s 测试集群，且缺历史库数据源。现通用三份 yml 数据源统一为 `_0/_1/_2`、账号 `itxinfei-housekeeping`、指向 `192.168.20.88`；历史库规则已下沉到 history 模块专用 yml（见第二节 1a），通用 yml 不再挂 `itxinfei-housekeeping_orders_history` 节点
- **运行态（2026-11-25 15:28 更新）**：12:05 旧批 customer/publics/trade/seize/dispatch/market 已逐个停服→离线重打 fat jar→prod 重启，10 端口全部在线、主链路复测 200。注意两点：① 旧 jar 内固化了迁移前口径（customer/trade 主 yml 旧 `db-name`，seize/dispatch 内嵌 orders-base 包内分片 yml 旧库名+旧账号 `xf`），**单纯重启不刷新 jar 内固化值，必须重打**；② **改完 yml 不等于生效**，仍须停服务 → `mvn clean package` → 重启。服务在跑时 `mvn package` 会报 `Unable to rename jar to .jar.original`，先停再打。Seata 服务本机绕缺 okhttp3 的 Namingserver：命令行加 `--seata.registry.type=file --seata.config.type=file --seata.service.vgroup-mapping.xinfei_tx_group=default --seata.service.grouplist.default=192.168.20.88:8091`。③ **prod 启动必须四项 NACOS_* 环境变量全注入**，缺 `NACOS_NAMESPACE` 时占位符解析为空，实例静默注册到 Nacos 默认空间：直连服务 200，但网关订阅 `itxinfei-housekeeping` 空间发现不到 → 503。manager/history/foundations 曾踩此坑，带 env 重启后恢复。
- **并发是真实存在的**：复检期间仓库被另一进程推了 2 个 commit。进仓库先 `git pull`，改完先看 `git log` 有没有别人动过同一批文件

## 五、待办（未完成，别当成已完成）

- `itxinfei-housekeeping_health` 库只有脚本原型（`sql/itxinfei-housekeeping_health.sql`），实例里没建
- 支付宝/微信商户号仍是 0（`itxinfei-housekeeping-orders-manager.yaml` 的 `trade.ali-enterprise-id` / `wechat-enterprise-id`）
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

> 本节由 agent-kit/init-project.ps1 从 ~/.aiglobal/.rulesync/rules/CLAUDE.md 第 7、8 节注入。
> 改规则请改真源后重新分发，不要手改本节。工具链：~/.aiglobal/ui-kit/（体检 audit.py、安装 init.ps1）。

### UI 硬约束（细则）
设计 skill（design-taste-frontend / baoyu-design 等）只定视觉方向，替代不了下面三条铁律；多套设计理念在场时以项目根 `DESIGN.md` 为准。impeccable / hallmark / ui-ux-pro-max 显式 `/` 调用，同一任务只用一个。

#### 7.1 三条铁律（不可协商）
1. 只用 token，不写字面量：颜色 `var(--brand)`、间距 `var(--space-4)`、圆角 `var(--radius-md)`。禁止裸 `#F74346`、`padding: 18px`、`border-radius: 10px`，禁止模板里写 `style="..."`。**例外：token 定义文件本身（`tokens.*`、`variables.*`、`theme/*`、`src/style(s)/`）允许字面量**，与 stylelint 守卫的放行范围一致。
2. 不跟组件库打架：TDesign 覆盖 `--td-*`、Element Plus 覆盖 `--el-*`；禁止新增 `:deep()` 穿透和 `!important`。组件不满足需求就在项目内包一层，不在页面里硬压。
3. 先规范后页面：项目根没有 `DESIGN.md` 就先建，没有规范不许写页面。

#### 7.2 动手前 30 秒
- 读项目根 `DESIGN.md`；不存在就 `pwsh ~/.aiglobal/ui-kit/init.ps1 -Project <项目路径>` 生成骨架。
- 体检：`python ~/.aiglobal/ui-kit/audit.py <项目路径>`；得分 <60 说明存量脏，只改当前这一屏，禁止顺手全局重构。

#### 7.3 写完必查
- `npx stylelint "src/**/*.{vue,less}"`：本次新增的裸值与 `!important` 必须为 0。
- 五态齐全：空态、加载态、错误态、超长文本、超多数据。
- 同一动作全站一个名字（「保存」就是「保存」，不混「确定/提交/确认」）。
- playwright 截桌面 + 手机宽度各一张，看过再交付。

#### 7.4 AI 味禁止清单
渐变文字、紫蓝渐变按钮、毛玻璃、emoji 当图标、假状态徽章与闪烁小圆点、卡片套卡片超过两层、左侧彩色竖条当强调、所有元素同一个圆角、编造数据冒充真实、「现代化/简洁/优雅」空话、「以上就是…」式结尾。

#### 7.5 自适应布局（防右侧裁切）
- 断点看 CSS 视口 `window.innerWidth`，不认显示器物理分辨率。Win11 150% 缩放下 1920 物理屏只有 1280 CSS 宽，别按物理分辨率判断。
- `>=1280` 侧栏菜单必须完整常显，只有 `<1280` 才允许折叠成图标栏且汉堡可手动展开。禁止为表格挤掉导航。
- 布局链每层都能收缩：flex 主列 `flex: 1 1 0; width: 0; min-width: 0; max-width: 100%`；内容区与页面根 `width: 100%; max-width: 100%; min-width: 0`。
- grid 一律 `repeat(n, minmax(0, 1fr))`；grid/flex 子项补 `min-width: 0`。
- 表格先做列宽预算：各列 min-width 之和 + 单元格 padding + 边框 ≤ 最小支持视口下的内容区宽。超预算按顺序处理：合并从属字段为双行主副信息 → 下沉详情抽屉 → 减列。禁止把列压到文字截断，禁止靠横向滚动把操作列甩出屏幕。
- `el-table` 每列 min-width 是硬下限，总和超了照样溢出；操作列不默认 `fixed="right"`（会盖住下方列）。
- 验收按 1280 / 1366 / 1440 / 1920 四档，各看 125% / 150% 缩放：`document.body.scrollWidth <= window.innerWidth`；`table.scrollWidth === table.clientWidth`；最后一列右边界不超出容器；表头不换行、无隐藏列。截图右边缘裁切或被按钮遮挡一律不算通过。
- 门禁：`node "$HOME/.aiglobal/ui-kit/layout-gate/audit.mjs" --config ui-layout.json`，FAIL 不许交付。
- 弹窗正文禁止底部横向滚动条：`.ant-modal-body { overflow-x: clip }`。弹窗宽度按内容分级，不要为消滚动条一味加宽。
- 禁止只用 `overflow: hidden` 罩溢出，先修宽度链，罩只能兜底。

#### 7.6 样式与组件守卫（存量基线）
- stylelint 只抓裸色、裸 px、裸字号、圆角、间距、`!important`，违规按「文件 + 规则 + 该行声明」生成指纹，基线内放行，新增即失败。
- 范式内联 `style=` 与直写 `<el-table>` 的数量只降不升，能复用列表组件就走组件。
- 基线是债务清单不是许可证：清一页下调一次；禁止用 `--update-baseline` 把新违规洗成存量。

#### 7.7 整屏页垂直居中（登录 / 404 / 空态）
- 全屏分栏（左品牌右表单）时两栏各自独立居中：栏内内容用 flex/grid 居中（`justify-content: center` 或 `place-self: center`）。
- 禁止 `position: absolute` 硬顶坐标（`top: 44%; margin-top: -100px` 这类）——字号或内容一变就偏。
- 内容块写 `min-height` + 自适应，禁止写死 `height: 440px`——多租户、验证码、语言切换任何开关打开就会溢出被裁。
- 居中容器外面再包一层 `margin-block: auto` 的内层：空间为正自动均分居中，为负回落顶部，不会被裁。
- 矮屏 `@media (max-height: 760px)` 收紧间距与装饰，不缩字号。
- 验收：Playwright 量 `getBoundingClientRect()`，内容块中心 = 所属栏中心，误差 ≤ 2px；1920×1080 / 1440×900 / 1366×768 / 390×844 四档都量，「看着还行」不算过。
- 模板复制到新项目必须重新量（事故留档：心飞呼叫左栏内容下空 470px；xfqx 表单偏低 40px 且内容一多就溢出）。
- 代码模板（flex/grid 居中 less 示例、分栏背景图写法、矮屏收紧）与完整事故案例见 `R\frontend.md`「整屏页与分栏页必须真居中」；本节是注入项目层的验收铁律，两处口径一致，详规以 frontend.md 为准。

### 8. 冻结快照（支付技术栈锁定 + 版本基线指针）
改 pom 版本、改支付接入、改中间件镜像 tag 前：先读 `~/.aiglobal/.rulesync/rules/版本基线.md`（全局规则目录，含支付技术栈锁定），按其中的指针到 `D:\MyCode\部署手册-中间件与数据.md` §2 / §2.3 实测，不凭记忆、不按其他组件版本号类推。改完跑 `sync-rules.ps1` 分发。
