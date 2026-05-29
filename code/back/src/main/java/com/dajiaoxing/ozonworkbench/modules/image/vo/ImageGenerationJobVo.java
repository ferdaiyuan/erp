package com.dajiaoxing.ozonworkbench.modules.image.vo;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 图片生成任务记录视图对象。
 */
@Data
public class ImageGenerationJobVo {

    /**
     * 主键。
     */
    private Long id;

    /**
     * 商品主键。
     */
    private Long productId;

    /**
     * 工作台主键。
     */
    private Long workspaceId;

    /**
     * 商品图位主键。
     */
    private Long productImageSlotId;

    /**
     * 生成模式。
     */
    private String generationMode;

    /**
     * AI 服务商主键。
     */
    private Long providerId;

    /**
     * AI 模型主键。
     */
    private Long modelId;

    /**
     * 提示词模板主键。
     */
    private Long promptTemplateId;

    /**
     * 实际使用的提示词。
     */
    private String promptText;

    /**
     * 任务状态。
     */
    private String status;

    /**
     * 错误信息。
     */
    private String errorMessage;

    /**
     * 开始时间。
     */
    private LocalDateTime startedAt;

    /**
     * 完成时间。
     */
    private LocalDateTime completedAt;

    /**
     * 创建时间。
     */
    private LocalDateTime createdAt;
}
