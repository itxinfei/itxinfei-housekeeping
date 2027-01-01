<p align="center"><img src="docs/brand/banner.png" alt="ITXINFEI HOUSEKEEPING" width="100%"/></p>

<h1 align="center">ITXINFEI Housekeeping</h1>

<p align="center">
  <b>An on-site housekeeping O2O service platform: the customer places an order, an agency takes it, the platform takes its cut — one continuous path</b><br/>
  Four ends on one backend, 10 deployable services and 14 framework components; B2B2C and C2B2C share one order and settlement model
</p>

<p align="center">
  <b>GitHub Pages</b>　
  <a href="https://itxinfei.github.io/itxinfei-housekeeping/"><b>🌐 Website</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-housekeeping/demo/admin/"><b>🖥 Admin Console</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-housekeeping/demo/staff/"><b>👷 Staff End</b></a> ·
  <a href="https://itxinfei.github.io/itxinfei-housekeeping/demo/user/"><b>📱 User End</b></a>
</p>

<p align="center">
  <b>Cloudflare</b>　
  <a href="https://itxinfei-housekeeping.pages.dev/"><b>🌐 Website</b></a> ·
  <a href="https://itxinfei-housekeeping.pages.dev/demo/admin/"><b>🖥 Admin Console</b></a> ·
  <a href="https://itxinfei-housekeeping.pages.dev/demo/staff/"><b>👷 Staff End</b></a> ·
  <a href="https://itxinfei-housekeeping.pages.dev/demo/user/"><b>📱 User End</b></a>
</p>

<p align="center">
  <a href="https://gitee.com/itxinfei/itxinfei-housekeeping" target="_blank">Gitee</a> ·
  <a href="https://github.com/itxinfei/itxinfei-housekeeping" target="_blank">GitHub</a> ·
  <a href="https://gitee.com/itxinfei/itxinfei-housekeeping/releases">Releases</a>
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

<p align="center">English · <a href="README.md">简体中文</a></p>

<p align="center"><sub>The demo sites use static mock data and are not connected to a real backend. Entry access code: <code>itxinfei</code> (same on Cloudflare and GitHub Pages); demo account <code>admin / 123456</code> is prefilled. The full backend must be deployed locally per Getting started. GitHub Pages is the backup mirror.</sub></p>

<p align="center">
  <a href="#what-it-handles">What it handles</a> ·
  <a href="#three-main-lines">Three lines</a> ·
  <a href="#key-numbers">Key numbers</a> ·
  <a href="#services">Services</a> ·
  <a href="#tech-stack">Tech stack</a> ·
  <a href="#getting-started">Getting started</a> ·
  <a href="#docs">Docs</a> ·
  <a href="#license-and-copyright">License</a> ·
  <a href="#contact">Contact</a>
</p>

---

## What it handles

| Concern | How the system answers it |
| --- | --- |
| Order state getting messy | `spring-statemachine` owns the lifecycle; every transition is constrained instead of scattered if-else |
| Grab-order traffic competing with order management | Split by pressure into manager / seize / dispatch / history projects, so second-level grabbing runs apart from low-frequency work |
| Regional service isolation | Operators publish services per region; customers see services for their own location; agencies and staff declare service ranges and skills |
| Customer, agency and platform cooperating | Order enters the pool → agency grabs or system dispatches → service on site → settlement → platform commission |
| One backend, several clients | Operator and agency consoles in Vue 3, customer side in uni-app (H5 / mini program / app) against the same APIs |
| Upgrading a legacy stack | The course version on Spring Boot 2.7 / JDK 11 was moved to 4.0.10 / JDK 25, with the pitfalls and fixes recorded |

## Three main lines

```text
Customer: locate → pick a service → order & pay → order enters the pool → on-site service → done / review
Agency:    set service range & skills → grab / accept dispatch → on-site service → settlement
Platform:  publish per region → pricing → dispatch / commission → reconciliation
```

All three lines share one order and settlement model; B2B2C and C2B2C differ only in who publishes the service.

## Key numbers

| Metric | Value |
| --- | --- |
| Deployable services | **10** |
| Framework components | **14** |
| Business models | **2** (B2B2C / C2B2C) |
| Frontend ends | **4** (operator console / agency console / customer H5 / mini program · App) |

<sub>Counted from repository modules and docs, not marketing figures.</sub>

## Why it stands out

| Difference | What it delivers |
| --- | --- |
| Orders split by pressure | manager owns the lifecycle, seize handles grabbing, dispatch handles assignment, history handles archives; burst traffic and low-frequency transactions do not block each other |
| State-machine driven | Every order transition is constrained by `spring-statemachine`; state progression is traceable and replayable |
| Complete data layer | ShardingSphere sharding, Seata distributed transactions, Canal + RabbitMQ heterogeneous sync, Elasticsearch search and geo-location |
| Four ends in one | Operator / agency / customer share one API set; the customer codebase ships H5 / mini program / App |
| Upgraded baseline | Spring Boot 4.0.10 + JDK 25; javax→jakarta, ES client rewrite and Boot 4 starter replacements are documented |
| Reproducible releases | `build.ps1` → `package.ps1` → `release.ps1`, output fixed as `release/itxinfei-housekeeping-1.0.0.zip` |

