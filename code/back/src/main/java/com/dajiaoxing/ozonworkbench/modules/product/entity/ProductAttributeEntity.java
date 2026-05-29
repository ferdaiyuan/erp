package com.dajiaoxing.ozonworkbench.modules.product.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dajiaoxing.ozonworkbench.common.entity.BaseCreateLogicEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 商品属性实体。
 */
@Data
@Accessors(chain = true)
@TableName("product_attributes")
@EqualsAndHashCode(callSuper = true)
public class ProductAttributeEntity extends BaseCreateLogicEntity {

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
