# Ozon AI 选品上架工作台技术文档 v1.0

## 1. 项目定位

本系统不是传统 ERP，也不是简单的 1688 采集铺货工具，而是面向 Ozon 跨境电商运营的“人机协同工作台”。

系统核心目标：

> 从 1688 商品链接开始，完成商品采集、数据清洗、成本利润测算、AI 生成俄文商品卡、图片管理、人工审核、导出 Ozon 上架资料，并为后续接入 Ozon API 做好架构准备。

第一版服务对象只有开发者本人，因此系统优先级是：

1. 能稳定跑通业务闭环。
2. 前端可手动点击、可审核、可修改。
3. 后端代码清晰，方便长期扩展。
4. Docker 部署在局域网 Windows 电脑上。
5. 不过度设计，但核心组件一次选对。

---

## 2. 第一版业务边界

### 2.1 第一版必须实现

第一版聚焦以下闭环：

```text
1688 商品链接
→ 点击采集
→ 调用万邦 API
→ 商品原始数据入库
→ SKU / 图片 / 属性解析
→ 图片下载到 MinIO
→ 成本利润测算
→ AI 生成 Ozon 俄文标题、描述、关键词、属性草稿
→ 人工审核与修改
→ 导出 Ozon Excel / 图片包
```

### 2.2 第一版暂不实现

以下功能第一版不做，避免项目变重：

```text
自动采购
自动下单
自动发货
复杂订单系统
复杂库存系统
财务系统
多租户 SaaS
多店铺权限体系
复杂客服系统
复杂广告投放系统
自动跟卖
Kubernetes 部署
微服务拆分
```

### 2.3 第二阶段再做

```text
Ozon API 商品推送
Ozon 图片上传
Ozon 商品审核状态回查
Ozon 价格更新
Ozon 库存更新
Ozon 销售数据拉取
商品优化建议
```

---

## 3. 总体架构

### 3.1 架构风格

采用：

```text
单体应用 + 模块化代码 + RabbitMQ 异步任务 + Docker Compose 单机部署
```

不采用微服务。

原因：

1. 当前只有一个人开发和使用。
2. 系统业务复杂度主要在流程和数据，不在高并发。
3. 单体更容易调试、部署、维护。
4. 通过 package/module 方式保持代码边界，后期需要时再拆服务。

### 3.2 总体架构图

```text
浏览器
  ↓
Vue 3 + Element Plus 前端
  ↓
Nginx
  ↓
Spring Boot 3 后端
  ├── Sa-Token 登录鉴权
  ├── MyBatis-Plus 业务数据访问
  ├── RabbitMQ 任务投递
  ├── Redis / Redisson 缓存与锁
  ├── Spring AI / WebClient 调用本地 AI
  ├── WebClient 调用万邦 API
  ├── MinIO SDK 管理图片与文件
  ├── EasyExcel 导出表格
  └── 定时任务 / 任务状态管理
        ↓
MySQL 8       商品、SKU、草稿、任务、AI 记录
Redis         缓存、锁、防重复提交
RabbitMQ      异步任务队列
MinIO         图片、Excel、图片包
本地 AI API   标题、描述、关键词、属性生成
万邦 API      1688 商品采集
Ozon API      第二阶段接入
```

---

## 4. 技术栈选型

## 4.1 后端技术栈

| 类型 | 组件 | 用途 |
|---|---|---|
| JDK | Java 21 | 长期支持、性能好、适合 Spring Boot 3 |
| 后端框架 | Spring Boot 3.x | 主应用框架 |
| Web | Spring Web MVC | REST API |
| 参数校验 | Spring Validation | 表单参数、DTO 校验 |
| ORM | MyBatis-Plus | CRUD、LambdaQueryWrapper、分页 |
| 数据库 | MySQL 8 | 业务数据存储 |
| 缓存/锁 | Redis + Redisson | 缓存、防重复、分布式锁 |
| 消息队列 | RabbitMQ | 异步任务执行 |
| 权限 | Sa-Token | 登录、鉴权、会话管理 |
| AI | Spring AI + 自定义 WebClient | 接本地 OpenAI-compatible API |
| 文件存储 | MinIO SDK | 图片、Excel、ZIP 文件 |
| Excel | EasyExcel | Ozon 表格导出 |
| 工具库 | Hutool | 字符串、日期、JSON、文件辅助 |
| 对象转换 | MapStruct | Entity / DTO / VO 转换 |
| API 文档 | Knife4j / springdoc-openapi | 接口文档与调试 |
| 简化代码 | Lombok | Getter/Setter/Builder |
| HTTP Client | Spring RestClient / WebClient | 调万邦、AI、Ozon API |

## 4.2 前端技术栈

| 类型 | 组件 | 用途 |
|---|---|---|
| 框架 | Vue 3 | 后台系统开发效率高 |
| 构建 | Vite | 快速开发构建 |
| 语言 | TypeScript | 类型安全 |
| UI | Element Plus | 表格、表单、弹窗、后台组件成熟 |
| 状态管理 | Pinia | 用户、配置、任务状态 |
| 路由 | Vue Router | 页面路由 |
| HTTP | Axios | 调用后端 API |
| 表格 | Element Plus Table | 商品、SKU、任务、草稿列表 |

