package com.dajiaoxing.ozonworkbench.modules.workspace.dto;

import lombok.Data;

import java.util.Map;

/**
 * AI 生成文案候选请求对象。
 */
@Data
public class GenerateContentCandidateRequest {

    /**
     * 语言编码。
     */
    private String languageCode;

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

    /**
     * 补充要求。
     */
    private String extraInstruction;

    /**
     * 动态变量。
     */
    private Map<String, String> dynamicVariables;
}
