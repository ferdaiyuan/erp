package com.dajiaoxing.ozonworkbench.modules.category.controller;

import com.dajiaoxing.ozonworkbench.common.result.ApiResult;
import com.dajiaoxing.ozonworkbench.modules.category.dto.CategoryQuery;
import com.dajiaoxing.ozonworkbench.modules.category.service.OzonCategoryQueryService;
import com.dajiaoxing.ozonworkbench.modules.category.vo.OzonCategoryDetailVo;
import com.dajiaoxing.ozonworkbench.modules.category.vo.OzonCategoryListItemVo;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Ozon 类目查询控制器。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ozon/categories")
public class OzonCategoryController {

    /**
     * Ozon 类目查询服务。
     */
    private final OzonCategoryQueryService ozonCategoryQueryService;

    /**
     * 查询 Ozon 类目列表。
     *
     * @param query 类目查询条件
     * @return 类目列表
     */
    @GetMapping
    public ApiResult<List<OzonCategoryListItemVo>> listCategories(CategoryQuery query) {
        return ApiResult.ok(ozonCategoryQueryService.listCategories(query));
    }

    /**
     * 查询 Ozon 类目详情。
     *
     * @param categoryId 类目主键
     * @return 类目详情
     */
    @GetMapping("/{categoryId}")
    public ApiResult<OzonCategoryDetailVo> getCategoryDetail(@PathVariable Long categoryId) {
        return ApiResult.ok(ozonCategoryQueryService.getCategoryDetail(categoryId));
    }
}
