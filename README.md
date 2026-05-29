# 1688 Collector Workspace

这个工作区包含三个部分：

- `1688-product-collector-extension`：Chrome/Atlas 插件，采集 1688 商品详情页数据。
- `1688-collector-backend`：本地后端 API，把采集结果保存到 PostgreSQL。
- `docker-compose.yml`：本地 PostgreSQL 数据库和后台 API。

## Docker 启动

```bash
docker compose up -d
```

这会同时启动：

- PostgreSQL：`localhost:54328`
- 后台 API：`http://localhost:3008`

Docker 后台 API 访问你 Mac 上的 `chatgpt2api` 时使用：

```text
http://host.docker.internal:8000/v1
```

## 本机开发启动

```bash
docker compose up -d postgres
cd 1688-collector-backend
cp .env.example .env
npm install
npm run dev
```

本机开发时后台 API 仍然是：

```text
http://localhost:3008
```

打开这个地址就是本地商品库后台，可以查看插件保存进 PostgreSQL 的商品数据。

## 插件保存流程

1. 加载 `1688-product-collector-extension`。
2. 打开 1688 商品详情页。
3. 点击“采集当前页”。
4. 点击“保存数据库”。

## API

- `GET /health`
- `POST /api/products/import/1688`
- `GET /api/products`
- `GET /api/products/:id`
