# 1688 商品采集助手

一个轻量 Manifest V3 Chrome/Atlas 插件，用来采集 1688 商品详情页的重要信息和图片。

## 功能

- 采集商品标题、链接、商品 ID、价格、店铺、销量、地点。
- 采集商品属性、规格信息。
- 读取页面真实 `window.context.result.data`，优先解析结构化模块。
- 解析 `productPackInfo` 中的 SKU、颜色、尺寸、重量、体积信息。
- 解析 `gallery` 中的主图和商品图。
- 解析 `description.fields.detailUrl` 并提取详情图。
- 采集主图、详情图、页面内可识别图片。
- 输出质量报告和解析警告。
- 在弹窗中预览采集结果。
- 复制 JSON 或导出 JSON 文件。
- 批量下载已识别的商品图片。
- 保存采集结果到本地后端数据库。

## 加载方式

1. 打开 Chrome 或 Atlas 的扩展管理页。
2. 开启开发者模式。
3. 点击“加载已解压的扩展程序”。
4. 选择这个文件夹：

   `/Users/yuanli/Documents/code/1688/1688-product-collector-extension`

## 使用方式

1. 打开一个 1688 商品详情页。
2. 点击插件图标。
3. 点击“采集当前页”。
4. 检查信息和图片。
5. 点击“复制 JSON”或“导出 JSON”。
6. 如果本地后端已启动，可以点击“保存数据库”。

## 保存到数据库

先在项目根目录启动 PostgreSQL：

```bash
docker compose up -d postgres
```

再启动后端：

```bash
cd /Users/yuanli/Documents/code/1688/1688-collector-backend
cp .env.example .env
npm install
npm run dev
```

插件保存接口会按以下顺序自动尝试后端地址：

```text
http://localhost:9081
http://127.0.0.1:9081
http://localhost:8081
http://127.0.0.1:8081
http://localhost:3008
http://127.0.0.1:3008
```

其中：

- `9081`：`code/back` 本机开发默认端口
- `8081`：`code/docker-compose.yml` 常见映射端口
- `3008`：历史 Node 版后端端口（兼容保留）

旧后端默认地址：

```text
http://localhost:3008
```

## 说明

1688 页面经常改版，插件会优先读取页面脚本中的结构化数据，再兜底扫描页面 DOM。不同商品页可能有字段缺失，后续可以根据真实页面样本继续补选择器。
