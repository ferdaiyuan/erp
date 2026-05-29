package com.dajiaoxing.ozonworkbench.modules.product.vo;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 商品采集入库结果。
 */
@Data
@Accessors(chain = true)
public class ProductImportResultVo {

    /**
     * 商品主键。
     */
    private Long productId;

    /**
     * 来源平台。
     */
    private String sourcePlatform;

    /**
     * 来源商品编号。
     */
    private String sourceProductId;

    /**
     * 本次写入的 SKU 数。
     */
    private Integer skuCount;

    /**
     * 本次写入的图片数。
     */
    private Integer imageCount;

    /**
     * 本次写入的属性数。
     */
    private Integer attributeCount;
}
