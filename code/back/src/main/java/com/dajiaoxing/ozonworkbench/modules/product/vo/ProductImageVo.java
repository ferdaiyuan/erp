package com.dajiaoxing.ozonworkbench.modules.product.vo;

import lombok.Data;

/**
 * 商品图片视图对象。
 */
@Data
public class ProductImageVo {

    /**
     * 主键
     */
    private Long id;

    /**
     * 商品主键
     */
    private Long productId;

    /**
     * 来源图片地址
     */
    private String sourceImageUrl;

    /**
     * 存储图片地址
     */
    private String storageUrl;

    /**
     * 图片类型
     */
    private String imageType;

    /**
     * 图片来源标签
     */
    private String sourceTag;

    /**
     * 宽度
     */
    private Integer width;

    /**
     * 高度
     */
    private Integer height;

    /**
     * 排序值
     */
    private Integer sortOrder;

    /**
     * 是否为有效图片
     */
    private Integer isValid;
}
