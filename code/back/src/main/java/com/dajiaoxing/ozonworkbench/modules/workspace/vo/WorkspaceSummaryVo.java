package com.dajiaoxing.ozonworkbench.modules.workspace.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 商品运营工作台摘要视图对象。
 */
@Data
public class WorkspaceSummaryVo {

    /**
     * 主键
     */
    private Long id;

    /**
     * 商品主键
     */
    private Long productId;

    /**
     * 当前选中的 SKU 主键
     */
    private Long selectedSkuId;

    /**
     * 当前选中的 Ozon 类目主键
     */
    private Long selectedOzonCategoryId;

    /**
     * 当前图片方案主键
     */
    private Long currentSchemeId;

    /**
     * 工作台状态
     */
    private String workspaceStatus;

    /**
     * 事实确认完成率
     */
    private BigDecimal factCompletionRate;

    /**
     * 标题状态
     */
    private String titleStatus;

    /**
     * 简介状态
     */
    private String descriptionStatus;

    /**
     * 图片状态
     */
    private String imageStatus;

    /**
     * 最近一次 AI 执行时间
     */
    private LocalDateTime lastAiRunAt;
}
