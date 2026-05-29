package com.dajiaoxing.ozonworkbench.modules.category.vo;

import lombok.Data;

/**
 * 类目规则视图对象。
 */
@Data
public class CategoryRuleVo {

    /**
     * 主键
     */
    private Long id;

    /**
     * 规则类型
     */
    private String ruleType;

    /**
     * 规则标题
     */
    private String ruleTitle;

    /**
     * 规则内容
     */
    private String ruleContent;

    /**
     * 排序值
     */
    private Integer sortOrder;

    /**
     * 是否启用
     */
    private Integer isEnabled;
}
