package com.dajiaoxing.ozonworkbench.modules.product.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dajiaoxing.ozonworkbench.common.exception.BizException;
import com.dajiaoxing.ozonworkbench.modules.product.entity.ProductAttributeEntity;
import com.dajiaoxing.ozonworkbench.modules.product.entity.ProductImageEntity;
import com.dajiaoxing.ozonworkbench.modules.product.entity.ProductSkuEntity;
import com.dajiaoxing.ozonworkbench.modules.product.entity.SourceProductEntity;
import com.dajiaoxing.ozonworkbench.modules.product.mapper.ProductAttributeMapper;
import com.dajiaoxing.ozonworkbench.modules.product.mapper.ProductImageMapper;
import com.dajiaoxing.ozonworkbench.modules.product.mapper.ProductSkuMapper;
import com.dajiaoxing.ozonworkbench.modules.product.mapper.SourceProductMapper;
import com.dajiaoxing.ozonworkbench.modules.product.vo.ProductImportResultVo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.dajiaoxing.ozonworkbench.config.RabbitMQConfig;
import com.dajiaoxing.ozonworkbench.modules.file.dto.ImageDownloadMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商品采集入库服务。
 */
@Service
@RequiredArgsConstructor
public class ProductImportService {

    private static final Logger log = LoggerFactory.getLogger(ProductImportService.class);

    private static final Pattern OFFER_ID_PATTERN = Pattern.compile("(?:offer/|offerId=)(\\d+)");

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
     * JSON 编解码器。
     */
    private final ObjectMapper objectMapper;
    /**
     * RabbitMQ 模板。
     */
    private final RabbitTemplate rabbitTemplate;


    /**
     * 导入 1688 商品采集结果。相同来源商品会覆盖主信息，并重建 SKU、图片和属性明细。
     *
     * @param payload 插件采集结果
     * @return 导入结果
     */
    @Transactional(rollbackFor = Exception.class)
    public ProductImportResultVo import1688Product(JsonNode payload) {
        if (payload == null || !payload.isObject()) {
            throw new BizException("采集结果不能为空");
        }

        String sourcePlatform = defaultIfBlank(text(payload, "source"), "1688");
        String sourceUrl = firstText(payload, "url", "sourceUrl");
        String sourceProductId = firstNonBlank(
            text(payload, "platformProductId"),
            text(payload, "sourceProductId"),
            text(payload, "offerId"),
            parseOfferId(sourceUrl)
        );
        if (StringUtils.isBlank(sourceProductId)) {
            throw new BizException("未解析到 1688 商品 ID");
        }

        SourceProductEntity product = findExistingProduct(sourcePlatform, sourceProductId);
        if (product == null) {
            product = new SourceProductEntity()
                .setSourcePlatform(sourcePlatform)
                .setSourceProductId(sourceProductId)
                .setCollectStatus("success")
                .setQualityStatus(resolveQualityStatus(payload));
            sourceProductMapper.insert(fillProduct(product, payload, sourceUrl));
        } else {
            fillProduct(product, payload, sourceUrl);
            product.setCollectStatus("success");
            product.setQualityStatus(resolveQualityStatus(payload));
            sourceProductMapper.updateById(product);
            clearProductDetails(product.getId());
        }

        Long productId = product.getId();
        int imageCount = insertImages(productId, payload.path("images"));
        int skuCount = insertSkus(productId, payload.path("skus"));
        int attributeCount = insertAttributes(productId, payload.path("attributes"));

        return new ProductImportResultVo()
            .setProductId(productId)
            .setSourcePlatform(sourcePlatform)
            .setSourceProductId(sourceProductId)
            .setSkuCount(skuCount)
            .setImageCount(imageCount)
            .setAttributeCount(attributeCount);
    }

