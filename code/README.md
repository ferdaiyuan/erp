# Ozon AI 选品上架工作台

这是一个面向 Ozon 跨境电商运营的“人机协同工作台”项目骨架。  
项目目标不是做传统 ERP，也不是简单铺货工具，而是围绕以下闭环建设：

```text
1688 商品链接
-> 商品采集
-> SKU / 图片 / 属性解析
-> 商品事实确认
-> AI 生成 Ozon 标题 / 描述 / 属性草稿
-> 图片与素材管理
-> 人工审核
-> 导出 Ozon 上架资料
```

当前仓库里的 `code/` 已完成第一版全栈项目骨架和 Docker 部署骨架，方便后续继续开发。

## 目录结构

```text
code/
├── front/                    Vue 3 + Vite + TypeScript 前端
├── back/                     Spring Boot 3 + Java 21 后端
├── documents/                技术文档、初始化文档
├── sql/                      MySQL 初始化脚本
├── docker-compose.yml        Docker 编排
├── .env.example              Docker 环境变量模板
└── README.md                 当前说明
```

更细一点：

```text
front/
├── src/
│   ├── api/                  前端 HTTP 封装
│   ├── router/               路由
│   ├── styles/               样式
│   └── views/                页面
├── Dockerfile
└── nginx.conf

back/
├── src/main/java/com/dajiaoxing/ozonworkbench
│   ├── common/               通用返回结构等
│   ├── config/               配置
│   ├── health/               健康检查
│   ├── source/               采集模块预留
│   ├── product/              商品模块预留
│   ├── ozon/                 Ozon 模块预留
│   ├── task/                 任务模块预留
│   ├── file/                 文件模块预留
│   └── ai/                   AI 模块预留
├── src/main/resources/
│   ├── application.yml
│   ├── application-dev.yml
│   └── application-prod.yml
├── Dockerfile
└── pom.xml
```

## 技术栈

### 前端

- `Vue 3`
- `Vite`
- `TypeScript`
- `Element Plus`
- `Vue Router`
- `Axios`

### 后端

- `Java 21`
- `Spring Boot 3`
- `Spring Web`
- `Spring Validation`
- `MyBatis-Plus`
- `MySQL 8`
- `Redis`
- `RabbitMQ`
- `MinIO`
- `Sa-Token`
- `EasyExcel`

### 部署

- `Docker`
- `Docker Compose`
- `Nginx`

## 当前已完成内容

- 前端基础工程初始化
- 后端基础工程初始化
- 健康检查接口 `/api/health`
- MySQL 初始化 SQL 骨架
- Docker Compose 骨架
- 前端容器化构建与 Nginx 部署
- 后端多阶段 Docker 构建
- `prod` / `dev` 环境配置拆分
- 技术文档归档

## Docker 部署说明

整个项目设计为可以直接跑在 Docker 中。当前编排包含：

- `mysql`
- `redis`
- `rabbitmq`
- `minio`
- `back`
- `front`

### 1. 准备环境变量

在 `code/` 目录下复制环境变量模板：

```bash
cd code
cp .env.example .env
```

然后按实际情况修改 `.env`。

重点字段：

- `MYSQL_ROOT_PASSWORD`
- `MYSQL_DATABASE`
- `MYSQL_USER`
- `MYSQL_PASSWORD`
- `REDIS_PASSWORD`
- `RABBITMQ_USER`
- `RABBITMQ_PASSWORD`
- `RABBITMQ_VHOST`
- `MINIO_ROOT_USER`
- `MINIO_ROOT_PASSWORD`
- `MINIO_BUCKET`
- `AI_BASE_URL`
- `AI_API_KEY`
- `VITE_API_BASE_URL`

### 2. 启动全部服务

```bash
cd code
docker compose up -d --build
```

### 3. 查看容器状态

```bash
docker compose ps
```

### 4. 查看日志

查看全部日志：

```bash
docker compose logs -f
```

查看后端日志：

```bash
docker compose logs -f back
```

查看前端日志：

```bash
docker compose logs -f front
```

### 5. 停止服务

```bash
docker compose down
```

如果需要同时删除卷：

```bash
docker compose down -v
```

注意：`down -v` 会删除 MySQL / Redis / RabbitMQ / MinIO 的数据卷，谨慎使用。

## 默认访问地址

启动成功后，默认访问地址如下：

