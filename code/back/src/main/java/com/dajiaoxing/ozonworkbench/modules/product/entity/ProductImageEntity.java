package com.dajiaoxing.ozonworkbench.modules.product.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dajiaoxing.ozonworkbench.common.entity.BaseLogicEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 商品图片实体。
 */
@Data
@Accessors(chain = true)
@TableName("product_images")
@EqualsAndHashCode(callSuper = true)
public class ProductImageEntity extends BaseLogicEntity {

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

    /**
     * 原始扩展元数据 JSON
     */
    private String rawMetaJson;
}