## 4.3 部署技术栈

| 类型 | 组件 | 用途 |
|---|---|---|
| 容器 | Docker | 服务容器化 |
| 编排 | Docker Compose | 单机部署 |
| 反向代理 | Nginx | 前端静态资源、后端代理 |
| 数据库 | MySQL 8 container | 业务数据 |
| 缓存 | Redis container | 缓存和锁 |
| 队列 | RabbitMQ management container | 异步任务 |
| 文件 | MinIO container | 图片和文件 |

---

## 5. 部署环境规划

### 5.1 开发环境

开发电脑：本地 Mac / Windows / Linux 均可。

推荐开发方式：

```text
本地 Docker 跑 MySQL、Redis、RabbitMQ、MinIO
本地 IDEA 跑 Spring Boot
本地 VS Code/WebStorm 跑 Vue dev server
```

这样开发环境与部署环境隔离，不依赖局域网服务器。

### 5.2 生产环境

部署机器：局域网另一台 Windows 电脑。

建议安装：

```text
Docker Desktop
WSL2 backend
Git
```

部署目录：

```text
D:\docker\ozon-workbench
```

目录结构：

```text
D:\docker\ozon-workbench
├── docker-compose.yml
├── .env
├── mysql
│   └── data
├── redis
│   └── data
├── rabbitmq
│   └── data
├── minio
│   └── data
├── backend
│   └── app.jar
├── frontend
│   └── dist
└── nginx
    └── nginx.conf
```

访问地址：

```text
http://部署电脑IP:8080
```

示例：

```text
http://192.168.1.20:8080
```

---

## 6. Docker Compose 设计

### 6.1 服务清单

```text
mysql
redis
rabbitmq
minio
backend
nginx
```

### 6.2 docker-compose.yml 示例

```yaml
version: "3.9"

services:
  mysql:
    image: mysql:8.4
    container_name: ozon-mysql
    restart: always
    environment:
      MYSQL_ROOT_PASSWORD: ${MYSQL_ROOT_PASSWORD}
      MYSQL_DATABASE: ozon_workbench
      MYSQL_USER: ozon
      MYSQL_PASSWORD: ${MYSQL_PASSWORD}
      TZ: Asia/Shanghai
    ports:
      - "3306:3306"
    volumes:
      - ./mysql/data:/var/lib/mysql
    command:
      --character-set-server=utf8mb4
      --collation-server=utf8mb4_unicode_ci
      --default-time-zone=+08:00

  redis:
    image: redis:7.2
    container_name: ozon-redis
    restart: always
    ports:
      - "6379:6379"
    volumes:
      - ./redis/data:/data
    command: redis-server --appendonly yes --requirepass ${REDIS_PASSWORD}

  rabbitmq:
    image: rabbitmq:3.13-management
    container_name: ozon-rabbitmq
    restart: always
    ports:
      - "5672:5672"
      - "15672:15672"
    environment:
      RABBITMQ_DEFAULT_USER: ${RABBITMQ_USER}
      RABBITMQ_DEFAULT_PASS: ${RABBITMQ_PASSWORD}
      RABBITMQ_DEFAULT_VHOST: /ozon
      TZ: Asia/Shanghai
    volumes:
      - ./rabbitmq/data:/var/lib/rabbitmq

  minio:
    image: minio/minio:latest
    container_name: ozon-minio
    restart: always
    ports:
      - "9000:9000"
      - "9001:9001"
    environment:
      MINIO_ROOT_USER: ${MINIO_ROOT_USER}
      MINIO_ROOT_PASSWORD: ${MINIO_ROOT_PASSWORD}
    volumes:
      - ./minio/data:/data
    command: server /data --console-address ":9001"

  backend:
    image: eclipse-temurin:21-jre
    container_name: ozon-backend
    restart: always
    depends_on:
      - mysql
      - redis
      - rabbitmq
      - minio
    ports:
      - "8081:8081"
    volumes:
      - ./backend/app.jar:/app/app.jar
      - ./backend/logs:/app/logs
    environment:
      SPRING_PROFILES_ACTIVE: prod
      TZ: Asia/Shanghai
    command: java -jar /app/app.jar

  nginx:
    image: nginx:1.27
    container_name: ozon-nginx
    restart: always
    depends_on:
      - backend
    ports:
      - "8080:80"
    volumes:
      - ./frontend/dist:/usr/share/nginx/html
      - ./nginx/nginx.conf:/etc/nginx/nginx.conf
```

### 6.3 .env 示例

```env
MYSQL_ROOT_PASSWORD=root_password
MYSQL_PASSWORD=ozon_password
REDIS_PASSWORD=redis_password
RABBITMQ_USER=ozon
RABBITMQ_PASSWORD=ozon_password
MINIO_ROOT_USER=minioadmin
MINIO_ROOT_PASSWORD=minio_password
```

---

## 7. 后端项目结构

### 7.1 推荐项目名

```text
ozon-workbench-server
```

