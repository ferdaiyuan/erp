package com.dajiaoxing.ozonworkbench.modules.product.vo;

import com.dajiaoxing.ozonworkbench.modules.workspace.vo.WorkspaceSummaryVo;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * 商品详情视图对象。
 */
@Data
public class ProductDetailVo {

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
     * 来源商品链接
     */
    private String sourceUrl;

    /**
     * 标准商品链接
     */
    private String canonicalUrl;

    /**
     * 中文商品标题
     */
    private String titleCn;

    /**
     * 店铺名称
     */
    private String shopName;

    /**
     * 店铺登录账号
     */
    private String shopLoginId;

    /**
     * 店铺公司名称
     */
    private String shopCompanyName;

    /**
     * 店铺所在地
     */
    private String shopLocation;

    /**
     * 店铺年限
     */
    private String shopYears;

    /**
     * 最低价格
     */
    private BigDecimal priceMin;

    /**
     * 最高价格
     */
    private BigDecimal priceMax;

    /**
     * 展示价格
     */
    private String displayPrice;

    /**
     * 币种
     */
    private String currency;

    /**
     * 最小起订量
     */
    private Integer minOrderQuantity;

    /**
     * 销量文案
     */
    private String soldCountText;

    /**
     * 复购率文案
     */
    private String repurchaseRateText;

    /**
     * 采集状态
     */
    private String collectStatus;

    /**
     * 质量状态
     */
    private String qualityStatus;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 商品关联的工作台摘要。
     */
    private WorkspaceSummaryVo workspace;

    /**
     * 商品 SKU 列表。
     */
    private List<ProductSkuVo> skus;

    /**
     * 商品图片列表。
     */
    private List<ProductImageVo> images;

    /**
     * 商品属性列表。
     */
    private List<ProductAttributeVo> attributes;
}
