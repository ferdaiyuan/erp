package com.dajiaoxing.ozonworkbench.modules.configcenter.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 保存图位定义请求对象。
 */
@Data
public class SaveImageSlotDefinitionRequest {

    /**
     * 图片方案主键。
     */
    @NotNull(message = "图片方案主键不能为空")
    private Long schemeId;

    /**
     * 图位编码。
     */
    @NotBlank(message = "图位编码不能为空")
    private String slotCode;

    /**
     * 图位名称。
     */
    @NotBlank(message = "图位名称不能为空")
    private String slotName;

    /**
     * 图位说明。
     */
    private String slotDescription;

    /**
     * 排序值。
     */
    private Integer sortOrder;

    /**
     * 是否必填。
     */
    private Integer isRequired;

    /**
     * 是否允许文生图。
     */
    private Integer allowTextToImage;

    /**
     * 是否允许图生图。
     */
    private Integer allowImageToImage;

    /**
     * 是否允许多参考图。
     */
    private Integer allowMultiReference;

    /**
     * 默认提示词模板主键。
     */
    private Long defaultPromptTemplateId;

    /**
     * 默认模型主键。
     */
    private Long defaultModelId;

    /**
     * 默认图片比例。
     */
    private String defaultRatio;

    /**
     * 是否启用。
     */
    private Integer isEnabled;
}
