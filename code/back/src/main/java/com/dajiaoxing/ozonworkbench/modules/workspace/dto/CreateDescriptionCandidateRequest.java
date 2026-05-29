package com.dajiaoxing.ozonworkbench.modules.workspace.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 新增简介候选请求对象。
 */
@Data
public class CreateDescriptionCandidateRequest {

    /**
     * 简介内容。
     */
    @NotBlank(message = "简介内容不能为空")
    private String descriptionText;

    /**
     * 简介中文译文。
     */
    private String descriptionTextTranslated;

    /**
     * 语言编码。
     */
    private String languageCode;

    /**
     * 来源类型。
     */
    private String sourceType;

    /**
     * 提示词模板主键。
     */
    private Long promptTemplateId;

    /**
     * AI 服务商主键。
     */
    private Long providerId;

    /**
     * AI 模型主键。
     */
    private Long modelId;
}
