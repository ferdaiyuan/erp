package com.dajiaoxing.ozonworkbench.modules.image.vo;

import lombok.Data;

/**
 * 商品图位参考图片视图对象。
 */
@Data
public class ProductImageSlotReferenceVo {

    /**
     * 主键。
     */
    private Long id;

    /**
     * 商品图片槽位主键。
     */
    private Long productImageSlotId;

    /**
     * 商品图片主键。
     */
    private Long productImageId;

    /**
     * 参考图类型。
     */
    private String referenceType;

    /**
     * 排序值。
     */
    private Integer sortOrder;
}
