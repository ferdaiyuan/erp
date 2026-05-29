package com.dajiaoxing.ozonworkbench.modules.image.vo;

import java.util.List;
import lombok.Data;

/**
 * 图片生产方案视图对象。
 */
@Data
public class ImageSchemeVo {

    /**
     * 主键
     */
    private Long id;

    /**
     * 图片方案编码
     */
    private String schemeCode;

    /**
     * 图片方案名称
     */
    private String schemeName;

    /**
     * 平台编码
     */
    private String platformCode;

    /**
     * 描述
     */
    private String description;

    /**
     * 是否为默认方案
     */
    private Integer isDefault;

    /**
     * 是否启用
     */
    private Integer isEnabled;

    /**
     * 排序值
     */
    private Integer sortOrder;

    /**
     * 当前方案下的图位定义列表。
     */
    private List<ImageSlotDefinitionVo> slots;
}
