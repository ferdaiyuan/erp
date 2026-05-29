# 1688 Collector Backend

本地后端 API，用于接收 Chrome 插件采集到的 1688 商品数据并持久化到 PostgreSQL。

## Docker 启动

在项目根目录运行：

```bash
docker compose up -d
```

这会同时启动 PostgreSQL 和后台 API。

PostgreSQL 连接信息：

```text
Host: localhost
Port: 54328
Database: 1688_collector
User: 1688_user
Password: 1688_password
```

## 本机开发启动

```bash
docker compose up -d postgres
cd 1688-collector-backend
cp .env.example .env
npm install
npm run dev
```

健康检查：

```bash
curl http://localhost:3008/health
```

后台页面：

```text
http://localhost:3008
```

页面会展示已保存商品的基础信息、图片、SKU、商品属性和原始采集 JSON。

## AI Provider

文本生成仍使用本地 OpenAI 兼容接口：

```text
CHATGPT2API_BASE_URL=http://localhost:8000/v1
CHATGPT2API_KEY=chatgpt2api
CHATGPT2API_TEXT_MODEL=gpt-5-5
CHATGPT2API_IMAGE_MODEL=gpt-image-2
CHATGPT2API_TIMEOUT_MS=200000
```

商品事实卡、Ozon 标题和简介会调用：

```http
POST /v1/chat/completions
```

生图任务默认也使用本地 `chatgpt2api` 画图任务接口。前端仍只请求 `localhost:3008`，由后台提交和轮询图片任务。

执行生图任务时会调用：

```http
POST /api/image-tasks/edits
GET /api/image-tasks?ids=<client_task_id>
```

提交任务请求为 JSON，字段包括：

```text
client_task_id=<任务 ID>
prompt=<最终提示词>
model=gpt-image-2
n=1
image_url=<参考图 URL>
```

如果本地 `localhost:8000` 没启动，任务会进入失败状态并记录错误信息。

## 百度标题翻译

工作台打开商品后，会通过后端代理调用百度翻译，把 1688 中文标题翻译为俄语并保存到数据库：

```text
BAIDU_TRANSLATE_APP_ID=
BAIDU_TRANSLATE_SECRET=
BAIDU_TRANSLATE_TIMEOUT_MS=15000
```

如果后台 API 运行在 Docker 容器中，请在项目根目录 `.env` 或 shell 环境中配置上述变量后再 `docker compose up -d --build`。前端页面不会保存或暴露百度密钥。

## API

### 保存或更新 1688 商品

```http
POST /api/products/import/1688
Content-Type: application/json
```

请求体直接使用插件采集出的 `CollectedProduct` JSON。

### 商品列表

```http
GET /api/products?limit=30&offset=0
```

### 商品详情

```http
GET /api/products/:id
```

## 数据表

- `products`
- `product_images`
- `product_skus`
- `product_attributes`
- `prompt_templates`
- `ozon_categories`
- `product_workspaces`
- `product_image_selections`
- `image_generation_tasks`