### 7.2 package 结构

```text
com.yourname.ozon
├── OzonWorkbenchApplication.java
├── common
│   ├── result
│   ├── exception
│   ├── enums
│   ├── config
│   ├── constant
│   └── util
├── auth
│   ├── controller
│   ├── service
│   ├── dto
│   └── vo
├── system
│   ├── config
│   ├── dict
│   └── user
├── source
│   ├── controller
│   ├── service
│   ├── client
│   ├── parser
│   ├── mapper
│   ├── entity
│   ├── dto
│   └── vo
├── product
│   ├── controller
│   ├── service
│   ├── mapper
│   ├── entity
│   ├── dto
│   └── vo
├── ozon
│   ├── controller
│   ├── service
│   ├── client
│   ├── export
│   ├── mapper
│   ├── entity
│   ├── dto
│   └── vo
├── pricing
│   ├── controller
│   ├── service
│   ├── calculator
│   ├── mapper
│   ├── entity
│   ├── dto
│   └── vo
├── ai
│   ├── controller
│   ├── service
│   ├── client
│   ├── prompt
│   ├── mapper
│   ├── entity
│   ├── dto
│   └── vo
├── image
│   ├── controller
│   ├── service
│   ├── storage
│   ├── mapper
│   ├── entity
│   ├── dto
│   └── vo
├── export
│   ├── controller
│   ├── service
│   ├── excel
│   ├── mapper
│   ├── entity
│   └── vo
├── task
│   ├── controller
│   ├── service
│   ├── mq
│   ├── mapper
│   ├── entity
│   ├── dto
│   └── vo
└── monitor
    ├── apiLog
    └── errorLog
```

### 7.3 分层规则

```text
Controller：只处理 HTTP 入参、出参，不写业务逻辑
Service：业务逻辑
Client：外部 API 调用，例如万邦、AI、Ozon
Parser：第三方原始数据解析
Mapper：MyBatis-Plus 数据访问
Entity：数据库实体
DTO：请求对象
VO：返回对象
Converter：对象转换，优先 MapStruct
```

---

## 8. 前端项目结构

### 8.1 推荐项目名

```text
ozon-workbench-web
```

### 8.2 目录结构

```text
src
├── api
│   ├── auth.ts
│   ├── sourceProduct.ts
│   ├── productDraft.ts
│   ├── pricing.ts
│   ├── ai.ts
│   ├── image.ts
│   ├── export.ts
│   └── task.ts
├── assets
├── components
│   ├── TaskProgress.vue
│   ├── ImagePreviewGrid.vue
│   ├── SkuTable.vue
│   ├── JsonViewer.vue
│   └── ProfitResultCard.vue
├── layouts
│   └── BasicLayout.vue
├── router
│   └── index.ts
├── stores
│   ├── user.ts
│   ├── settings.ts
│   └── task.ts
├── views
│   ├── login
│   ├── dashboard
│   ├── source-product
│   │   ├── SourceProductList.vue
│   │   ├── SourceProductCollect.vue
│   │   └── SourceProductDetail.vue
│   ├── product-draft
│   │   ├── ProductDraftList.vue
│   │   └── ProductDraftEdit.vue
│   ├── pricing
│   │   └── PricingPage.vue
│   ├── image
│   │   └── ImageManagePage.vue
│   ├── export
│   │   └── ExportPage.vue
│   └── settings
│       ├── AiSettings.vue
│       ├── OneboundSettings.vue
│       ├── OzonSettings.vue
│       └── LogisticsSettings.vue
└── utils
    ├── request.ts
    ├── auth.ts
    └── format.ts
```

---

## 9. 核心业务流程

## 9.1 1688 采集流程

```text
前端输入 1688 链接
  ↓
POST /api/source-products/collect
  ↓
创建 operation_task
  ↓
发送 RabbitMQ 消息：source.collect
  ↓
返回 taskId
  ↓
前端轮询 /api/tasks/{taskId}
  ↓
消费者调用万邦 API
  ↓
保存 source_product 原始数据
  ↓
解析 source_sku、source_image
  ↓
发送图片下载任务 image.download
  ↓
任务完成
```

## 9.2 图片下载流程

```text
source_image 中保存原始图片 URL
  ↓
发送 image.download 消息
  ↓
消费者下载图片
  ↓
上传到 MinIO
  ↓
更新 source_image.local_url
  ↓
标记图片状态
```

## 9.3 Ozon 草稿生成流程

```text
前端点击生成 Ozon 草稿
  ↓
创建 product_draft 基础记录
  ↓
发送 ai.generate 消息
  ↓
消费者读取 source_product、source_sku、source_image
  ↓
调用 AI 生成：俄文标题、描述、关键词、属性建议
  ↓
保存 ai_generation_record
  ↓
更新 product_draft
  ↓
前端展示草稿
  ↓
人工修改并确认
```

## 9.4 成本利润测算流程

```text
前端进入成本测算页
  ↓
选择 SKU
  ↓
输入或使用默认参数：采购价、重量、物流费、佣金、汇率、目标毛利
  ↓
后端 PricingService 计算
  ↓
保存 pricing_result
  ↓
前端展示建议售价、利润率、判断结果
```

