# Ozon Workbench Back

Spring Boot 3 后端骨架。

## 开发启动

```bash
cd code/back
mvn spring-boot:run
```

健康检查：

```bash
curl http://localhost:8081/api/health
```

## 模块规划

- `source`：1688 / 万邦采集与原始数据解析
- `product`：商品、SKU、属性、商品事实
- `ozon`：Ozon 标题、描述、属性、Excel 导出
- `task`：异步任务、任务状态与重试
- `file`：MinIO 图片、Excel、图片包管理
- `ai`：本地 OpenAI-compatible API 调用

