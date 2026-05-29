package com.dajiaoxing.ozonworkbench.modules.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dajiaoxing.ozonworkbench.common.exception.BizException;
import com.dajiaoxing.ozonworkbench.common.result.PageResult;
import com.dajiaoxing.ozonworkbench.modules.product.dto.ProductListQuery;
import com.dajiaoxing.ozonworkbench.modules.product.entity.ProductAttributeEntity;
import com.dajiaoxing.ozonworkbench.modules.product.entity.ProductImageEntity;
import com.dajiaoxing.ozonworkbench.modules.product.entity.ProductSkuEntity;
import com.dajiaoxing.ozonworkbench.modules.product.entity.SourceProductEntity;
import com.dajiaoxing.ozonworkbench.modules.product.mapper.ProductAttributeMapper;
import com.dajiaoxing.ozonworkbench.modules.product.mapper.ProductImageMapper;
import com.dajiaoxing.ozonworkbench.modules.product.mapper.ProductSkuMapper;
import com.dajiaoxing.ozonworkbench.modules.product.mapper.SourceProductMapper;
import com.dajiaoxing.ozonworkbench.modules.product.vo.ProductAttributeVo;
import com.dajiaoxing.ozonworkbench.modules.product.vo.ProductDetailVo;
import com.dajiaoxing.ozonworkbench.modules.product.vo.ProductImageVo;
import com.dajiaoxing.ozonworkbench.modules.product.vo.ProductListItemVo;
import com.dajiaoxing.ozonworkbench.modules.product.vo.ProductSkuVo;
import com.dajiaoxing.ozonworkbench.modules.workspace.entity.ProductWorkspaceEntity;
import com.dajiaoxing.ozonworkbench.modules.workspace.mapper.ProductWorkspaceMapper;
import com.dajiaoxing.ozonworkbench.modules.workspace.vo.WorkspaceSummaryVo;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 商品查询服务。
 */
@Service
@RequiredArgsConstructor
public class ProductQueryService {

    /**
     * 商品主表 Mapper。
     */
    private final SourceProductMapper sourceProductMapper;
    /**
     * 商品 SKU Mapper。
     */
    private final ProductSkuMapper productSkuMapper;
    /**
     * 商品图片 Mapper。
     */
    private final ProductImageMapper productImageMapper;
    /**
     * 商品属性 Mapper。
     */
    private final ProductAttributeMapper productAttributeMapper;
    /**
     * 工作台 Mapper。
     */
    private final ProductWorkspaceMapper productWorkspaceMapper;

    /**
     * 分页查询商品列表。
     *
     * @param query 商品分页查询条件
     * @return 商品分页结果
     */
    public PageResult<ProductListItemVo> pageProducts(ProductListQuery query) {
        LambdaQueryWrapper<SourceProductEntity> wrapper = Wrappers.lambdaQuery(SourceProductEntity.class)
            .eq(StringUtils.isNotBlank(query.getSourcePlatform()), SourceProductEntity::getSourcePlatform, query.getSourcePlatform())
            .eq(StringUtils.isNotBlank(query.getCollectStatus()), SourceProductEntity::getCollectStatus, query.getCollectStatus())
            .eq(StringUtils.isNotBlank(query.getQualityStatus()), SourceProductEntity::getQualityStatus, query.getQualityStatus())
            .and(StringUtils.isNotBlank(query.getKeyword()), w -> w
                .like(SourceProductEntity::getTitleCn, query.getKeyword())
                .or()
                .like(SourceProductEntity::getSourceProductId, query.getKeyword())
                .or()
                .like(SourceProductEntity::getShopName, query.getKeyword()))
            .orderByDesc(SourceProductEntity::getUpdatedAt)
            .orderByDesc(SourceProductEntity::getId);

        Page<SourceProductEntity> page = sourceProductMapper.selectPage(new Page<>(query.getPageNo(), query.getPageSize()), wrapper);
        List<SourceProductEntity> products = page.getRecords();
        Set<Long> productIds = products.stream().map(SourceProductEntity::getId).collect(Collectors.toSet());

        Map<Long, Integer> skuCountMap = countByProductId(productIds, productSkuMapper.selectList(
            Wrappers.lambdaQuery(ProductSkuEntity.class)
                .in(!productIds.isEmpty(), ProductSkuEntity::getProductId, productIds)
                .select(ProductSkuEntity::getId, ProductSkuEntity::getProductId)
        ), ProductSkuEntity::getProductId);

        Map<Long, Integer> imageCountMap = countByProductId(productIds, productImageMapper.selectList(
            Wrappers.lambdaQuery(ProductImageEntity.class)
                .in(!productIds.isEmpty(), ProductImageEntity::getProductId, productIds)
                .select(ProductImageEntity::getId, ProductImageEntity::getProductId)
        ), ProductImageEntity::getProductId);

        Map<Long, Integer> attributeCountMap = countByProductId(productIds, productAttributeMapper.selectList(
            Wrappers.lambdaQuery(ProductAttributeEntity.class)
                .in(!productIds.isEmpty(), ProductAttributeEntity::getProductId, productIds)
                .select(ProductAttributeEntity::getId, ProductAttributeEntity::getProductId)
        ), ProductAttributeEntity::getProductId);

        List<ProductListItemVo> records = products.stream()
            .map(entity -> toListItemVo(entity, skuCountMap, imageCountMap, attributeCountMap))
            .toList();

        return new PageResult<>(page.getTotal(), query.getPageNo(), query.getPageSize(), records);
    }