## UI

<div align="center">
<img src="docs/images/screens/admin-login.png" width="78%" alt="Admin console login">
</div>

<p align="center"><sub>Admin console login · shared by agency and platform backends</sub></p>

<div align="center">
<img src="docs/images/screens/admin-dashboard.png" width="100%" alt="Admin dashboard">
</div>

<p align="center"><sub>Dashboard · today's orders, analytics and order trend (mock data)</sub></p>

<div align="center">
<img src="docs/itxinfei-housekeeping-workbench.png" width="100%" alt="Operations workbench">
</div>

<p align="center"><sub>Operations workbench · shortcuts, analytics, order / revenue (local demo data)</sub></p>

<div align="center">
<img src="docs/screenshots/demo-staff.png" width="100%" alt="Staff order hall">
</div>

<p align="center"><sub>Staff end · order hall (live demo screenshot, static data)</sub></p>

<div align="center">
<img src="docs/screenshots/demo-user-01.png" width="100%" alt="Customer home">
</div>

<p align="center"><sub>Customer end · service home (live demo screenshot, static data)</sub></p>

## Business model

The service-side of an on-site housekeeping O2O platform. Three roles and two models share one order and settlement model.

| Role | What they do |
| --- | --- |
| Customer | Find services by location in mini program / H5, place and pay |
| Staff / agency | Set service range and skills, grab or accept dispatched orders, serve on site |
| Operator | Publish services per region, set pricing, manage regions and settlement |

- **B2B2C**: the agency lists services and the platform matches and commissions; suited to licensed appliance repair, plumbing and drain-cleaning companies.
- **C2B2C**: the customer posts a need and an agency or individual takes it; suited to fragmented, non-standard demand.

The only difference is who lists the service; the order and settlement model is identical.

**Closed loop:** the operator publishes a service in a region → the customer sees local services by location and pays → the order enters the pool → staff or agency grab it, or the system dispatches it → on-site completion, settlement and platform commission.

Full flow diagram: [docs/images/项目核心业务流程.png](docs/images/项目核心业务流程.png); the two models compared:

<div align="center">
<img src="docs/images/B2B2C与C2B2C的区别.png" width="72%" alt="B2B2C vs C2B2C">
</div>

## Services

| Service | Responsibility |
| --- | --- |
| `itxinfei-housekeeping-gateway` | Gateway: filtering, load balancing, routing (port 11500) |
| `itxinfei-housekeeping-customer` | Customers, staff, agencies |
| `itxinfei-housekeeping-foundations` | Service and region management |
| `itxinfei-housekeeping-orders` | Order domain, containing manager / seize / dispatch / history |
| `itxinfei-housekeeping-trade` | Mini-program payment and refunds |
| `itxinfei-housekeeping-market` | Coupons and campaigns |
| `itxinfei-housekeeping-publics` | Upload, geolocation and other shared capabilities |
| `itxinfei-housekeeping-api` | Remote-call interfaces between services |
| `itxinfei-housekeeping-framework` | 14 architecture components: mvc, rabbitmq, es, mysql, redis, statemachine, seata, canal-sync and more |
| `itxinfei-housekeeping-admin-vue3` / `itxinfei-housekeeping-app-uniapp` | Two frontend projects, see Frontend |

<div align="center">
<img src="docs/images/项目架构.png" width="88%" alt="System architecture">
</div>

## Tech stack

| Layer | Stack |
| --- | --- |
| Backend | JDK 25 · Spring Boot 4.0.10 · Spring Cloud 2025.1.5 · Spring Cloud Alibaba 2025.1.0.0 |
| Registry / config | Nacos 3.3.1 |
| Data | MySQL 8.4.13 · MyBatis-Plus · ShardingSphere 5.5.3 · Seata 2.6.0 |
| Cache / search | Redis 8.10.3 · Redisson · Elasticsearch (search + geo-location) |
| Messaging / sync | RabbitMQ · Canal heterogeneous data sync |
| Scheduling / governance | XXL-Job 3.5 · Sentinel · Sa-Token · spring-statemachine · Knife4j 4.5 |
| Frontend | Vue 3 + TypeScript + TDesign + Vite + Pinia (admin); uni-app (Vue 3) + Vite + uni-ui (customer) |

## Frontend

| Project | Audience | Stack | Local port |
| --- | --- | --- | --- |
| `itxinfei-housekeeping-admin-vue3` | Agency / platform console | Vue 3 + TypeScript + TDesign + Vite + Pinia | 5173 |
| `itxinfei-housekeeping-app-uniapp` | Home customers (H5 / mini program / App) | uni-app (Vue 3) + Vite + uni-ui | 8080 |

Both frontends call the `/api` prefix; Vite proxies to the gateway at `http://localhost:11500`. To change the backend address, update the proxy in `itxinfei-housekeeping-admin-vue3/src/config/proxy.ts`, `vite.config.ts` and `itxinfei-housekeeping-app-uniapp/vite.config.js`.

