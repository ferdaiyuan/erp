package com.dajiaoxing.ozonworkbench.modules.configcenter.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 保存提示词模板请求对象。
 */
@Data
public class SavePromptTemplateRequest {

    /**
     * 模板编码。
     */
    @NotBlank(message = "模板编码不能为空")
    private String templateCode;

    /**
     * 模板名称。
     */
    @NotBlank(message = "模板名称不能为空")
    private String templateName;

    /**
     * 模板类型。
     */
    @NotBlank(message = "模板类型不能为空")
    private String templateType;

    /**
     * 作用对象类型。
     */
    @NotBlank(message = "作用对象类型不能为空")
    private String targetObjectType;

    /**
     * 模板说明。
     */
    private String description;

    /**
     * 是否启用。
     */
    private Integer isEnabled;

    /**
     * 模板正文。
     */
    @NotBlank(message = "模板正文不能为空")
    private String contentText;

    /**
     * 模板变量定义 JSON。
     */
    private String variablesJson;

    /**
     * 默认模型主键。
     */
    private Long defaultModelId;
}
