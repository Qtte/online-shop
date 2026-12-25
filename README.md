# 高并发在线商城系统（Online Shop）

基于 **Spring Boot + MyBatis + MySQL + Redis + RabbitMQ + Vue 2 (TypeScript)** 实现的在线购物商城系统，重点围绕**高并发下单链路**完成了防重复提交、库存防超卖、Redis 预扣与 RabbitMQ 异步建单、未支付订单延迟关单与双库存回补等核心后端工程重构，并通过 **JMeter** 完成了多场景压测对比验证。

---

## 核心特性

### 1. 高并发下单链路演进
围绕核心接口 `POST /common/order/buy` 完成了 4 阶段架构演进与对照验证：
1. **乐观锁（`version`）方案**：热点库存竞争激烈、冲突重试严重（100 并发下成功率低且耗时高）；
2. **数据库原子扣减**：`UPDATE goods SET stock = stock - 1 WHERE id = ? AND stock >= 1`，解决超卖问题；
3. **Redis 预扣库存**：热点库存扣减前置到 Redis，降低 MySQL 热点行锁争用；
4. **Redis 预扣 + RabbitMQ 异步建单（最终方案）**：请求快速完成防重与库存预扣后投递 MQ 异步落库，同时配合 RabbitMQ 延迟队列实现未支付订单超时自动取消并同步回补 **MySQL + Redis 双库存**。

```text
POST /common/order/buy
        │
        ▼
  1. JWT 鉴权 & 参数校验
        │
        ▼
  2. Redis 防重复提交校验（杜绝同一用户重复下单）
        │
        ▼
  3. Redis 预扣热点库存（售罄即快速失败，无超卖）
        │
        ▼
  4. 投递 RabbitMQ 订单创建消息（主链路快速返回）
        │
        ├──▶ OrderMessageConsumer 异步创建订单 & 扣减 MySQL 库存（幂等消费）
        │
        └──▶ RabbitMQ 延迟队列（超时未支付自动关单 → 订单置为取消状态 → 双回补 MySQL & Redis 库存）
```

### 2. 核心业务模块
- **用户端**：JWT 登录鉴权、商品浏览与分类检索、购物车、收货地址簿、立即购买下单、订单详情与支付流程；
- **管理端**：员工管理、商品与分类管理、广告与店铺配置管理；
- **基础工程**：Druid 连接池、拦截器统一鉴权、全局异常处理、自定义参数校验与 Knife4j 接口文档。

---

## JMeter 压测对比实测数据

统一口径：`POST /common/order/buy`，每次购买 1 件，同批测试用户与 JMeter 脚本，对比 **「DB 原子扣减 + 同步建单」** 与 **「Redis 预扣 + RabbitMQ 异步建单」** 两个版本：

### 场景一：100 用户并发，100 库存（全量成交）

| 版本 | 成功/失败 | 平均耗时 | P95 | P99 | 吞吐量 | 业务校验 |
|---|---:|---:|---:|---:|---:|---|
| DB 原子扣减 + 同步建单 | 100 / 0 | 684.95 ms | 932 ms | 948 ms | 104.17 req/s | 0 超卖 / 0 重单 |
| **Redis 预扣 + MQ 异步建单** | **100 / 0** | **153.85 ms** | **211 ms** | **213 ms** | **456.62 req/s** | **0 超卖 / 0 重单** |
| **优化幅度** | — | **-77.5%** | **-77.4%** | **-77.5%** | **+338.3%** | — |

### 场景二：300 用户抢 100 库存（热点抢购）

| 版本 | 成功/失败 | 平均耗时 | P95 | P99 | 吞吐量 | 业务校验 |
|---|---:|---:|---:|---:|---:|---|
| DB 原子扣减 + 同步建单 | 100 / 200 | 307.60 ms | 616 ms | 628 ms | 475.44 req/s | 0 超卖 / 0 重单 |
| **Redis 预扣 + MQ 异步建单** | **100 / 200** | **281.17 ms** | **396 ms** | **414 ms** | **712.59 req/s** | **0 超卖 / 0 重单** |
| **优化幅度** | — | **-8.6%** | **-35.7%** | **-34.1%** | **+49.9%** | — |

### 场景三：100 用户下单但不支付（超时关单与双库存回补）

| 版本 | 成功/失败 | 平均耗时 | P95 | P99 | 吞吐量 | 超时补偿验证 |
|---|---:|---:|---:|---:|---:|---|
| DB 原子扣减 + 同步建单 | 100 / 0 | 291.50 ms | 494 ms | 507 ms | 193.80 req/s | 超时取消并回补 DB 库存 |
| **Redis 预扣 + MQ 异步建单** | **100 / 0** | **109.83 ms** | **149 ms** | **151 ms** | **645.16 req/s** | **超时取消并双回补 DB & Redis 库存** |

---

## 技术栈

- **后端**：Java、Spring Boot、MyBatis、MySQL、Druid、Redis、RabbitMQ、JWT、Knife4j
- **前端**：Vue 2、TypeScript、Vue Router、Vuex、Element UI、Axios
- **压测与验证**：JMeter

---

## 项目结构

```text
online-shop/
├── BackEnd/
│   └── online-shopping/
│       └── sky-take-out/
│           ├── sky-common/    # 通用常量、异常、工具类、JWT/OSS 属性配置
│           ├── sky-pojo/      # Entity、DTO、VO 模型定义
│           └── sky-server/    # Controller、Service、Mapper、RabbitMQ/Redis 配置与消费者
└── FrontEnd/                  # Vue 2 + TypeScript + Element UI 前端工程
```

---

## 快速启动

### 1. 环境准备
- JDK 17（或 JDK 8+/11+，与本地 Maven 环境一致）
- Maven 3.6+
- MySQL 8.0、Redis、RabbitMQ
- Node.js 16+

### 2. 配置并启动后端
1. 修改 `BackEnd/online-shopping/sky-take-out/sky-server/src/main/resources/application-dev.yml` 中的 MySQL、Redis、RabbitMQ 连接配置；
2. 启动 `SkyApplication`（默认端口 `8080`）：

```bash
cd BackEnd/online-shopping/sky-take-out
mvn clean compile
```

### 3. 启动前端

```bash
cd FrontEnd
npm install
npm run serve
```