    /**
     * 查询商品详情。
     *
     * @param productId 商品主键
     * @return 商品详情
     */
    public ProductDetailVo getProductDetail(Long productId) {
        SourceProductEntity product = sourceProductMapper.selectById(productId);
        if (product == null) {
            throw new BizException("商品不存在");
        }

        List<ProductSkuEntity> skus = productSkuMapper.selectList(
            Wrappers.lambdaQuery(ProductSkuEntity.class)
                .eq(ProductSkuEntity::getProductId, productId)
                .orderByAsc(ProductSkuEntity::getId)
        );
        List<ProductImageEntity> images = productImageMapper.selectList(
            Wrappers.lambdaQuery(ProductImageEntity.class)
                .eq(ProductImageEntity::getProductId, productId)
                .orderByAsc(ProductImageEntity::getSortOrder)
                .orderByAsc(ProductImageEntity::getId)
        );
        List<ProductAttributeEntity> attributes = productAttributeMapper.selectList(
            Wrappers.lambdaQuery(ProductAttributeEntity.class)
                .eq(ProductAttributeEntity::getProductId, productId)
                .orderByAsc(ProductAttributeEntity::getSortOrder)
                .orderByAsc(ProductAttributeEntity::getId)
        );
        ProductWorkspaceEntity workspace = productWorkspaceMapper.selectOne(
            Wrappers.lambdaQuery(ProductWorkspaceEntity.class)
                .eq(ProductWorkspaceEntity::getProductId, productId)
                .last("limit 1")
        );

        ProductDetailVo detailVo = new ProductDetailVo();
        detailVo.setId(product.getId());
        detailVo.setSourcePlatform(product.getSourcePlatform());
        detailVo.setSourceProductId(product.getSourceProductId());
        detailVo.setSourceUrl(product.getSourceUrl());
        detailVo.setCanonicalUrl(product.getCanonicalUrl());
        detailVo.setTitleCn(product.getTitleCn());
        detailVo.setShopName(product.getShopName());
        detailVo.setShopLoginId(product.getShopLoginId());
        detailVo.setShopCompanyName(product.getShopCompanyName());
        detailVo.setShopLocation(product.getShopLocation());
        detailVo.setShopYears(product.getShopYears());
        detailVo.setPriceMin(product.getPriceMin());
        detailVo.setPriceMax(product.getPriceMax());
        detailVo.setDisplayPrice(product.getDisplayPrice());
        detailVo.setCurrency(product.getCurrency());
        detailVo.setMinOrderQuantity(product.getMinOrderQuantity());
        detailVo.setSoldCountText(product.getSoldCountText());
        detailVo.setRepurchaseRateText(product.getRepurchaseRateText());
        detailVo.setCollectStatus(product.getCollectStatus());
        detailVo.setQualityStatus(product.getQualityStatus());
        detailVo.setUpdatedAt(product.getUpdatedAt());
        detailVo.setWorkspace(toWorkspaceVo(workspace));
        detailVo.setSkus(skus.stream().map(this::toSkuVo).toList());
        detailVo.setImages(images.stream().map(this::toImageVo).toList());
        detailVo.setAttributes(attributes.stream().map(this::toAttributeVo).toList());
        return detailVo;
    }

    /**
     * 查询商品对应的工作台摘要。
     *
     * @param productId 商品主键
     * @return 工作台摘要
     */
    public WorkspaceSummaryVo getWorkspaceSummary(Long productId) {
        ProductWorkspaceEntity workspace = productWorkspaceMapper.selectOne(
            Wrappers.lambdaQuery(ProductWorkspaceEntity.class)
                .eq(ProductWorkspaceEntity::getProductId, productId)
                .last("limit 1")
        );
        if (workspace == null) {
            return null;
        }
        return toWorkspaceVo(workspace);
    }

