package com.dajiaoxing.ozonworkbench.modules.image.vo;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 图片生成结果记录视图对象。
 */
@Data
public class ImageGenerationResultVo {

    /**
     * 主键。
     */
    private Long id;

    /**
     * 任务主键。
     */
    private Long jobId;

    /**
     * 商品主键。
     */
    private Long productId;

    /**
     * 工作台主键。
     */
    private Long workspaceId;

    /**
     * 商品图片槽位主键。
     */
    private Long productImageSlotId;

    /**
     * 原始结果图地址。
     */
    private String resultImageUrl;

    /**
     * 存储后的结果图地址。
     */
    private String resultStorageUrl;

    /**
     * 加水印后的图片地址。
     */
    private String watermarkedImageUrl;

    /**
     * 修订后的提示词。
     */
    private String revisedPrompt;

    /**
     * 候选序号。
     */
    private Integer candidateNo;

    /**
     * 是否选中。
     */
    private Integer isSelected;

    /**
     * 图片宽度。
     */
    private Integer width;

    /**
     * 图片高度。
     */
    private Integer height;

    /**
     * 文件大小。
     */
    private Long fileSize;

    /**
     * 创建时间。
     */
    private LocalDateTime createdAt;
}
