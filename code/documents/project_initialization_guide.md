# Ozon AI 选品上架工作台初始化文档

本文档用于第一次把 `code/` 这套全栈项目骨架在本机或局域网机器上跑起来。

目标是让你按顺序完成：

```text
准备环境
-> 配置 .env
-> 启动 Docker 组件
-> 验证前后端
-> 验证数据库与中间件
-> 进入后续开发
```

## 1. 初始化目标

完成初始化后，你应该能得到：

- MySQL 容器正常启动
- Redis 容器正常启动
- RabbitMQ 容器正常启动
- MinIO 容器正常启动
- Spring Boot 后端容器正常启动
- Vue 前端容器正常启动
- 浏览器能访问前端首页
- 浏览器或 curl 能访问后端健康检查接口

## 2. 前置条件

至少准备以下环境：

- `Docker Desktop` 或兼容的 Docker 环境
- `docker compose` 可用
- 稳定的网络环境

可选但推荐：

- `IntelliJ IDEA`
- `Node.js`
- `JDK 21`

说明：

- 后端构建和运行都已经放进 Docker，严格来说本机不需要 Maven 和 Java
- 前端如果只走 Docker，也不强制要求本机 Node.js

## 3. 初始化目录

当前项目目录为：

```text
/Users/yuanli/Documents/code/1688/code
```

初始化主要操作都在这个目录完成。

## 4. 第一次初始化步骤

### 4.1 创建环境变量文件

进入目录：

```bash
cd /Users/yuanli/Documents/code/1688/code
```

复制模板：

```bash
cp .env.example .env
```

### 4.2 修改 `.env`

至少先确认这些值：

```env
MYSQL_ROOT_PASSWORD=root_password
MYSQL_DATABASE=ozon_workbench
MYSQL_USER=ozon
MYSQL_PASSWORD=ozon_password

REDIS_PASSWORD=redis_password

RABBITMQ_USER=ozon
RABBITMQ_PASSWORD=ozon_password
RABBITMQ_VHOST=/ozon

MINIO_ROOT_USER=minioadmin
MINIO_ROOT_PASSWORD=minio_password
MINIO_BUCKET=ozon-workbench

AI_BASE_URL=http://host.docker.internal:8000/v1
AI_API_KEY=chatgpt2api

VITE_API_BASE_URL=/api
```

如果你的 AI 接口不在宿主机 `8000` 端口，要改成实际地址。

## 5. 启动 Docker 服务

执行：

```bash
docker compose up -d --build
```

第一次执行会做这些事：

1. 拉取基础镜像
2. 构建后端镜像
3. 构建前端镜像
4. 初始化 MySQL
5. 启动 Redis / RabbitMQ / MinIO
6. 启动后端
7. 启动前端

## 6. 启动后检查

### 6.1 看容器是否都起来了

```bash
docker compose ps
```

你应该至少能看到：

- `ozon-workbench-mysql`
- `ozon-workbench-redis`
- `ozon-workbench-rabbitmq`
- `ozon-workbench-minio`
- `ozon-workbench-back`
- `ozon-workbench-front`

### 6.2 检查后端健康接口

```bash
curl http://localhost:8081/api/health
```

成功时应该返回 `success: true`。

### 6.3 检查前端首页

浏览器打开：

```text
http://localhost:8080
```

### 6.4 检查 RabbitMQ 控制台

打开：

```text
http://localhost:15672
```

使用 `.env` 中的：

- `RABBITMQ_USER`
- `RABBITMQ_PASSWORD`

### 6.5 检查 MinIO 控制台

打开：

```text
http://localhost:9001
```

使用 `.env` 中的：

- `MINIO_ROOT_USER`
- `MINIO_ROOT_PASSWORD`

## 7. 初始化数据库说明

MySQL 第一次启动时，会自动执行：

- [001_workbench_schema_v1.sql](/Users/yuanli/Documents/code/1688/code/sql/001_workbench_schema_v1.sql)

这个机制依赖 `docker-compose.yml` 中的挂载：

```text
./sql -> /docker-entrypoint-initdb.d
```

注意：

- 只在数据库第一次初始化时执行
- 如果卷已经存在，后面不会自动重复执行

## 8. 常见初始化问题

### 8.1 `docker compose up` 时报环境变量为空

原因：

- `.env` 没创建
- `.env` 里字段缺失

处理：

先执行：

```bash
cp .env.example .env
```

再补齐变量。

### 8.2 后端起不来

先看日志：

```bash
docker compose logs -f back
```

优先检查：

- MySQL 是否健康
- 数据库用户名密码是否一致
- Redis 密码是否一致
- RabbitMQ vhost / 用户密码是否一致
- AI 地址是否可访问

### 8.3 前端能打开但接口请求失败

先看：

```bash
docker compose logs -f front
docker compose logs -f back
```

再检查：

- `front/nginx.conf` 的 `/api` 代理
- 后端接口是否存在
- 后端容器是否正常监听 `8081`

### 8.4 想重新初始化数据库

如果只是改表，不建议直接删卷。

推荐做法：

1. 新建迁移 SQL，例如 `002_xxx.sql`
2. 手动执行迁移

如果你只是开发环境想全部重来：

```bash
docker compose down -v
docker compose up -d --build
```

这会删除数据卷，请确认没有要保留的数据。

## 9. 开发建议

### 9.1 推荐开发模式

推荐组合：

- IDEA 写后端代码
- 可选用本机 JDK 21 让 IDEA 解析更稳定
- Docker 负责实际运行和部署

### 9.2 如果本机不装 Java / Maven

也可以。

当前 `back/Dockerfile` 已经包含：

- Maven 构建环境
- Java 21 运行环境

所以你可以只依赖 Docker 完成后端构建与运行。

### 9.3 前端开发模式

前端后续可以有两种方式：

1. 纯 Docker
2. 本机 `npm run dev` 开发，接口走本地或 Docker 后端

## 10. 初始化完成后的下一步

建议按这个顺序继续：

1. 补后端配置类
2. 补数据库连接验证与统一异常处理
3. 补 1688 / 万邦采集模块
4. 补商品 / SKU / 图片入库
5. 补前端商品列表页
6. 补 AI 标题与描述生成
7. 补 MinIO 文件上传下载
8. 补 RabbitMQ 异步任务流

## 11. 当前文档索引

- [README.md](/Users/yuanli/Documents/code/1688/code/README.md)
- [ozon_ai_workbench_technical_design.md](/Users/yuanli/Documents/code/1688/code/documents/ozon_ai_workbench_technical_design.md)
- [project_initialization_guide.md](/Users/yuanli/Documents/code/1688/code/documents/project_initialization_guide.md)
