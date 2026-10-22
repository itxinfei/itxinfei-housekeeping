# Nacos 配置清单（心飞家政 xinfei-jz）

> 更新：2026-10-21 ｜ 命名空间 **xinfei-jz「心飞家政」** 已创建，16 个配置已全部写入并验证
> **二次更新**：Redis/RabbitMQ/XXL-Job/ES 真实凭据已确认并写入 Nacos（详见《中间件环境清单.md》）；网关 Redis 已切换 shared-redis-cluster
> **三次更新**：Seata 服务端已部署（1.5.2，8199），新增 `seata.properties`（SEATA_GROUP）；publics 配置从 ali.oss 切换为 minio（enable: true）
> **四次更新（2026-10-21 深夜）**：**Nacos 升级 3.1.1**（MySQL 独立库 `nacos_xinfei`，控制台 **18080**，旧 2.3.2 容器保留可回滚）；**16 条配置已按备份全部写回并验证（OK=16）**；Seata 服务端升级 2.5.0（见《中间件环境清单.md》）

## 一、命名空间与环境变量

| 项 | 值 |
|---|---|
| Nacos 版本 | **3.1.1**（nacos-v3 容器，MySQL 库 nacos_xinfei；旧 2.3.2 容器 `nacos` 已 stop 保留） |
| Nacos 地址 | 192.168.20.130:8848 |
| 控制台 | **http://192.168.20.130:18080**（3.x 控制台独立 8080 服务映射宿主 18080；8848 的 /nacos/ 控制台已废弃） |
| 登录账号 | nacos / 123456（globalAdmin，v3 认证 `POST /nacos/v3/auth/user/login`） |
| 命名空间 ID | `xinfei-jz`（心飞家政 / 家政O2O微服务项目） |
| 命名空间名 | 心飞家政 |

服务启动需要注入的环境变量（各服务 bootstrap.yml 引用）：

```bash
NACOS_ADDR=192.168.20.130:8848
NACOS_USERNAME=nacos
NACOS_PASSWORD=123456
NACOS_NAMESPACE=xinfei-jz
```

> 注意：服务器上另有「xinfei」命名空间（1cb93ce4-…，心飞TMS，14 个 xf-*.yml），那是 TMS 项目的区域，与本项目无关，勿混用。

## 二、已写入的配置（16 个 = 9 共享 + 6 服务专属 + 1 seata.properties）

### 共享配置（9 个）

| dataId | 用途 | 引用服务 | 当前状态 |
|---|---|---|---|
| shared-spring.yaml | Spring 通用（jackson 时区/日期） | gateway | ✅ 已填 |
| shared-logs.yaml | 日志级别（com.xinfei: debug） | gateway | ✅ 已填 |
| shared-redis-cluster.yaml | Redis（Redisson/sa-token/data-redis 共用） | gateway/customer/foundations/publics/market/trade/orders×5 | ⚠️ 地址为占位 |
| shared-mysql.yaml | MySQL 数据源（`${mysql.db-name}` 自动拼库名） | customer/foundations/market/trade | ✅ 已指向 192.168.20.130 |
| shared-xxl-job.yaml | XXL-Job 调度中心 | customer/foundations/market/trade/orders×5 | ⚠️ 调度中心地址占位 |
| shared-rabbitmq.yaml | RabbitMQ + MQ 异常恢复 | customer/foundations/market/trade/orders×5 | ⚠️ 地址/账号占位 |
| shared-es.yaml | Elasticsearch | customer/foundations/orders-seize/dispatch/manager | ⚠️ 地址占位 |
| shared-spring-seata.yaml | Seata 分布式事务 | market/orders-seize/dispatch/manager | ⚠️ 服务端地址占位 |
| shared-tidb.yaml | orders-history 数据源（现指向 MySQL 库） | orders-history | ✅ 已指向 192.168.20.130 |

### 服务专属配置（6 个）

