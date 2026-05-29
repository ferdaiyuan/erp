package com.dajiaoxing.ozonworkbench.modules.category.vo;

import lombok.Data;

/**
 * Ozon 类目列表项视图对象。
 */
@Data
public class OzonCategoryListItemVo {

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
}
