package com.dajiaoxing.ozonworkbench.modules.image.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dajiaoxing.ozonworkbench.common.entity.BaseLogicEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 图位定义实体。
 */
@Data
@Accessors(chain = true)
@TableName("image_slot_definitions")
@EqualsAndHashCode(callSuper = true)
public class ImageSlotDefinitionEntity extends BaseLogicEntity {

    /**
     * 方案主键
     */
    private Long schemeId;

    /**
     * 图片槽位编码
     */
    private String slotCode;

    /**
     * 图片槽位名称
     */
    private String slotName;

    /**
     * 图片槽位说明
     */
    private String slotDescription;

    /**
     * 排序值
     */
    private Integer sortOrder;

    /**
     * 是否必填
     */
    private Integer isRequired;

    /**
     * 是否允许文生图
     */
    private Integer allowTextToImage;

    /**
     * 是否允许图生图
     */
    private Integer allowImageToImage;

    /**
     * 是否允许多参考图
     */
    private Integer allowMultiReference;

    /**
     * 默认提示词模板主键
     */
    private Long defaultPromptTemplateId;

    /**
     * 默认模型主键
     */
    private Long defaultModelId;

    /**
     * 默认图片比例
     */
    private String defaultRatio;

    /**
     * 是否启用
     */
    private Integer isEnabled;
}
