# 1688 商品采集导入接口 - JSON 负载契约

本文档用于明确定义从前端插件（或其他采集源）向后端 `POST /api/products/import/1688` 接口推送数据时，所需遵循的 JSON 数据结构和字段规范。

## 一、基本原则

1.  **字段冗余**: 为了兼容不同版本的采集插件，后端在解析字段时会尝试多个备选名称（例如 `offerId` 和 `sourceProductId`）。但新版的插件应优先使用本文档中定义的**首选字段名**。
2.  **空值处理**: 后端会对 `null`、空字符串和缺失的字段做健壮性处理。但除非字段被标记为“可选”，否则插件应尽量提供完整数据。
3.  **数据类型**: JSON 中的所有数值类型（价格、数量、尺寸等）应统一使用**字符串**格式，由后端负责解析为 `BigDecimal` 或 `Integer`，以避免精度问题。

---

## 二、JSON 结构总览

```json
{
  "source": "1688",
  "sourceUrl": "https://detail.1688.com/offer/751515286283.html",
  "offerId": "751515286283",
  "title": "商品中文标题",
  "price": {
    "min": "10.50",
    "max": "25.00",
    "displayPrice": "¥10.50 - ¥25.00",
    "currency": "CNY"
  },
  "shop": {
    "name": "店铺名称",
    "loginId": "店铺登录ID",
    "companyName": "公司名称",
    "location": "店铺所在地",
    "years": "店铺年限"
  },
  "trade": {
    "minOrderQuantity": "2",
    "soldCountText": "销量文本",
    "repurchaseRateText": "复购率文本"
  },
  "images": {
    "main": ["https://.../main1.jpg"],
    "detail": ["https://.../detail1.jpg"],
    "sku": ["https://.../sku1.jpg"]
  },
  "skus": [
    {
      "skuId": "平台SKU ID",
      "skuName": "SKU名称",
      "price": "10.50",
      "stock": "100",
      "imageUrl": "https://.../sku_image.jpg",
      "weightGram": "500.0",
      "lengthCm": "20.0",
      "widthCm": "15.0",
      "heightCm": "10.0",
      "attributes": {
        "颜色": "红色",
        "尺寸": "S"
      }
    }
  ],
  "attributes": {
    "品牌": "品牌名称",
    "材质": "棉"
  },
  "quality": {
    "warnings": [
      "可能包含违禁词",
      "图片质量较低"
    ]
  }
}
```

---

## 三、字段详解

### 3.1 根对象

| 字段名         | 类型   | 必填 | 描述                                                                    | 映射到数据库表字段                                     |
| :------------- | :----- | :--- | :---------------------------------------------------------------------- | :----------------------------------------------------- |
| `source`       | String | 否   | 来源平台，默认为 "1688"。                                                | `source_products.source_platform`                      |
| `sourceUrl`    | String | 是   | 商品的原始 URL。                                                        | `source_products.source_url`                           |
| `offerId`      | String | 是   | 1688 平台的商品 ID。这是识别商品的唯一关键。                             | `source_products.source_product_id`                    |
| `title`        | String | 是   | 商品中文标题。                                                          | `source_products.title_cn`                             |
| `price`        | Object | 是   | 价格对象，详见 `3.2`。                                                  | `source_products` 中的多个价格字段                     |
| `shop`         | Object | 是   | 店铺对象，详见 `3.3`。                                                  | `source_products` 中的多个店铺字段                     |
| `trade`        | Object | 是   | 交易信息对象，详见 `3.4`。                                              | `source_products` 中的多个交易字段                     |
| `images`       | Object | 是   | 图片对象，包含 `main`, `detail`, `sku` 等图片数组，详见 `3.5`。         | `product_images`                                       |
| `skus`         | Array  | 是   | SKU 对象数组，详见 `3.6`。                                              | `product_skus`                                         |
| `attributes`   | Object | 是   | 商品的 key-value 属性对象，详见 `3.7`。                                 | `product_attributes`                                   |
| `quality`      | Object | 否   | 数据质量对象，用于标记警告信息，详见 `3.8`。                              | `source_products.quality_status`                       |

### 3.2 价格对象 (`price`)

| 字段名         | 类型   | 必填 | 描述             |
| :------------- | :----- | :--- | :--------------- |
| `min`          | String | 否   | 区间最低价。     |
| `max`          | String | 否   | 区间最高价。     |
| `displayPrice` | String | 否   | 展示用的价格原文。 |
| `currency`     | String | 否   | 币种，默认为 "CNY"。 |

### 3.3 店铺对象 (`shop`)

| 字段名        | 类型   | 必填 | 描述           |
| :------------ | :----- | :--- | :------------- |
| `name`        | String | 否   | 店铺名称。     |
| `loginId`     | String | 否   | 店铺登录/旺旺 ID。 |
| `companyName` | String | 否   | 公司名称。     |
| `location`    | String | 否   | 店铺所在地。   |
| `years`       | String | 否   | 店铺年限文本。 |

### 3.4 交易信息对象 (`trade`)

| 字段名             | 类型   | 必填 | 描述         |
| :----------------- | :----- | :--- | :----------- |
| `minOrderQuantity` | String | 否   | 最小起订量。 |
| `soldCountText`    | String | 否   | 销量文本。   |
| `repurchaseRateText` | String | 否   | 复购率文本。 |

### 3.5 图片对象 (`images`)

这是一个对象，其 key 为图片类型 (`main`, `detail`, `sku` 等)，value 为一个字符串数组，数组的每一项都是一个完整的图片 URL。

```json
{
  "main": ["https://.../main1.jpg"],
  "detail": ["https://.../detail1.jpg", "https://.../detail2.jpg"]
}
```

### 3.6 SKU 对象 (`skus[]`)

| 字段名       | 类型   | 必填 | 描述                                       |
| :----------- | :----- | :--- | :----------------------------------------- |
| `skuId`      | String | 否   | 平台 SKU ID。                              |
| `skuName`    | String | 否   | SKU 名称，如“红色-S”。                      |
| `price`      | String | 否   | 当前 SKU 的价格。                          |
| `stock`      | String | 否   | 当前 SKU 的库存。                          |
| `imageUrl`   | String | 否   | 当前 SKU 对应的图片 URL。                  |
| `weightGram` | String | 否   | 重量（克）。                               |
| `lengthCm`   | String | 否   | 长度（厘米）。                             |
| `widthCm`    | String | 否   | 宽度（厘米）。                             |
| `heightCm`   | String | 否   | 高度（厘米）。                             |
| `attributes` | Object | 否   | SKU 的规格属性，例如 `{"颜色": "红色"}`。 |

### 3.7 属性对象 (`attributes`)

这是一个 key-value 对象，key 是属性名，value 是属性值。

```json
{
  "品牌": "品牌名称",
  "材质": "棉",
  "产地": "中国"
}
```

### 3.8 数据质量对象 (`quality`)

| 字段名     | 类型  | 必填 | 描述                                                         |
| :--------- | :---- | :--- | :----------------------------------------------------------- |
| `warnings` | Array | 否   | 一个字符串数组，包含数据质量警告。如果该数组非空，商品的 `quality_status` 会被标记为 "warn"。 |