## 9.5 导出流程

```text
前端点击导出 Ozon Excel
  ↓
创建 export_record
  ↓
发送 export.excel 消息
  ↓
消费者读取 product_draft、sku、attribute、image
  ↓
EasyExcel 生成 Excel
  ↓
上传 MinIO
  ↓
更新 export_record.download_url
  ↓
前端展示下载按钮
```

---

## 10. RabbitMQ 设计

### 10.1 设计原则

RabbitMQ 只负责异步任务执行，不保存业务状态。

任务状态必须保存在 MySQL 的 `operation_task` 表中。

### 10.2 Exchange

```text
ozon.workbench.exchange
```

类型：Direct Exchange。

### 10.3 Queue 设计

| Queue | Routing Key | 用途 |
|---|---|---|
| q.source.collect | source.collect | 1688 商品采集 |
| q.image.download | image.download | 图片下载与上传 MinIO |
| q.ai.generate | ai.generate | AI 生成标题、描述、关键词、属性 |
| q.pricing.calculate | pricing.calculate | 成本测算，可选同步也可异步 |
| q.export.excel | export.excel | Excel 导出 |
| q.ozon.push | ozon.push | 第二阶段 Ozon API 推送 |
| q.dead | dead | 死信队列 |

### 10.4 消息体设计

```json
{
  "taskId": 10001,
  "taskType": "SOURCE_COLLECT",
  "targetType": "SOURCE_PRODUCT",
  "targetId": null,
  "bizKey": "1688:offer:123456",
  "payload": {
    "url": "https://detail.1688.com/offer/xxx.html"
  },
  "createdAt": "2026-05-24T10:00:00"
}
```

### 10.5 消费者规则

消费者执行流程：

```text
接收消息
  ↓
查询 operation_task
  ↓
如果状态不是 PENDING / RETRY，则拒绝或忽略
  ↓
状态改为 RUNNING
  ↓
执行业务
  ↓
成功：状态 SUCCESS，手动 ACK
  ↓
失败：记录错误，状态 FAILED 或 RETRY，手动 ACK 或进入死信
```

### 10.6 重试策略

第一版建议简单策略：

1. 消费失败后更新 `retry_count`。
2. 如果 `retry_count < max_retry_count`，重新发送消息。
3. 超过重试次数，任务标记为 FAILED。
4. 严重异常进入死信队列。

不要第一版就做复杂延迟队列插件。

---

## 11. 数据库设计

## 11.1 用户表：sys_user