```bash
cd itxinfei-housekeeping-admin-vue3
npm install
npm run dev       # mock mode, no backend needed
npm run dev:pro   # connect to the real gateway
```

For the customer end, import it into HBuilderX and run to H5 or WeChat mini program.

Two gotchas: the agency console is a TypeScript project and `npm run build` runs `vue-tsc --noEmit` first (the build fails on type errors); H5 geolocation is unreliable in browsers, and `utils/h5Data.js` provides fallback coordinates so the page never goes blank.

## Getting started

Requirements: JDK 25, Maven 3.9+, MySQL, Redis, Nacos, RabbitMQ, Elasticsearch, Canal and XXL-Job. The full middleware list and deployment steps are in the [environment & deployment manual](docs/环境与部署手册.md).

```bash
git clone https://gitee.com/itxinfei/itxinfei-housekeeping.git
cd itxinfei-housekeeping
mvn clean install
```

Start order matters: gateway → customer → publics → foundations → orders → trade → market. Open one terminal per line at the repository root:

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

Canal pitfall: run `reset master` in MySQL and delete the old `meta.dat` before starting Canal, otherwise the binlog position mismatches and sync does not work.

Database scripts live under `sql/`. After services start, Knife4j API docs are served by each service (ports are defined in each `application.yml`; the gateway is 11500).

## Version and release

Current version **v1.0.0**; the single source of truth is the root `pom.xml` `<version>`, and tags follow `v<major>.<minor>.<patch>`. After release the dev line moved to `1.0.1-SNAPSHOT`; do not keep stacking changes on the release number.

Release tooling: `scripts/build.ps1` → `scripts/package.ps1` → `scripts/release.ps1`; the artifact is `release/itxinfei-housekeeping-1.0.0.zip`. See the [release process](docs/发版与发行流程.md) and [CHANGELOG.md](CHANGELOG.md).

Releases: [Gitee Releases](https://gitee.com/itxinfei/itxinfei-housekeeping/releases).

## Docs

| Content | Path |
| --- | --- |
| Docs overview | [`docs/README.md`](docs/README.md) |
| Environment & deployment | [`docs/环境与部署手册.md`](docs/环境与部署手册.md) |
| Upgrade record | [`docs/改造与升级记录.md`](docs/改造与升级记录.md) |
| Solution design | [`docs/方案设计/`](docs/方案设计) |
| Requirements baseline | [`docs/需求文档/README.md`](docs/需求文档/README.md) |

## Boundary

- This is a learning/archive project derived from a public housekeeping O2O course project; it is not built from scratch.
- The online demo under `docs/demo/` is static mock data (access code `itxinfei`, account `admin / 123456`); the full backend must be deployed locally.
- Payment stays in test mode: `pay.realEnabled=false`, sandbox passthrough with no real charge; real merchant credentials, private key, certificates, V3 key and callback domain must be filled and integrated before launch.
- No production deployment or long-running stability load testing has been done.

## License and copyright

This project is derived from a public housekeeping O2O course project; the original course code copyright belongs to the original course provider. The author's modifications and additions (service split, rebranding, documentation, configuration and deployment scripts) are licensed under **Apache-2.0**, see [LICENSE](LICENSE); this license does not cover the original course code and does not constitute a sub-license. Full attribution is in [NOTICE](NOTICE).

Contribution guide: [CONTRIBUTING.md](CONTRIBUTING.md); community code of conduct: [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md); vulnerability reporting: [SECURITY.md](SECURITY.md).

Maintainer [itxinfei](https://gitee.com/itxinfei) ｜ [gitee.com/itxinfei/itxinfei-housekeeping](https://gitee.com/itxinfei/itxinfei-housekeeping) ｜ itxinfei@gmail.com

---

Repo: [gitee.com/itxinfei/itxinfei-housekeeping](https://gitee.com/itxinfei/itxinfei-housekeeping)　·　[github.com/itxinfei/itxinfei-housekeeping](https://github.com/itxinfei/itxinfei-housekeeping)<br>
Website: [itxinfei.github.io/itxinfei-housekeeping](https://itxinfei.github.io/itxinfei-housekeeping/)　·　[itxinfei-housekeeping.pages.dev](https://itxinfei-housekeeping.pages.dev/)

## Contact

Questions, bug reports, cooperation and commercial licensing — reach me directly:

- Email: [itxinfei@gmail.com](mailto:itxinfei@gmail.com)
- QQ: 747011882 · QQ group: [661543188](https://qm.qq.com/cgi-bin/qm/qr?k=gNgch-wCkfUu-QbI7DZSudrax2BN7vY0)
- Personal homepage: [https://itxinfei.github.io](https://itxinfei.github.io) (scan to visit)
  <img src="wechat-qr.jpg" alt="ITXINFEI personal homepage QR code" width="160">
- Gitee: [gitee.com/itxinfei](https://gitee.com/itxinfei) · GitHub: [github.com/itxinfei](https://github.com/itxinfei)
