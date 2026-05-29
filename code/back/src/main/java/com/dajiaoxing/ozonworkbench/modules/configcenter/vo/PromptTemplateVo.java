package com.dajiaoxing.ozonworkbench.modules.configcenter.vo;

import lombok.Data;

/**
 * 提示词模板主表视图对象。
 */
@Data
public class PromptTemplateVo {

    /**
     * 模板主键。
     */
    private Long id;

    /**
     * 模板编码。
     */
    private String templateCode;

    /**
     * 模板名称。
     */
    private String templateName;

    /**
     * 模板类型。
     */
    private String templateType;

    /**
     * 作用对象类型。
     */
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
     * 当前版本信息。
     */
    private PromptTemplateVersionVo currentVersion;
}
