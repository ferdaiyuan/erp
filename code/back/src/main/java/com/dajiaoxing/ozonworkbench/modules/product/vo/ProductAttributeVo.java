package com.dajiaoxing.ozonworkbench.modules.product.vo;

import lombok.Data;

/**
 * 商品属性视图对象。
 */
@Data
public class ProductAttributeVo {

    /**
     * 主键
     */
    private Long id;

    /**
     * 商品主键
     */
    private Long productId;

    /**
     * 属性名称
     */
    private String attrName;

    /**
     * 属性值
     */
    private String attrValue;

    /**
     * 属性分组
     */
    private String attrGroup;

    /**
     * 排序值
     */
    private Integer sortOrder;
}
