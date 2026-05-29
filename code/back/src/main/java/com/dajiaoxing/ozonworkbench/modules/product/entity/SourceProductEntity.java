package com.dajiaoxing.ozonworkbench.modules.product.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dajiaoxing.ozonworkbench.common.entity.BaseLogicEntity;
import java.math.BigDecimal;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 来源商品主表实体。
 */
@Data
@Accessors(chain = true)
@TableName("source_products")
@EqualsAndHashCode(callSuper = true)
public class SourceProductEntity extends BaseLogicEntity {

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
     * 原始采集 JSON
     */
    private String rawJson;
}
