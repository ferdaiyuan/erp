package com.dajiaoxing.ozonworkbench.modules.image.vo;

import java.util.List;
import lombok.Data;

/**
 * 商品图位详情视图对象。
 */
@Data
public class ProductImageSlotDetailVo {

    /**
     * 主键。
     */
    private Long id;

    /**
     * 商品主键。
     */
    private Long productId;

    /**
     * 工作台主键。
     */
    private Long workspaceId;

    /**
     * 图片方案主键。
     */
    private Long schemeId;

    /**
     * 图位定义主键。
     */
    private Long slotDefinitionId;

    /**
     * 图位编码。
     */
    private String slotCode;

    /**
     * 图位名称。
     */
    private String slotName;

    /**
     * 图位说明。
     */
    private String slotDescription;

    /**
     * 图位排序值。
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
     * 自定义提示词。
     */
    private String customPromptText;

    /**
     * 最终选中的结果图主键。
     */
    private Long finalSelectedResultId;

    /**
     * 图位状态。
     */
    private String slotStatus;

    /**
     * 参考图列表。
     */
    private List<ProductImageSlotReferenceVo> references;

    /**
     * 结果图列表。
     */
    private List<ImageGenerationResultVo> results;
}
