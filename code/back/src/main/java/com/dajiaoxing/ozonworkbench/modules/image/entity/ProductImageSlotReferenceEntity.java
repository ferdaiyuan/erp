package com.dajiaoxing.ozonworkbench.modules.image.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dajiaoxing.ozonworkbench.common.entity.BaseCreateLogicEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 商品图位参考图实体。
 */
@Data
@Accessors(chain = true)
@TableName("product_image_slot_references")
@EqualsAndHashCode(callSuper = true)
public class ProductImageSlotReferenceEntity extends BaseCreateLogicEntity {

    /**
     * 商品图片槽位主键
     */
    private Long productImageSlotId;

    /**
     * 商品图片主键
     */
    private Long productImageId;

    /**
     * 参考图类型
     */
    private String referenceType;

    /**
     * 排序值
     */
    private Integer sortOrder;
}
