package com.dajiaoxing.ozonworkbench.modules.product.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 商品列表项视图对象。
 */
@Data
public class ProductListItemVo {

    /**
     * 主键
     */
    private Long id;

    /**
     * 来源平台
     */
    private String sourcePlatform;

    /**
     * 来源商品编号
     */
    private String sourceProductId;

    /**
     * 中文商品标题
     */
    private String titleCn;

    /**
     * 展示价格
     */
    private String displayPrice;

    /**
     * 最低价格
     */
    private BigDecimal priceMin;

    /**
     * 最高价格
     */
    private BigDecimal priceMax;

    /**
     * 币种
     */
    private String currency;

    /**
     * 店铺名称
     */
    private String shopName;

    /**
     * 采集状态
     */
    private String collectStatus;

    /**
     * 质量状态
     */
    private String qualityStatus;

    /**
     * SKU 数量。
     */
    private Integer skuCount;

    /**
     * 图片数量。
     */
    private Integer imageCount;

    /**
     * 属性数量。
     */
    private Integer attributeCount;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