```sql
CREATE TABLE sys_user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  nickname VARCHAR(64),
  status VARCHAR(20) NOT NULL DEFAULT 'ENABLE',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## 11.2 系统配置表：sys_config

```sql
CREATE TABLE sys_config (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  config_key VARCHAR(128) NOT NULL UNIQUE,
  config_value TEXT,
  config_group VARCHAR(64),
  remark VARCHAR(255),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## 11.3 来源商品表：source_product

```sql
CREATE TABLE source_product (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  source_platform VARCHAR(32) NOT NULL,
  source_product_id VARCHAR(128),
  source_url TEXT NOT NULL,
  title_cn TEXT,
  supplier_name VARCHAR(255),
  supplier_url TEXT,
  min_price_cny DECIMAL(10,2),
  max_price_cny DECIMAL(10,2),
  raw_json JSON,
  collect_status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
  status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_source_product_id (source_product_id),
  KEY idx_collect_status (collect_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## 11.4 来源 SKU 表：source_sku

```sql
CREATE TABLE source_sku (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  source_product_id BIGINT NOT NULL,
  source_sku_id VARCHAR(128),
  sku_name_cn VARCHAR(255),
  sku_attrs_json JSON,
  price_cny DECIMAL(10,2),
  stock INT,
  weight_kg DECIMAL(10,3),
  length_cm DECIMAL(10,2),
  width_cm DECIMAL(10,2),
  height_cm DECIMAL(10,2),
  raw_json JSON,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_source_product_id (source_product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## 11.5 来源图片表：source_image

```sql
CREATE TABLE source_image (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  source_product_id BIGINT NOT NULL,
  source_sku_id BIGINT,
  image_type VARCHAR(32) NOT NULL,
  original_url TEXT NOT NULL,
  minio_bucket VARCHAR(64),
  minio_object_key VARCHAR(512),
  local_url TEXT,
  sort_no INT DEFAULT 0,
  has_chinese_text BOOLEAN DEFAULT FALSE,
  has_watermark BOOLEAN DEFAULT FALSE,
  status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_source_product_id (source_product_id),
  KEY idx_source_sku_id (source_sku_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## 11.6 Ozon 商品草稿表：product_draft

```sql
CREATE TABLE product_draft (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  source_product_id BIGINT NOT NULL,
  title_cn TEXT,
  title_ru TEXT,
  description_ru MEDIUMTEXT,
  keywords_ru TEXT,
  product_type_cn VARCHAR(128),
  product_type_ru VARCHAR(128),
  brand VARCHAR(128),
  material VARCHAR(255),
  country VARCHAR(64) DEFAULT 'Китай',
  ozon_category_id VARCHAR(128),
  ozon_category_name VARCHAR(255),
  risk_level VARCHAR(32),
  review_status VARCHAR(32) NOT NULL DEFAULT 'AI_DRAFT',
  status VARCHAR(32) NOT NULL DEFAULT 'DRAFT',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_source_product_id (source_product_id),
  KEY idx_review_status (review_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## 11.7 草稿 SKU 表：product_draft_sku

```sql
CREATE TABLE product_draft_sku (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  draft_id BIGINT NOT NULL,
  source_sku_id BIGINT,
  sku_name_cn VARCHAR(255),
  sku_name_ru VARCHAR(255),
  color_ru VARCHAR(128),
  size_ru VARCHAR(128),
  cost_price_cny DECIMAL(10,2),
  suggested_price_rub DECIMAL(10,2),
  stock INT,
  weight_kg DECIMAL(10,3),
  length_cm DECIMAL(10,2),
  width_cm DECIMAL(10,2),
  height_cm DECIMAL(10,2),
  status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_draft_id (draft_id),
  KEY idx_source_sku_id (source_sku_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## 11.8 草稿属性表：product_draft_attribute

```sql
CREATE TABLE product_draft_attribute (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  draft_id BIGINT NOT NULL,
  attribute_name_cn VARCHAR(255),
  attribute_name_ru VARCHAR(255),
  ozon_attribute_id VARCHAR(128),
  attribute_value TEXT,
  value_source VARCHAR(32),
  confidence DECIMAL(5,2),
  is_required BOOLEAN DEFAULT FALSE,
  is_confirmed BOOLEAN DEFAULT FALSE,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_draft_id (draft_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## 11.9 成本测算表：pricing_result

```sql
CREATE TABLE pricing_result (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  draft_id BIGINT NOT NULL,
  draft_sku_id BIGINT,
  purchase_cost_cny DECIMAL(10,2),
  domestic_shipping_cny DECIMAL(10,2),
  packaging_cost_cny DECIMAL(10,2),
  label_cost_cny DECIMAL(10,2),
  international_shipping_cny DECIMAL(10,2),
  ozon_commission_rate DECIMAL(6,4),
  exchange_rate DECIMAL(10,4),
  target_margin_rate DECIMAL(6,4),
  suggested_price_rub DECIMAL(10,2),
  estimated_profit_rub DECIMAL(10,2),
  profit_rate DECIMAL(6,4),
  decision VARCHAR(32),
  remark TEXT,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_draft_id (draft_id),
  KEY idx_draft_sku_id (draft_sku_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## 11.10 AI 生成记录表：ai_generation_record

```sql
CREATE TABLE ai_generation_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  task_id BIGINT,
  biz_type VARCHAR(64) NOT NULL,
  target_type VARCHAR(64),
  target_id BIGINT,
  provider VARCHAR(64),
  model_name VARCHAR(128),
  prompt MEDIUMTEXT,
  input_json JSON,
  output_text MEDIUMTEXT,
  output_json JSON,
  success BOOLEAN DEFAULT FALSE,
  error_message TEXT,
  duration_ms BIGINT,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_target (target_type, target_id),
  KEY idx_biz_type (biz_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## 11.11 任务表：operation_task

```sql
CREATE TABLE operation_task (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  task_type VARCHAR(64) NOT NULL,
  target_type VARCHAR(64),
  target_id BIGINT,
  biz_key VARCHAR(255),
  status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
  progress INT DEFAULT 0,
  retry_count INT DEFAULT 0,
  max_retry_count INT DEFAULT 3,
  input_json JSON,
  output_json JSON,
  error_message TEXT,
  started_at DATETIME,
  finished_at DATETIME,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_task_type (task_type),
  KEY idx_status (status),
  KEY idx_target (target_type, target_id),
  KEY idx_biz_key (biz_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## 11.12 导出记录表：export_record

```sql
CREATE TABLE export_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  draft_id BIGINT NOT NULL,
  export_type VARCHAR(32) NOT NULL,
  minio_bucket VARCHAR(64),
  minio_object_key VARCHAR(512),
  download_url TEXT,
  status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
  error_message TEXT,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_draft_id (draft_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## 11.13 API 调用日志表：api_call_log

```sql
CREATE TABLE api_call_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  api_provider VARCHAR(64) NOT NULL,
  api_name VARCHAR(128),
  request_url TEXT,
  request_body MEDIUMTEXT,
  response_body MEDIUMTEXT,
  success BOOLEAN DEFAULT FALSE,
  status_code INT,
  error_message TEXT,
  duration_ms BIGINT,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_api_provider (api_provider),
  KEY idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

---

## 12. 核心接口设计

## 12.1 登录接口

```text
POST /api/auth/login
POST /api/auth/logout
GET  /api/auth/me
```

## 12.2 系统配置接口

```text
GET  /api/system/configs
PUT  /api/system/configs/{key}
POST /api/system/configs/test-onebound
POST /api/system/configs/test-ai
POST /api/system/configs/test-minio
```

## 12.3 1688 来源商品接口

```text
POST /api/source-products/collect
GET  /api/source-products
GET  /api/source-products/{id}
GET  /api/source-products/{id}/raw-json
POST /api/source-products/{id}/recollect
POST /api/source-products/{id}/generate-draft
```

采集请求：

```json
{
  "url": "https://detail.1688.com/offer/xxx.html"
}
```

返回：

```json
{
  "taskId": 10001,
  "message": "采集任务已创建"
}
```

## 12.4 图片接口

```text
GET  /api/source-products/{id}/images
POST /api/source-products/{id}/images/download
PUT  /api/images/{id}/mark-status
```

## 12.5 Ozon 草稿接口

```text
GET  /api/product-drafts
GET  /api/product-drafts/{id}
PUT  /api/product-drafts/{id}
POST /api/product-drafts/{id}/ai-generate
POST /api/product-drafts/{id}/confirm
POST /api/product-drafts/{id}/reject
```

## 12.6 成本测算接口

```text
POST /api/product-drafts/{id}/pricing/calculate
GET  /api/product-drafts/{id}/pricing/results
```

测算请求：

```json
{
  "exchangeRate": 12.5,
  "ozonCommissionRate": 0.15,
  "targetMarginRate": 0.35,
  "domesticShippingCny": 3.0,
  "packagingCostCny": 1.5,
  "labelCostCny": 1.0,
  "internationalShippingCnyPerKg": 38.0
}
```

## 12.7 导出接口

```text
POST /api/product-drafts/{id}/export/ozon-excel
POST /api/product-drafts/{id}/export/image-zip
GET  /api/exports/{id}
```

## 12.8 任务接口

```text
GET /api/tasks/{taskId}
GET /api/tasks
POST /api/tasks/{taskId}/retry
POST /api/tasks/{taskId}/cancel
```

任务返回：

```json
{
  "id": 10001,
  "taskType": "SOURCE_COLLECT",
  "status": "RUNNING",
  "progress": 40,
  "errorMessage": null
}
```

---

## 13. AI 模块设计

### 13.1 AI 接入原则

AI 不能直接覆盖人工确认字段。

AI 输出流程：

```text
AI 生成
  ↓
保存 ai_generation_record
  ↓
写入草稿字段
  ↓
标记为 AI_DRAFT
  ↓
人工审核
  ↓
人工确认后变为 CONFIRMED
```

### 13.2 AI Client 抽象

```java
public interface AiClient {
    AiGenerateResponse generate(AiGenerateRequest request);
}
```

实现：

```text
SpringAiClient
OpenAiCompatibleWebClient
```

保留两个实现的原因：

1. Spring AI 方便集成。
2. 本地 OpenAI-compatible API 可能不完全标准，必要时可用 WebClient 自己拼请求。

### 13.3 AI 任务类型

```text
NORMALIZE_PRODUCT          商品清洗
GENERATE_TITLE_RU          俄文标题
GENERATE_DESCRIPTION_RU    俄文描述
GENERATE_KEYWORDS_RU       俄文关键词
GUESS_OZON_ATTRIBUTES      Ozon 属性建议
CHECK_PRODUCT_RISK         风险检测
GENERATE_IMAGE_COPY        图片俄文文案
```

### 13.4 模型配置

系统设置中保存：

```text
ai.base-url
ai.api-key
ai.model
ai.timeout-seconds
ai.temperature
```

任务级模型配置第二阶段再做。

### 13.5 Prompt 原则

Prompt 必须要求 AI：

1. 不编造商品不存在的参数。
2. 不添加未经证实的品牌。
3. 不使用夸张营销词。
4. 不写医疗、功效、安全认证等无依据内容。
5. 俄文自然、本地化。
6. 输出 JSON，方便后端解析。

示例输出结构：

```json
{
  "titleRu": "...",
  "descriptionRu": "...",
  "keywordsRu": ["..."],
  "attributes": [
    {
      "name": "Материал",
      "value": "...",
      "source": "raw",
      "confidence": 0.95
    }
  ],
  "risks": [
    {
      "type": "IMAGE_TEXT",
      "message": "图片包含中文，需要处理"
    }
  ]
}
```

---

## 14. 成本利润测算设计

### 14.1 成本项

```text
采购成本
国内运费
包装费
贴单费
国际物流费
Ozon 佣金
尾程费用
广告预算
汇率损耗
退货/损耗预估
```

第一版先做核心项：

```text
采购成本
国内运费
包装费
贴单费
国际物流费
Ozon 佣金
汇率
目标毛利率
```

### 14.2 公式

```text
总成本 CNY = 采购成本 + 国内运费 + 包装费 + 贴单费 + 国际物流费

总成本 RUB = 总成本 CNY × 汇率

不含佣金目标售价 RUB = 总成本 RUB / (1 - 目标毛利率)

考虑 Ozon 佣金后的建议售价 RUB = 总成本 RUB / (1 - 目标毛利率 - Ozon佣金率)

预估利润 RUB = 售价 × (1 - Ozon佣金率) - 总成本RUB

利润率 = 预估利润 / 售价
```

### 14.3 判断规则

```text
利润率 >= 35%：可测
利润率 20% - 35%：谨慎
利润率 < 20%：不建议
重量过高：谨慎
体积重过高：不建议
采购价过高：谨慎
图片需大量重做：谨慎
```

---

## 15. MinIO 文件存储设计

### 15.1 Bucket

```text
ozon-workbench
```

第一版一个 bucket 即可。

### 15.2 Object Key 规则

```text
source/1688/{sourceProductId}/main/{imageId}.jpg
source/1688/{sourceProductId}/sku/{skuId}/{imageId}.jpg
source/1688/{sourceProductId}/detail/{imageId}.jpg
ozon/draft/{draftId}/images/{imageId}.jpg
export/draft/{draftId}/excel/{exportId}.xlsx
export/draft/{draftId}/zip/{exportId}.zip
```

### 15.3 图片状态

```text
PENDING          待下载
DOWNLOADING      下载中
DOWNLOADED       已下载
FAILED           下载失败
USABLE           可用于 Ozon
NEED_REMAKE      需要重做
DISABLED         禁用
```

---

## 16. 前端页面设计

## 16.1 登录页

字段：

```text
用户名
密码
登录按钮
```

一个人用也必须登录，避免局域网其他人访问。

## 16.2 工作台首页

展示：

```text
今日采集商品数
待生成草稿数
待审核草稿数
已导出商品数
失败任务数
```

## 16.3 1688 商品采集页

功能：

```text
输入 1688 链接
点击采集
显示任务进度
跳转商品详情
```

## 16.4 来源商品列表页

表格字段：

```text
商品图
中文标题
来源平台
供应商
价格区间
SKU 数
采集状态
创建时间
操作
```

操作：

```text
查看
重新采集
生成草稿
删除
```

## 16.5 来源商品详情页

区域：

```text
基础信息
SKU 列表
图片列表
商品属性
原始 JSON
任务日志
```

按钮：

```text
下载图片
生成 Ozon 草稿
成本测算
查看原始 JSON
```

## 16.6 Ozon 草稿编辑页

左侧：1688 原始信息。

右侧：Ozon 草稿字段。

字段：

```text
俄文标题
俄文描述
关键词
类目
品牌
材质
颜色
国家
属性
SKU
风险提示
```

按钮：

```text
AI 生成标题
AI 生成描述
AI 生成关键词
AI 生成属性
保存
确认草稿
```

## 16.7 成本测算页

输入：

```text
采购价
国内运费
包装费
贴单费
重量
国际物流单价
Ozon 佣金率
汇率
目标毛利率
```

输出：

```text
建议售价
预估利润
利润率
判断结果
```

## 16.8 图片管理页

功能：

```text
查看主图 / SKU 图 / 详情图
标记可用 / 需要重做 / 禁用
显示 MinIO 下载状态
显示是否含中文 / 水印
```

## 16.9 导出页

功能：

```text
导出 Ozon Excel
导出图片 ZIP
查看历史导出记录
下载文件
```

## 16.10 设置页

设置项：

```text
万邦 API
本地 AI API
MinIO
Ozon API
默认汇率
默认物流费用
默认 Ozon 佣金率
```

---

## 17. 配置文件设计

### 17.1 application-dev.yml

```yaml
server:
  port: 8081

spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ozon_workbench?useUnicode=true&characterEncoding=utf8mb4&serverTimezone=Asia/Shanghai
    username: root
    password: root
  data:
    redis:
      host: localhost
      port: 6379
      password: redis_password
  rabbitmq:
    host: localhost
    port: 5672
    username: ozon
    password: ozon_password
    virtual-host: /ozon

minio:
  endpoint: http://localhost:9000
  access-key: minioadmin
  secret-key: minio_password
  bucket: ozon-workbench

ai:
  base-url: http://localhost:11434/v1
  api-key: local-key
  model: qwen2.5:14b
  timeout-seconds: 120
```

### 17.2 application-prod.yml

```yaml
server:
  port: 8081

spring:
  datasource:
    url: jdbc:mysql://mysql:3306/ozon_workbench?useUnicode=true&characterEncoding=utf8mb4&serverTimezone=Asia/Shanghai
    username: ozon
    password: ${MYSQL_PASSWORD}
  data:
    redis:
      host: redis
      port: 6379
      password: ${REDIS_PASSWORD}
  rabbitmq:
    host: rabbitmq
    port: 5672
    username: ${RABBITMQ_USER}
    password: ${RABBITMQ_PASSWORD}
    virtual-host: /ozon
    listener:
      simple:
        acknowledge-mode: manual
        prefetch: 1
        concurrency: 1
        max-concurrency: 2

minio:
  endpoint: http://minio:9000
  access-key: ${MINIO_ROOT_USER}
  secret-key: ${MINIO_ROOT_PASSWORD}
  bucket: ozon-workbench
```

---

## 18. 开发里程碑

## 18.1 第 1 阶段：项目骨架

目标：系统能启动，前后端能联通。

任务：

```text
后端 Spring Boot 初始化
MySQL / Redis / RabbitMQ / MinIO Docker 初始化
统一返回结构
统一异常处理
Sa-Token 登录
Knife4j 接口文档
Vue 3 项目初始化
登录页
基础布局
```

验收标准：

```text
能登录
能访问首页
能调用后端接口
能打开接口文档
```

## 18.2 第 2 阶段：1688 采集

目标：输入 1688 链接，调用万邦 API，商品入库。

任务：

```text
万邦 API 配置
OneboundClient
source_product 表
source_sku 表
source_image 表
采集任务 MQ
商品详情页
原始 JSON 查看
```

验收标准：

```text
输入 1688 链接
点击采集
任务完成
商品、SKU、图片 URL 入库
前端能展示
```

## 18.3 第 3 阶段：图片下载与 MinIO

目标：商品图片可以下载并存入 MinIO。

任务：

```text
MinIO 配置
图片下载消费者
source_image 状态更新
前端图片预览
图片状态标记
```

验收标准：

```text
采集商品后自动下载图片
图片可在前端正常预览
```

## 18.4 第 4 阶段：AI 草稿生成

目标：生成 Ozon 俄文商品卡。

任务：

```text
AI 配置页
AI Client
Prompt 模板
ai_generation_record 表
product_draft 表
product_draft_attribute 表
草稿编辑页
```

验收标准：

```text
点击生成草稿
生成俄文标题、描述、关键词、属性建议
可人工修改保存
```

## 18.5 第 5 阶段：成本测算

目标：计算建议售价和利润。

任务：

```text
pricing_result 表
成本计算器
测算页面
默认参数设置
SKU 维度测算
```

验收标准：

```text
每个 SKU 可以计算建议售价
系统给出可做 / 谨慎 / 不建议
```

## 18.6 第 6 阶段：导出

目标：导出 Ozon 上架资料。

任务：

```text
EasyExcel 导出
export_record 表
Excel 上传 MinIO
图片 ZIP 导出
导出页面
```

验收标准：

```text
确认后的草稿可以导出 Excel
图片可以打包下载
```

---

## 19. 第一版最小可用验收标准

第一版完成后，必须能跑通：

```text
1. 登录系统
2. 配置万邦 API
3. 配置本地 AI API
4. 输入 1688 商品链接
5. 点击采集
6. 查看商品、SKU、图片
7. 下载图片到 MinIO
8. 点击生成 Ozon 草稿
9. 人工修改俄文标题、描述、属性
10. 计算 SKU 利润和建议售价
11. 确认草稿
12. 导出 Excel 和图片包
```

能跑通以上 12 步，第一版就是成功的。

---

## 20. 后续扩展方向

### 20.1 Ozon API 接入

```text
上传图片
创建商品
更新价格
更新库存
查询审核状态
拉取销售数据
```

### 20.2 数据优化模块

```text
曝光
点击
加购
订单
转化率
利润
广告花费
```

规则：

```text
有曝光没点击：优化主图 / 标题 / 价格
有点击没加购：优化详情 / 价格 / 卖点
有加购没订单：优化优惠、物流、价格
有订单但亏损：调价 / 换物流 / 换供应商
长期无曝光：换关键词 / 下架
```

### 20.3 图片 AI 模块

```text
中文图转俄文图
Ozon 3:4 主图生成
卖点图生成
图片 OCR
水印检测
违规词检测
```

### 20.4 多平台扩展

第二阶段之后可以扩展：

```text
拼多多采集
淘宝采集
Wildberries 草稿
TikTok Shop 草稿
```

但第一版只做：

```text
1688 → Ozon
```

---

## 21. 最终技术栈确认

第一版最终技术栈：

```text
后端：
Java 21
Spring Boot 3.x
Spring Web
Spring Validation
MyBatis-Plus
MySQL 8
Redis + Redisson
RabbitMQ
Sa-Token
Spring AI + WebClient
MinIO
EasyExcel
Hutool
MapStruct
Lombok
Knife4j / springdoc-openapi

前端：
Vue 3
Vite
TypeScript
Element Plus
Pinia
Vue Router
Axios

部署：
Docker Compose
Nginx
Windows Docker Desktop + WSL2
```

这个方案的特点：

1. 不过度设计。
2. 每个组件都有明确职责。
3. 适合一个人开发和维护。
4. 支持局域网 Windows Docker 部署。
5. 业务闭环清晰。
6. 后续可以自然扩展 Ozon API、AI 图片、销售数据分析。

---

## 22. 架构原则总结

1. 单体优先，模块化代码。
2. RabbitMQ 负责异步，不负责保存状态。
3. MySQL 保存所有业务状态。
4. AI 结果必须先进入草稿，人工确认后才能正式使用。
5. 1688 原始数据必须完整保存 raw_json，方便重新解析。
6. 图片必须进 MinIO，不直接散落在服务器目录。
7. 第一版以“可用”为目标，不做复杂权限、多租户和微服务。
8. 所有外部 API 调用必须记录日志，方便排查。
9. 所有耗时操作都走任务表 + MQ。
10. 前端所有关键步骤都要有人工点击和确认。