| dataId | 内容 | 说明 |
|---|---|---|
| xinfei-customer.yaml | `xinfei.jwt-key` | 客户服务 JwtConfiguration 校验密钥，**必须配置**（缺失会 NPE），生产请更换 |
| xinfei-foundations.yaml | `xinfei.jwt-key` | 运营基础服务校验密钥，同上 |
| xinfei-publics.yaml | tencent.wechat / ali.oss / amap | 三方对接，默认 `enable: false`，上线前按需开启并填 Key |
| xinfei-trade.yaml | `xinfei.qrcode.*` | 支付二维码参数（有默认值，可不动） |
| xinfei-orders-manager.yaml | `xinfei.job.*` / `xinfei.trade.*` | 定时任务批量和商户 id（ali/wechat-enterprise-id 待填） |
| xinfei-orders-base.yaml | `orders.dispatch.*` | 派单策略（有默认值，可不动） |

## 三、中间件状态（2026-10-21 已确认，详见《中间件环境清单.md》）

- ✅ **Redis**：192.168.20.130:6379，密码 123456（已写入 shared-redis-cluster.yaml）
- ✅ **RabbitMQ**：192.168.20.130:5672，账号 xinfei/123456（已写入 shared-rabbitmq.yaml）
- ✅ **Elasticsearch**：192.168.20.130:9200，未开安全认证（已写入 shared-es.yaml）
- ✅ **XXL-Job 调度中心**：http://192.168.20.130:8090/xxl-job-admin，accessToken 已写入 shared-xxl-job.yaml（executor.port 默认 9999，多服务同机部署时注意冲突）
- ✅ **Seata**：服务端 **2.5.0** 已部署（192.168.20.130:8199，容器 seata-server，HTTP 端口合并至 8091；旧 1.5.2 容器 seata-server-152 停用保留），Nacos xinfei-jz 已注册（服务名 seata-server，healthy ✓）；shared-spring-seata.yaml 已更新（registry.group=DEFAULT_GROUP、vgroup-mapping xinfei_tx_group->default），seata.properties（SEATA_GROUP）已写回
- ✅ **OSS（MinIO）**：xinfei-publics.yaml 已切换 minio 配置（enable: true，endpoint http://192.168.20.130:9005，xinfei/12345678，bucket xinfei-oss）；微信/高德保持关闭

## 四、启动前检查清单

- [ ] Redis / RabbitMQ / ES / XXL-Job / Seata 部署完成并填入上述配置
- [x] orders 分库数据源：`xinfei-orders\xinfei-orders-base\src\main\resources\shardingsphere-jdbc-dev.yml` 3 个分库已改为 192.168.20.130:3306，账号 xfjz/123456（已提交）
- [x] 各服务 bootstrap-dev.yml 的 Nacos 已统一改为 192.168.20.130:8848、账号 nacos/123456、命名空间 xinfei-jz（10 个服务全部提交，含 gateway/customer/foundations/publics/market/trade/orders×5；原黑马 75a593f5-... 命名空间与 192.168.101.68 已彻底清除）
- [ ] Seata 生产模式：当前 file 存储，重启丢事务日志；生产建议改 db 模式
- [ ] 服务启动联调：启动 market/orders 验证 Seata 事务、启动 publics 验证 MinIO 上传
- [ ] 网关 bootstrap.yml 已改：`shared-redis.yaml` → `shared-redis-cluster.yaml`（已提交，保证 sa-token 会话与业务服务同 Redis）
- [ ] 服务启动环境变量（见第一节）注入完整
- [ ] 网关与各服务 nacos 配置拉取正常（**Nacos 控制台 http://192.168.20.130:18080** → 配置管理 → 心飞家政区域可看到 16 条）

## 五、设计说明（可复核依据）

- **Redis 配置格式**：xinfei-redis 框架的 `RedissonConfiguration` 与 `RedisConfiguration` 均基于 Spring Boot 标准 `RedisProperties`（`spring.redis.*`，Boot 2.7），单机/集群自动识别；sa-token-redis-jackson 同源，因此全链路共用 `shared-redis-cluster.yaml`。
- **MySQL 库名拼接**：代码中无 `mysql.db-name` 的 Java 引用，推断原环境以 `${mysql.db-name}` 占位（各服务 bootstrap.yml 自带 db-name），本配置沿用该机制；若启动后连库异常，改为在 shared-mysql.yaml 写死各服务 URL 或在各服务专属配置中覆盖。
- **shared-tidb.yaml**：orders-history 不引用 shared-mysql.yaml，数据源独立，当前直接指向 MySQL 的 xinfei-orders-history 库（该库已建好），若未来切 TiDB 只需改此配置地址。
