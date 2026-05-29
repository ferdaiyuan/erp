package com.dajiaoxing.ozonworkbench.modules.image.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dajiaoxing.ozonworkbench.common.entity.BaseLogicEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 商品图位实例实体。
 */
@Data
@Accessors(chain = true)
@TableName("product_image_slots")
@EqualsAndHashCode(callSuper = true)
public class ProductImageSlotEntity extends BaseLogicEntity {

    /**
     * 商品主键
     */
    private Long productId;

    /**
     * 工作台主键
     */
    private Long workspaceId;

    /**
     * 方案主键
     */
    private Long schemeId;

    /**
     * 图位定义主键
     */
    private Long slotDefinitionId;

    /**
     * 自定义提示词
     */
    private String customPromptText;

    /**
     * 最终选中的生成结果主键
     */
    private Long finalSelectedResultId;

    /**
     * 图位状态
     */
    private String slotStatus;
}
