package com.dajiaoxing.ozonworkbench.modules.category.vo;

import lombok.Data;

/**
 * 类目示例视图对象。
 */
@Data
public class CategoryExampleVo {

    /**
     * 主键
     */
    private Long id;

    /**
     * 示例类型
     */
    private String exampleType;

    /**
     * 示例内容
     */
    private String contentText;

    /**
     * 排序值
     */
    private Integer sortOrder;

    /**
     * 是否启用
     */
    private Integer isEnabled;
}