- 前端：`http://localhost:8080`
- 后端健康检查：`http://localhost:8081/api/health`
- RabbitMQ 控制台：`http://localhost:15672`
- MinIO API：`http://localhost:9000`
- MinIO 控制台：`http://localhost:9001`

如果你部署在局域网机器上，把 `localhost` 换成服务器 IP 即可。

## Java 和 Maven 是否必须安装在本机

不必须。

当前后端 Docker 构建已经采用了多阶段构建：

1. 构建阶段：`maven:3.9.9-eclipse-temurin-21`
2. 运行阶段：`eclipse-temurin:21-jre`

这意味着：

- Maven 可以完全在 Docker 中运行
- Java 21 运行环境也可以完全在 Docker 中运行

也就是说，这个项目后端可以不依赖你本机安装 Maven 和 Java。

## IDEA 如何配合 Docker 使用

最推荐的开发方式是：

1. 本机安装 IDEA
2. 本机可选安装 `JDK 21`
3. 用 IDEA 写代码、跳转、调试结构
4. 用 Docker 负责真正的编译、构建、运行

这样体验最好。

如果你不想在本机安装 Maven：

- 可以让 Maven 只存在于 Docker 构建流程里
- 或者后续再补一个专门的 `back-dev` 开发容器

## 后端启动方式

### 方式一：纯 Docker 运行

推荐使用：

```bash
cd code
docker compose up -d --build
```

### 方式二：本机直接启动后端

如果你本机有 Java / Maven，也可以：

```bash
cd code/back
mvn spring-boot:run
```

对应环境配置使用：

- `application-dev.yml`

## 前端启动方式

### 方式一：纯 Docker 运行

由 `docker compose` 统一启动。

### 方式二：本机开发模式

如果你本机装了 Node.js：

```bash
cd code/front
npm install
npm run dev
```

默认开发地址：

```text
http://localhost:5173
```

## 数据库初始化

当前初始化脚本：

- [001_workbench_schema_v1.sql](/Users/yuanli/Documents/code/1688/code/sql/001_workbench_schema_v1.sql)

已包含第一阶段核心表结构，覆盖：

- 商品采集域
- 运营工作台域
- 配置中心域
- 类目规则域
- 图片生产域

说明：

- 脚本会在 MySQL 第一次初始化容器时自动执行
- 如果数据库卷已存在，后续修改 SQL 不会自动重复执行
- 新增结构变更应继续按 `002_xxx.sql`、`003_xxx.sql` 递增

## 当前后端接口

当前仅有一个基础接口：

- `GET /api/health`

示例返回：

```json
{
  "success": true,
  "message": "ok",
  "data": {
    "service": "ozon-workbench-back",
    "time": "2026-05-24T23:00:00+08:00"
  }
}
```

## 文档说明

文档目录：

- [documents/README.md](/Users/yuanli/Documents/code/1688/code/documents/README.md)
- [ozon_ai_workbench_technical_design.md](/Users/yuanli/Documents/code/1688/code/documents/ozon_ai_workbench_technical_design.md)
- [project_initialization_guide.md](/Users/yuanli/Documents/code/1688/code/documents/project_initialization_guide.md)

## 下一步建议

建议按这个顺序继续推进：

1. 补充 `.env`
2. 第一次把 `docker compose up -d --build` 跑通
3. 完善后端配置类和数据库连接验证
4. 补商品采集、SKU、图片、事实卡模块
5. 补前端页面骨架和列表页
6. 再接 AI、MinIO、RabbitMQ 任务流

## 常见问题

### 1. `docker compose config` 有变量为空告警

原因：

- 还没有创建 `.env`
- 或者 `.env` 中缺少某些变量

处理：

```bash
cd code
cp .env.example .env
```

然后补齐配置。

### 2. 修改了 `sql/*.sql` 但数据库没变化

原因：

- MySQL 数据卷已经初始化过

处理：

- 新增迁移脚本
- 或删除卷后重建

### 3. 前端启动了但接口 404

检查：

- 后端容器是否正常
- `front/nginx.conf` 中 `/api` 代理是否正常
- 后端接口是否已经实现

### 4. 后端连不上 AI 接口

检查：

- `AI_BASE_URL`
- `AI_API_KEY`
- Docker 容器能否访问对应地址

如果 AI 服务跑在宿主机上，Mac 上通常可先尝试：

```text
http://host.docker.internal:8000/v1
```
