package com.dajiaoxing.ozonworkbench.modules.image.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dajiaoxing.ozonworkbench.common.entity.BaseLogicEntity;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 图片生成任务实体。
 */
@Data
@Accessors(chain = true)
@TableName("image_generation_jobs")
@EqualsAndHashCode(callSuper = true)
public class ImageGenerationJobEntity extends BaseLogicEntity {

    /**
     * 商品主键
     */
    private Long productId;

    /**
     * 工作台主键
     */
    private Long workspaceId;

    /**
     * 商品图片槽位主键
     */
    private Long productImageSlotId;

    /**
     * 生成模式，例如文生图或图生图。
     */
    private String generationMode;

    /**
     * AI 服务商主键
     */
    private Long providerId;

    /**
     * AI 模型主键
     */
    private Long modelId;

    /**
     * 提示词模板主键
     */
    private Long promptTemplateId;

    /**
     * 本次生成实际使用的提示词内容。
     */
    private String promptText;

    /**
     * 请求载荷 JSON
     */
    private String requestPayloadJson;

    /**
     * 任务状态，例如待执行、执行中、成功、失败。
     */
    private String status;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 任务开始执行时间。
     */
    private LocalDateTime startedAt;

    /**
     * 任务结束时间。
     */
    private LocalDateTime completedAt;
}
