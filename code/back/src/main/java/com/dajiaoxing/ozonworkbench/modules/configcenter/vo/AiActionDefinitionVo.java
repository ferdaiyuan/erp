package com.dajiaoxing.ozonworkbench.modules.configcenter.vo;

import lombok.Data;

/**
 * AI 动作定义配置视图对象。
 */
@Data
public class AiActionDefinitionVo {

    /**
     * 主键。
     */
    private Long id;

    /**
     * 动作编码。
     */
    private String actionCode;

    /**
     * 动作名称。
     */
    private String actionName;

    /**
     * 作用对象类型。
     */
    private String targetObjectType;

    /**
     * 输入范围定义 JSON。
     */
    private String inputScopeJson;

    /**
     * 输出目标类型。
     */
    private String outputTargetType;

    /**
     * 默认提示词模板主键。
     */
    private Long defaultPromptTemplateId;

    /**
     * 默认模型主键。
     */
    private Long defaultModelId;

    /**
     * 是否允许多个候选结果。
     */
    private Integer allowMultiCandidate;

    /**
     * 是否要求人工确认。
     */
    private Integer requireManualConfirm;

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
