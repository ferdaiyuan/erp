package com.dajiaoxing.ozonworkbench.modules.configcenter.vo;

import lombok.Data;

/**
 * 字段标准选项简要视图对象。
 */
@Data
public class FieldOptionSimpleVo {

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
}
