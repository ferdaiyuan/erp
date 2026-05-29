package com.dajiaoxing.ozonworkbench.modules.image.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dajiaoxing.ozonworkbench.common.entity.BaseCreateLogicEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 图片生成结果实体。
 */
@Data
@Accessors(chain = true)
@TableName("image_generation_results")
@EqualsAndHashCode(callSuper = true)
public class ImageGenerationResultEntity extends BaseCreateLogicEntity {

    /**
     * 任务主键
     */
    private Long jobId;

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
     * 生成结果图片地址
     */
    private String resultImageUrl;

    /**
     * 生成结果存储地址
     */
    private String resultStorageUrl;

    /**
     * 加水印后的图片地址
     */
    private String watermarkedImageUrl;

    /**
     * 修订后的提示词
     */
    private String revisedPrompt;

    /**
     * 候选序号
     */
    private Integer candidateNo;

    /**
     * 是否选中
     */
    private Integer isSelected;

    /**
     * 宽度
     */
    private Integer width;

    /**
     * 高度
     */
    private Integer height;

    /**
     * 文件大小
     */
    private Long fileSize;
}
