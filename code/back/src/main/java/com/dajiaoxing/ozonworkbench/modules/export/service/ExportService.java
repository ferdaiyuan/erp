package com.dajiaoxing.ozonworkbench.modules.export.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dajiaoxing.ozonworkbench.modules.export.entity.ExportRecordEntity;
import com.dajiaoxing.ozonworkbench.modules.export.mapper.ExportRecordMapper;
import com.dajiaoxing.ozonworkbench.modules.file.service.FileService;
import com.dajiaoxing.ozonworkbench.modules.product.entity.ProductAttributeEntity;
import com.dajiaoxing.ozonworkbench.modules.product.entity.ProductImageEntity;
import com.dajiaoxing.ozonworkbench.modules.product.entity.ProductSkuEntity;
import com.dajiaoxing.ozonworkbench.modules.product.entity.SourceProductEntity;
import com.dajiaoxing.ozonworkbench.modules.product.mapper.ProductImageMapper;
import com.dajiaoxing.ozonworkbench.modules.product.mapper.ProductAttributeMapper;
import com.dajiaoxing.ozonworkbench.modules.product.mapper.ProductImageMapper;
import com.dajiaoxing.ozonworkbench.modules.product.mapper.ProductSkuMapper;
import com.dajiaoxing.ozonworkbench.modules.product.mapper.SourceProductMapper;
import com.dajiaoxing.ozonworkbench.modules.product.vo.ProductAttributeVo;
import com.dajiaoxing.ozonworkbench.modules.product.vo.ProductDetailVo;
import com.dajiaoxing.ozonworkbench.modules.product.vo.ProductImageVo;
import com.dajiaoxing.ozonworkbench.modules.product.vo.ProductSkuVo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.stream.Collectors;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExportService {

    private final ExportRecordMapper exportRecordMapper;
    private final SourceProductMapper sourceProductMapper;
    private final ProductImageMapper productImageMapper;
    private final ProductSkuMapper productSkuMapper;
    private final ProductAttributeMapper productAttributeMapper;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;
    private final FileService fileService;

    public List<ProductDetailVo> getExportProductDetails(List<Long> productIds) {
        List<ProductDetailVo> details = new ArrayList<>();
        for (Long productId : productIds) {
            SourceProductEntity product = sourceProductMapper.selectById(productId);
            if (product == null) {
                log.warn("Product with ID {} not found, skipping.", productId);
                continue;
            }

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

            // 获取 SKU 信息
            List<ProductSkuEntity> skus = productSkuMapper.selectList(
                Wrappers.lambdaQuery(ProductSkuEntity.class)
                    .eq(ProductSkuEntity::getProductId, productId)
            );
            detailVo.setSkus(skus.stream().map(this::toProductSkuVo).collect(Collectors.toList()));

            // 获取图片信息
            List<ProductImageEntity> images = productImageMapper.selectList(
                Wrappers.lambdaQuery(ProductImageEntity.class)
                    .eq(ProductImageEntity::getProductId, productId)
                    .orderByAsc(ProductImageEntity::getSortOrder)
            );
            detailVo.setImages(images.stream().map(this::toProductImageVo).collect(Collectors.toList()));

            // 获取属性信息
            List<ProductAttributeEntity> attributes = productAttributeMapper.selectList(
                Wrappers.lambdaQuery(ProductAttributeEntity.class)
                    .eq(ProductAttributeEntity::getProductId, productId)
            );
            detailVo.setAttributes(attributes.stream().map(this::toProductAttributeVo).collect(Collectors.toList()));

            details.add(detailVo);
        }
        return details;
    }

    private ProductSkuVo toProductSkuVo(ProductSkuEntity entity) {
        ProductSkuVo vo = new ProductSkuVo();
        vo.setId(entity.getId());
        vo.setProductId(entity.getProductId());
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

    private ProductImageVo toProductImageVo(ProductImageEntity entity) {
        ProductImageVo vo = new ProductImageVo();
        vo.setId(entity.getId());
        vo.setProductId(entity.getProductId());
        vo.setSourceImageUrl(entity.getSourceImageUrl());
        vo.setStorageUrl(entity.getStorageUrl());
        vo.setImageType(entity.getImageType());
        vo.setSourceTag(entity.getSourceTag());
        vo.setWidth(entity.getWidth());
        vo.setHeight(entity.getHeight());
        vo.setSortOrder(entity.getSortOrder());
        vo.setIsValid(entity.getIsValid());
        return vo;
    }

    private ProductAttributeVo toProductAttributeVo(ProductAttributeEntity entity) {
        ProductAttributeVo vo = new ProductAttributeVo();
        vo.setId(entity.getId());
        vo.setProductId(entity.getProductId());
        vo.setAttrName(entity.getAttrName());
        vo.setAttrValue(entity.getAttrValue());
        vo.setAttrGroup(entity.getAttrGroup());
        vo.setSortOrder(entity.getSortOrder());
        return vo;
    }

    /**
     * 导出指定商品的 Ozon 上架资料。
     *
     * @param productIds 要导出的商品 ID 列表
     * @return 导出任务 ID
     */
    public Long exportOzonPackage(List<Long> productIds) {
        log.info("Starting export for products: {}", productIds);

        // 1. 创建导出任务记录
        ExportRecordEntity record = new ExportRecordEntity();
        record.setTaskName("Ozon 上架资料导出");
        record.setFileType("all");
        record.setStatus("pending");
        try {
            record.setProductIdsJson(objectMapper.writeValueAsString(productIds));
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize product IDs", e);
        }
        exportRecordMapper.insert(record);

        // 2. 发送异步消息到 RabbitMQ
        Map<String, Object> message = Map.of(
            "exportRecordId", record.getId(),
            "productIds", productIds
        );
        try {
            rabbitTemplate.convertAndSend("ozon.workbench.exchange", "export.ozon.package", objectMapper.writeValueAsString(message));
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize message for RabbitMQ", e);
        }

        log.info("Export task created with ID: {}", record.getId());
        // 3. 返回任务 ID
        return record.getId();
    }
}
