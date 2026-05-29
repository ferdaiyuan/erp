package com.dajiaoxing.ozonworkbench.modules.configcenter.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dajiaoxing.ozonworkbench.common.entity.BaseCreateLogicEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 提示词模板版本实体。
 */
@Data
@Accessors(chain = true)
@TableName("prompt_template_versions")
@EqualsAndHashCode(callSuper = true)
public class PromptTemplateVersionEntity extends BaseCreateLogicEntity {

    /**
     * 模板主键。
     */
    private Long templateId;

    /**
     * 版本号。
     */
    private Integer versionNo;

    /**
     * 模板正文。
     */
    private String contentText;

    /**
     * 模板变量定义 JSON。
     */
    private String variablesJson;

    /**
     * 默认模型主键。
     */
    private Long defaultModelId;

    /**
     * 是否为当前版本。
     */
    private Integer isCurrent;
}
