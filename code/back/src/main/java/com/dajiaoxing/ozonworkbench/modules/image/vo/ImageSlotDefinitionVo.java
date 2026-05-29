package com.dajiaoxing.ozonworkbench.modules.image.vo;

import lombok.Data;

/**
 * 图片图位定义视图对象。
 */
@Data
public class ImageSlotDefinitionVo {

    /**
     * 主键
     */
    private Long id;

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
