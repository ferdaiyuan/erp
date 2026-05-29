package com.dajiaoxing.ozonworkbench.modules.product.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 商品列表分页查询参数。
 */
@Data
public class ProductListQuery {

    /**
     * 当前页码。
     */
    @Min(1)
    private long pageNo = 1;

    /**
     * 每页条数。
     */
    @Min(1)
    @Max(100)
    private long pageSize = 20;

    /**
     * 搜索关键字。
     */
    private String keyword;

    /**
     * 采集状态
     */
    private String collectStatus;

    /**
     * 质量状态
     */
    private String qualityStatus;

    /**
     * 来源平台
     */
    private String sourcePlatform;
}
