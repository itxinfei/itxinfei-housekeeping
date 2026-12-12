# Xinfei Housework (itxinfei-housekeeping)

[中文](README.md) · English

Housekeeping services as an O2O platform: the customer places an order, an agency takes it, the platform takes its cut — one continuous path. Four ends on one backend, 10 deployable services and 14 framework components.

## What it handles

| Concern | How the system answers it |
| --- | --- |
| Order state getting messy | `spring-statemachine` owns the lifecycle; every transition is constrained instead of scattered if-else |
| Grab-order traffic competing with order management | Split by pressure into manager / seize / dispatch / history projects, so second-level grabbing runs apart from low-frequency work |
| Regional service isolation | Operators publish services per region; customers see services for their own location; agencies and staff declare service ranges and skills |
| Customer, agency and platform cooperating | Order enters the pool → agency grabs or system dispatches → service on site → settlement → platform commission |
| One backend, several clients | Operator and agency consoles in Vue 3, customer side in uni-app (H5 / mini program / app) against the same APIs |
| Upgrading a legacy stack | The course version on Spring Boot 2.7 / JDK 11 was moved to 4.0.10 / JDK 25, with the pitfalls and fixes recorded |

## Services

| Service | Responsibility |
| --- | --- |
| `itxinfei-housekeeping-gateway` | Gateway: filtering, load balancing, routing |
| `itxinfei-housekeeping-customer` | Customers, staff, agencies |
| `itxinfei-housekeeping-foundations` | Service and region management |
| `itxinfei-housekeeping-orders` | Order domain, containing manager / seize / dispatch / history |
| `itxinfei-housekeeping-trade` | Mini-program payment and refunds |
| `itxinfei-housekeeping-market` | Coupons and campaigns |
| `itxinfei-housekeeping-publics` | Upload, geolocation and other shared capabilities |
| `itxinfei-housekeeping-api` | Remote-call interfaces between services |
| `itxinfei-housekeeping-framework` | 14 architecture components: mvc, rabbitmq, es, mysql, redis, statemachine, seata, canal-sync and more |

## Tech stack

JDK 25, Spring Boot 4.0.10, Spring Cloud 2025.1.1, Spring Cloud Alibaba 2025.1.0.0, Nacos 3.3.1, MySQL 8.4.13, MyBatis-Plus, ShardingSphere 5.5.3, Seata 2.6.0, Redis 8.10.3, Redisson, Elasticsearch, RabbitMQ, Canal, XXL-Job, Sentinel, Sa-Token, Knife4j

## License

Apache License 2.0 — see [LICENSE](LICENSE).
## Contact

Questions, bug reports, cooperation and commercial licensing — reach me directly:

- Email: [itxinfei@gmail.com](mailto:itxinfei@gmail.com)
- QQ: 747011882 · QQ group: [661543188](https://qm.qq.com/cgi-bin/qm/qr?k=gNgch-wCkfUu-QbI7DZSudrax2BN7vY0)
- WeChat official account: 心飞为你飞 · scan to follow
  <img src="wechat-qr.jpg" alt="Xinfei WeChat official account QR code" width="160">
- Gitee: [gitee.com/itxinfei](https://gitee.com/itxinfei) · GitHub: [github.com/itxinfei](https://github.com/itxinfei)