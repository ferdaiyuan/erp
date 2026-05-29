package com.dajiaoxing.ozonworkbench.modules.configcenter.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 保存 AI 模型请求对象。
 */
@Data
public class SaveAiModelRequest {

    /**
     * AI 服务商主键。
     */
    @NotNull(message = "AI 服务商主键不能为空")
    private Long providerId;

    /**
     * 模型编码。
     */
    @NotBlank(message = "模型编码不能为空")
    private String modelCode;

    /**
     * 模型名称。
     */
    @NotBlank(message = "模型名称不能为空")
    private String modelName;

    /**
     * 模型能力类型。
     */
    @NotBlank(message = "模型能力类型不能为空")
    private String capabilityType;

    /**
     * 输入模式。
     */
    private String inputMode;

    /**
     * 输出模式。
     */
    private String outputMode;

    /**
     * 是否启用。
     */
    private Integer isEnabled;

    /**
     * 排序值。
     */
    private Integer sortOrder;

    /**
     * 备注。
     */
    private String remark;
}
