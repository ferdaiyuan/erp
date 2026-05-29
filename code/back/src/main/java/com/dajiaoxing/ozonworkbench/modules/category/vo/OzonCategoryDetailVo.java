package com.dajiaoxing.ozonworkbench.modules.category.vo;

import java.util.List;
import lombok.Data;

/**
 * Ozon 类目详情视图对象。
 */
@Data
public class OzonCategoryDetailVo {

    /**
     * 主键
     */
    private Long id;

    /**
     * 类目编码
     */
    private String categoryCode;

    /**
     * 类目名称
     */
    private String categoryName;

    /**
     * 类目完整路径名称
     */
    private String fullPathName;

    /**
     * 平台编码
     */
    private String platformCode;

    /**
     * 是否启用
     */
    private Integer isEnabled;

    /**
     * 排序值
     */
    private Integer sortOrder;

    /**
     * 类目规则列表。
     */
    private List<CategoryRuleVo> rules;

    /**
     * 类目示例列表。
     */
    private List<CategoryExampleVo> examples;
}
