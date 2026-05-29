package com.dajiaoxing.ozonworkbench.modules.workspace.vo;

import lombok.Data;

/**
 * 商品事实字段标准选项视图对象。
 */
@Data
public class FieldOptionVo {

    /**
     * 主键
     */
    private Long id;

    /**
     * 选项编码
     */
    private String optionCode;

    /**
     * 选项名称
     */
    private String optionName;

    /**
     * 英文选项名称
     */
    private String optionNameEn;

    /**
     * 俄文选项名称
     */
    private String optionNameRu;

    /**
     * 排序值
     */
    private Integer sortOrder;

    /**
     * 是否启用
     */
    private Integer isEnabled;

    /**
     * 是否推荐用于标题生成。
     */
    private Integer isRecommendedForTitle;

    /**
     * 是否推荐用于图片生成。
     */
    private Integer isRecommendedForImage;
}