    private SourceProductEntity fillProduct(SourceProductEntity product, JsonNode payload, String sourceUrl) {
        return product
            .setSourceUrl(defaultIfBlank(sourceUrl, ""))
            .setCanonicalUrl(defaultIfBlank(text(payload, "canonicalUrl"), sourceUrl))
            .setTitleCn(defaultIfBlank(text(payload, "title"), ""))
            .setShopName(defaultIfBlank(text(payload, "shop", "name"), ""))
            .setShopLoginId(defaultIfBlank(text(payload, "shop", "loginId"), ""))
            .setShopCompanyName(defaultIfBlank(text(payload, "shop", "companyName"), ""))
            .setShopLocation(defaultIfBlank(text(payload, "shop", "location"), ""))
            .setShopYears(defaultIfBlank(text(payload, "shop", "years"), ""))
            .setPriceMin(decimal(payload, "price", "min"))
            .setPriceMax(decimal(payload, "price", "max"))
            .setDisplayPrice(defaultIfBlank(text(payload, "price", "displayPrice"), ""))
            .setCurrency(defaultIfBlank(text(payload, "price", "currency"), "CNY"))
            .setMinOrderQuantity(integer(payload, "trade", "minOrderQuantity"))
            .setSoldCountText(defaultIfBlank(text(payload, "trade", "soldCountText"), ""))
            .setRepurchaseRateText(defaultIfBlank(text(payload, "trade", "repurchaseRateText"), ""))
            .setRawJson(toJson(payload));
    }

    private SourceProductEntity findExistingProduct(String sourcePlatform, String sourceProductId) {
        return sourceProductMapper.selectOne(
            Wrappers.lambdaQuery(SourceProductEntity.class)
                .eq(SourceProductEntity::getSourcePlatform, sourcePlatform)
                .eq(SourceProductEntity::getSourceProductId, sourceProductId)
                .last("limit 1")
        );
    }

    private void clearProductDetails(Long productId) {
        productSkuMapper.delete(Wrappers.lambdaQuery(ProductSkuEntity.class).eq(ProductSkuEntity::getProductId, productId));
        productImageMapper.delete(Wrappers.lambdaQuery(ProductImageEntity.class).eq(ProductImageEntity::getProductId, productId));
        productAttributeMapper.delete(Wrappers.lambdaQuery(ProductAttributeEntity.class).eq(ProductAttributeEntity::getProductId, productId));
    }

    private int insertSkus(Long productId, JsonNode skusNode) {
        if (!skusNode.isArray()) {
            return 0;
        }
        int count = 0;
        for (JsonNode skuNode : skusNode) {
            ProductSkuEntity sku = new ProductSkuEntity()
                .setProductId(productId)
                .setSourceSkuId(defaultIfBlank(firstText(skuNode, "skuId", "sourceSkuId"), ""))
                .setSkuName(defaultIfBlank(text(skuNode, "skuName"), ""))
                .setAttributesJson(toJson(skuNode.path("attributes")))
                .setPrice(decimal(skuNode, "price"))
                .setStock(integer(skuNode, "stock"))
                .setImageUrl(defaultIfBlank(text(skuNode, "imageUrl"), ""))
                .setWeightGram(decimal(skuNode, "weightGram"))
                .setLengthCm(decimal(skuNode, "lengthCm"))
                .setWidthCm(decimal(skuNode, "widthCm"))
                .setHeightCm(decimal(skuNode, "heightCm"))
                .setVolumeCm3(decimal(skuNode, "volumeCm3"))
                .setRawJson(toJson(skuNode));
            productSkuMapper.insert(sku);
            count++;
        }
        return count;
    }

    private int insertImages(Long productId, JsonNode imagesNode) {
        if (!imagesNode.isObject()) {
            return 0;
        }
        Set<String> seen = new HashSet<>();
        int count = 0;
        count += insertImageGroup(productId, "main", imagesNode.path("main"), seen);
        count += insertImageGroup(productId, "detail", imagesNode.path("detail"), seen);
        count += insertImageGroup(productId, "sku", imagesNode.path("sku"), seen);
        JsonNode rawNode = imagesNode.path("raw").isArray() ? imagesNode.path("raw") : imagesNode.path("all");
        count += insertImageGroup(productId, "raw", rawNode, seen);
        return count;
    }

