package com.dajiaoxing.ozonworkbench.modules.product.controller;

import com.dajiaoxing.ozonworkbench.common.result.ApiResult;
import com.dajiaoxing.ozonworkbench.common.result.PageResult;
import com.dajiaoxing.ozonworkbench.modules.product.dto.ProductListQuery;
import com.dajiaoxing.ozonworkbench.modules.product.service.ProductImportService;
import com.dajiaoxing.ozonworkbench.modules.product.service.ProductQueryService;
import com.dajiaoxing.ozonworkbench.modules.product.vo.ProductDetailVo;
import com.dajiaoxing.ozonworkbench.modules.product.vo.ProductImportResultVo;
import com.dajiaoxing.ozonworkbench.modules.product.vo.ProductListItemVo;
import com.dajiaoxing.ozonworkbench.modules.workspace.vo.WorkspaceSummaryVo;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商品查询控制器。
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/products")
public class ProductController {

    /**
     * 商品查询服务。
     */
    private final ProductQueryService productQueryService;
    /**
     * 商品采集入库服务。
     */
    private final ProductImportService productImportService;

    /**
     * 导入 1688 插件采集结果。
     *
     * @param payload 采集结果 JSON
     * @return 导入结果
     */
    @PostMapping("/import/1688")
    public ApiResult<ProductImportResultVo> import1688Product(@RequestBody JsonNode payload) {
        return ApiResult.ok(productImportService.import1688Product(payload));
    }

    /**
     * 分页查询商品列表。
     *
     * @param query 商品分页查询条件
     * @return 商品分页结果
     */
    @GetMapping
    public ApiResult<PageResult<ProductListItemVo>> pageProducts(@Valid ProductListQuery query) {
        return ApiResult.ok(productQueryService.pageProducts(query));
    }

    /**
     * 查询商品详情。
     *
     * @param productId 商品主键
     * @return 商品详情
     */
    @GetMapping("/{productId}")
    public ApiResult<ProductDetailVo> getProductDetail(@PathVariable Long productId) {
        return ApiResult.ok(productQueryService.getProductDetail(productId));
    }

    /**
     * 查询商品工作台摘要。
     *
     * @param productId 商品主键
     * @return 工作台摘要
     */
    @GetMapping("/{productId}/workspace")
    public ApiResult<WorkspaceSummaryVo> getWorkspaceSummary(@PathVariable Long productId) {
        return ApiResult.ok(productQueryService.getWorkspaceSummary(productId));
    }
}
