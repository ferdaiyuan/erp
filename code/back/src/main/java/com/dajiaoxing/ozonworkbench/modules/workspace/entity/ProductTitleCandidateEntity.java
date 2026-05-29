package com.dajiaoxing.ozonworkbench.modules.workspace.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dajiaoxing.ozonworkbench.common.entity.BaseLogicEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 商品标题候选实体。
 */
@Data
@Accessors(chain = true)
@TableName("product_title_candidates")
@EqualsAndHashCode(callSuper = true)
public class ProductTitleCandidateEntity extends BaseLogicEntity {

    /**
     * 商品主键
     */
    private Long productId;

    /**
     * 工作台主键
     */
    private Long workspaceId;

    /**
     * 语言编码
     */
    private String languageCode;

    /**
     * 标题文本
     */
    private String titleText;

    /**
     * 标题译文
     */
    private String titleTextTranslated;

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
}
