package com.dajiaoxing.ozonworkbench.modules.image.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 发起图片生成任务请求对象。
 */
@Data
public class CreateImageGenerationJobRequest {

    /**
     * 生成模式。
     * 例如：text_to_image、image_to_image。
     */
    @NotBlank(message = "生成模式不能为空")
    private String generationMode;

    /**
     * 本次生成使用的提示词正文。
     */
    @NotBlank(message = "提示词不能为空")
    private String promptText;

    /**
     * 本次生成使用的 AI 服务商主键。
     */
    private Long providerId;

    /**
     * 本次生成使用的 AI 模型主键。
     */
    private Long modelId;

    /**
     * 本次生成使用的提示词模板主键。
     */
    private Long promptTemplateId;

    /**
     * 发送给上游服务的原始请求参数 JSON。
     */
    private String requestPayloadJson;
}
