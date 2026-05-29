package com.dajiaoxing.ozonworkbench.modules.workspace.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 新增标题候选请求对象。
 */
@Data
public class CreateTitleCandidateRequest {

    /**
     * 标题内容。
     */
    @NotBlank(message = "标题内容不能为空")
    private String titleText;

    /**
     * 标题中文译文。
     */
    private String titleTextTranslated;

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
