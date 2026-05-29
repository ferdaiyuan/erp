package com.dajiaoxing.ozonworkbench.modules.product.vo;

import java.math.BigDecimal;
import lombok.Data;

/**
 * 商品 SKU 视图对象。
 */
@Data
public class ProductSkuVo {

    /**
     * 主键
     */
    private Long id;

    /**
     * 商品主键
     */
    private Long productId;

    /**
     * 来源 SKU 编号
     */
    private String sourceSkuId;

    /**
     * SKU 名称
     */
    private String skuName;

    /**
     * SKU 属性 JSON
     */
    private String attributesJson;

    /**
     * 价格
     */
    private BigDecimal price;

    /**
     * 库存
     */
    private Integer stock;

    /**
     * 图片地址
     */
    private String imageUrl;

    /**
     * 重量（克）
     */
    private BigDecimal weightGram;

    /**
     * 长度（厘米）
     */
    private BigDecimal lengthCm;

    /**
     * 宽度（厘米）
     */
    private BigDecimal widthCm;

    /**
     * 高度（厘米）
     */
    private BigDecimal heightCm;

    /**
     * 体积（立方厘米）
     */
    private BigDecimal volumeCm3;
}