    private int insertImageGroup(Long productId, String imageType, JsonNode imageArray, Set<String> seen) {
        if (!imageArray.isArray()) {
            return 0;
        }
        int count = 0;
        int sortOrder = 0;
        for (JsonNode imageNode : imageArray) {
            String imageUrl = imageNode.isTextual()
                ? imageNode.asText("")
                : firstText(imageNode, "url", "imageUrl", "src");
            if (StringUtils.isBlank(imageUrl)) {
                sortOrder++;
                continue;
            }
            String dedupeKey = imageType + ":" + imageUrl;
            if (!seen.add(dedupeKey)) {
                sortOrder++;
                continue;
            }
            ProductImageEntity image = new ProductImageEntity()
                .setProductId(productId)
                .setSourceImageUrl(imageUrl)
                .setStorageUrl("")
                .setImageType(imageType)
                .setSourceTag("collector")
                .setSortOrder(sortOrder)
                .setIsValid(1)
                .setRawMetaJson(imageNode.isObject() ? toJson(imageNode) : "{}");
            productImageMapper.insert(image);

            // 如果存在 sourceImageUrl 且 storageUrl 为空，发送消息到 RabbitMQ 队列
            if (StringUtils.isNotBlank(image.getSourceImageUrl()) && StringUtils.isBlank(image.getStorageUrl())) {
                try {
                    String message = objectMapper.writeValueAsString(ImageDownloadMessage.builder()
                        .productImageId(image.getId())
                        .productId(productId)
                        .sourceUrl(image.getSourceImageUrl())
                        .build());
                    rabbitTemplate.convertAndSend(RabbitMQConfig.IMAGE_DOWNLOAD_QUEUE, message);
                } catch (JsonProcessingException e) {
                    log.error("Failed to serialize ImageDownloadMessage for productImageId: {}", image.getId(), e);
                }
            }
            count++;
            sortOrder++;
        }
        return count;
    }

    private int insertAttributes(Long productId, JsonNode attributesNode) {
        if (!attributesNode.isObject()) {
            return 0;
        }
        int count = 0;
        Iterator<Map.Entry<String, JsonNode>> fields = attributesNode.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> field = fields.next();
            if (StringUtils.isBlank(field.getKey())) {
                continue;
            }
            ProductAttributeEntity attribute = new ProductAttributeEntity()
                .setProductId(productId)
                .setAttrName(field.getKey())
                .setAttrValue(valueToText(field.getValue()))
                .setAttrGroup("")
                .setSortOrder(count);
            productAttributeMapper.insert(attribute);
            count++;
        }
        return count;
    }

    private String resolveQualityStatus(JsonNode payload) {
        JsonNode warnings = payload.path("quality").path("warnings");
        if (warnings.isArray() && !warnings.isEmpty()) {
            return "warn";
        }
        return "ok";
    }

    private String valueToText(JsonNode node) {
        if (node == null || node.isNull()) {
            return "";
        }
        if (node.isValueNode()) {
            return node.asText("");
        }
        return toJson(node);
    }

    private String toJson(JsonNode node) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return "{}";
        }
        try {
            return objectMapper.writeValueAsString(node);
        } catch (JsonProcessingException exception) {
            throw new BizException("采集 JSON 序列化失败");
        }
    }

    private String parseOfferId(String sourceUrl) {
        if (StringUtils.isBlank(sourceUrl)) {
            return "";
        }
        Matcher matcher = OFFER_ID_PATTERN.matcher(sourceUrl);
        return matcher.find() ? matcher.group(1) : "";
    }

    private String firstText(JsonNode node, String... fieldNames) {
        for (String fieldName : fieldNames) {
            String value = text(node, fieldName);
            if (StringUtils.isNotBlank(value)) {
                return value;
            }
        }
        return "";
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (StringUtils.isNotBlank(value)) {
                return value;
            }
        }
        return "";
    }

    private String text(JsonNode node, String... path) {
        JsonNode current = node;
        for (String key : path) {
            if (current == null || current.isMissingNode() || current.isNull()) {
                return "";
            }
            current = current.path(key);
        }
        if (current == null || current.isMissingNode() || current.isNull()) {
            return "";
        }
        return current.isValueNode() ? current.asText("").trim() : "";
    }

    private BigDecimal decimal(JsonNode node, String... path) {
        String value = text(node, path);
        if (StringUtils.isBlank(value)) {
            return null;
        }
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private Integer integer(JsonNode node, String... path) {
        BigDecimal value = decimal(node, path);
        return value == null ? null : value.intValue();
    }

    private String defaultIfBlank(String value, String defaultValue) {
        return StringUtils.isBlank(value) ? defaultValue : value;
    }
}
