package com.dajiaoxing.ozonworkbench.modules.category.dto;

import lombok.Data;

/**
 * Ozon 类目列表查询参数。
 */
@Data
public class CategoryQuery {

    /**
     * 搜索关键字。
     */
    private String keyword;

    /**
     * 平台编码
     */
    private String platformCode;

    /**
     * 是否仅查询启用的类目。
     */
    private Integer enabledOnly;
}
