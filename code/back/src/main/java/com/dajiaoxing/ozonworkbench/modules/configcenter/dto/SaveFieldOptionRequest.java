package com.dajiaoxing.ozonworkbench.modules.configcenter.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 保存字段标准选项请求对象。
 */
@Data
public class SaveFieldOptionRequest {

    /**
     * 字段定义主键。
     */
    @NotNull(message = "字段定义主键不能为空")
    private Long fieldDefinitionId;

    /**
     * 选项编码。
     */
    @NotBlank(message = "选项编码不能为空")
    private String optionCode;

    /**
     * 选项名称。
     */
    @NotBlank(message = "选项名称不能为空")
    private String optionName;

    /**
     * 英文选项名称。
     */
    private String optionNameEn;

    /**
     * 俄文选项名称。
     */
    private String optionNameRu;

    /**
     * 排序值。
     */
    private Integer sortOrder;

    /**
     * 是否启用。
     */
    private Integer isEnabled;

    /**
     * 是否推荐用于标题。
     */
    private Integer isRecommendedForTitle;

    /**
     * 是否推荐用于图片提示词。
     */
    private Integer isRecommendedForImage;

    /**
     * 备注。
     */
    private String remark;
}
