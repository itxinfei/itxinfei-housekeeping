# 补充中间件（ES / XXL-Job / Seata）

版本唯一口径见 `D:\MyCode\部署手册-中间件与数据.md`。这里只做**手册里没被主栈覆盖**的部分，主栈（MySQL / Redis / Nacos / RabbitMQ / MinIO / ES）在 `/opt/middleware/docker-compose.yml`。

## 部署机现状（192.168.20.88）

| 组件 | 定版 | 容器 | 端口 | 归属 |
| --- | --- | --- | --- | --- |
| MySQL | 8.4.13 | `mysql` | 3306 | 主栈 |
| Redis | 8.10.3（升级中，当前 7.4） | `redis` | 6379 | 主栈 |
| Nacos | 3.3.0（升级中，当前 2.4.3） | `nacos` | 8848 / 9848 / 8080 | 主栈 |
| RabbitMQ | 4.4.0 → 实际用 **4.4.1** | `rabbitmq` | 5672 / 15672 | 主栈 |
| MinIO | RELEASE.2026-06-06T02-44-06Z | `minio` | 9000 / 9001 | 主栈 |
| Elasticsearch | 9.5.7 | `es` | 9200 / 9300 | 主栈 |
| XXL-Job | 3.3.2 | `xxl-job` | 8086 | 本目录 addon |
| Seata | 2.6.0 | `seata` | 8091 / 7091 | 本目录 addon |

## 启动

```bash
# 主栈（如需）
cd /opt/middleware && sudo docker compose up -d

# addon：XXL-Job + Seata
cd /opt/middleware && sudo docker compose -f docker-compose.itxinfei-housekeeping-addon.yml up -d
```

`docker-compose.itxinfei-housekeeping-addon.yml` 用独立项目名 `middleware-addon`，与主栈共用外部网络 `middleware`，避免和主栈的 `docker compose` 互相把对方当 orphan 清掉。

## Nacos 配置导入

16 条配置（9 共享 + 6 服务专属 + `seata.properties`）在 `docs/nacos-backup/`，`nacos_import.py` 会按定版口径改写后再发布：

```bash
python3 nacos_import.py            # 干跑，打印改写结果
python3 nacos_import.py --publish  # 发布到命名空间 itxinfei-housekeeping
```

改写的口径：主机 `192.168.20.88`、MySQL 账号 `itxinfei-housekeeping/123456`、对象存储 `minioadmin/itxinfei123` + `:9000`、XXL-Job 地址 `:8086`，其余端口用默认值。

## 版本核对出来的事实（2026-11-24）

- `xuxueli/xxl-job-admin:3.5.0`、`apache/seata-server:2.6.0`、`nacos/nacos-server:v3.3.1`、`library/redis:8.10.3` 四个 tag 都存在。
- `library/rabbitmq` **没有 4.4.0**，4.4 线当前是 `4.4.1`；按"只能更优"用 `4.4.1-management`。
- `elasticsearch:9.5.7` 只在 `docker.elastic.co` 有，国内镜像站还停在 9.5.5，必须直连拉。
- XXL-Job 3.x 的表结构与 2.4.1 不同（8 张表，含 `xxl_job_registry`），升级前要重建 `xxl_job` 库；本机已按 3.5.0 的 `tables_xxl_job.sql` 重建。
- Seata 2.6.0 控制台回到 7091（`server.port: 7091`），事务端口走 `seata.server.service-port: 8091`；注册到 Nacos 的命名空间必须与客户端一致（`itxinfei-housekeeping`）。
