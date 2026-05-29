package com.dajiaoxing.ozonworkbench.modules.configcenter.vo;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 提示词模板版本视图对象。
 */
@Data
public class PromptTemplateVersionVo {

    /**
     * 版本主键。
     */
    private Long id;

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

    /**
     * 创建时间。
     */
    private LocalDateTime createdAt;
}
