package com.dajiaoxing.ozonworkbench.modules.configcenter.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dajiaoxing.ozonworkbench.common.entity.BaseLogicEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 提示词模板主实体。
 */
@Data
@Accessors(chain = true)
@TableName("prompt_templates")
@EqualsAndHashCode(callSuper = true)
public class PromptTemplateEntity extends BaseLogicEntity {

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
}