    /**
     * 将商品实体转换为列表视图对象。
     *
     * @param entity 商品实体
     * @param skuCountMap SKU 数量映射
     * @param imageCountMap 图片数量映射
     * @param attributeCountMap 属性数量映射
     * @return 商品列表项视图对象
     */
    private ProductListItemVo toListItemVo(
        SourceProductEntity entity,
        Map<Long, Integer> skuCountMap,
        Map<Long, Integer> imageCountMap,
        Map<Long, Integer> attributeCountMap
    ) {
        ProductListItemVo vo = new ProductListItemVo();
        vo.setId(entity.getId());
        vo.setSourcePlatform(entity.getSourcePlatform());
        vo.setSourceProductId(entity.getSourceProductId());
        vo.setTitleCn(entity.getTitleCn());
        vo.setDisplayPrice(entity.getDisplayPrice());
        vo.setPriceMin(entity.getPriceMin());
        vo.setPriceMax(entity.getPriceMax());
        vo.setCurrency(entity.getCurrency());
        vo.setShopName(entity.getShopName());
        vo.setCollectStatus(entity.getCollectStatus());
        vo.setQualityStatus(entity.getQualityStatus());
        vo.setSkuCount(skuCountMap.getOrDefault(entity.getId(), 0));
        vo.setImageCount(imageCountMap.getOrDefault(entity.getId(), 0));
        vo.setAttributeCount(attributeCountMap.getOrDefault(entity.getId(), 0));
        vo.setUpdatedAt(entity.getUpdatedAt());
        return vo;
    }

    /**
     * 将 SKU 实体转换为视图对象。
     *
     * @param entity SKU 实体
     * @return SKU 视图对象
     */
    private ProductSkuVo toSkuVo(ProductSkuEntity entity) {
        ProductSkuVo vo = new ProductSkuVo();
        vo.setId(entity.getId());
        vo.setSourceSkuId(entity.getSourceSkuId());
        vo.setSkuName(entity.getSkuName());
        vo.setAttributesJson(entity.getAttributesJson());
        vo.setPrice(entity.getPrice());
        vo.setStock(entity.getStock());
        vo.setImageUrl(entity.getImageUrl());
        vo.setWeightGram(entity.getWeightGram());
        vo.setLengthCm(entity.getLengthCm());
        vo.setWidthCm(entity.getWidthCm());
        vo.setHeightCm(entity.getHeightCm());
        vo.setVolumeCm3(entity.getVolumeCm3());
        return vo;
    }

    /**
     * 将商品图片实体转换为视图对象。
     *
     * @param entity 商品图片实体
     * @return 商品图片视图对象
     */
    private ProductImageVo toImageVo(ProductImageEntity entity) {
        ProductImageVo vo = new ProductImageVo();
        vo.setId(entity.getId());
        vo.setSourceImageUrl(entity.getSourceImageUrl());
        vo.setStorageUrl(entity.getStorageUrl());
        vo.setImageType(entity.getImageType());
        vo.setSourceTag(entity.getSourceTag());
        vo.setWidth(entity.getWidth());
        vo.setHeight(entity.getHeight());
        vo.setSortOrder(entity.getSortOrder());
        return vo;
    }

    /**
     * 将商品属性实体转换为视图对象。
     *
     * @param entity 商品属性实体
     * @return 商品属性视图对象
     */
    private ProductAttributeVo toAttributeVo(ProductAttributeEntity entity) {
        ProductAttributeVo vo = new ProductAttributeVo();
        vo.setId(entity.getId());
        vo.setAttrName(entity.getAttrName());
        vo.setAttrValue(entity.getAttrValue());
        vo.setAttrGroup(entity.getAttrGroup());
        vo.setSortOrder(entity.getSortOrder());
        return vo;
    }

    /**
     * 将工作台实体转换为摘要视图对象。
     *
     * @param entity 工作台实体
     * @return 工作台摘要
     */
    private WorkspaceSummaryVo toWorkspaceVo(ProductWorkspaceEntity entity) {
        if (entity == null) {
            return null;
        }
        WorkspaceSummaryVo vo = new WorkspaceSummaryVo();
        vo.setId(entity.getId());
        vo.setProductId(entity.getProductId());
        vo.setSelectedSkuId(entity.getSelectedSkuId());
        vo.setSelectedOzonCategoryId(entity.getSelectedOzonCategoryId());
        vo.setCurrentSchemeId(entity.getCurrentSchemeId());
        vo.setWorkspaceStatus(entity.getWorkspaceStatus());
        vo.setFactCompletionRate(entity.getFactCompletionRate());
        vo.setTitleStatus(entity.getTitleStatus());
        vo.setDescriptionStatus(entity.getDescriptionStatus());
        vo.setImageStatus(entity.getImageStatus());
        vo.setLastAiRunAt(entity.getLastAiRunAt());
        return vo;
    }

    /**
     * 按商品主键统计关联记录数量。
     *
     * @param productIds 商品主键集合
     * @param rows 关联记录列表
     * @param productIdGetter 获取商品主键的方法
     * @param <T> 关联记录类型
     * @return 商品主键与数量的映射
     */
    private <T> Map<Long, Integer> countByProductId(Set<Long> productIds, List<T> rows, Function<T, Long> productIdGetter) {
        if (productIds.isEmpty() || rows.isEmpty()) {
            return Map.of();
        }
        return rows.stream().collect(Collectors.toMap(productIdGetter, row -> 1, Integer::sum));
    }
}
