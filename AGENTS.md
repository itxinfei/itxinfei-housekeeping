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
