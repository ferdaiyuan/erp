package com.dajiaoxing.ozonworkbench.modules.workspace.vo;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * Ozon 简介候选视图对象。
 */
@Data
public class DescriptionCandidateVo {

    /**
     * 主键
     */
    private Long id;

    /**
     * 语言编码
     */
    private String languageCode;

    /**
     * 简介文本
     */
    private String descriptionText;

    /**
     * 简介译文
     */
    private String descriptionTextTranslated;

    /**
     * 候选序号
     */
    private Integer candidateNo;

    /**
     * 来源类型
     */
    private String sourceType;

    /**
     * 提示词模板主键
     */
    private Long promptTemplateId;

    /**
     * AI 服务商主键
     */
    private Long providerId;

    /**
     * AI 模型主键
     */
    private Long modelId;

    /**
     * 是否选中
     */
    private Integer isSelected;

    /**
     * 候选状态，例如草稿、已采用、已废弃。
     */
    private String status;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}
