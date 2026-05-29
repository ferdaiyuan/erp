package com.dajiaoxing.ozonworkbench.modules.product.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dajiaoxing.ozonworkbench.modules.product.entity.ProductAttributeEntity;
import com.dajiaoxing.ozonworkbench.modules.product.entity.ProductImageEntity;
import com.dajiaoxing.ozonworkbench.modules.product.entity.ProductSkuEntity;
import com.dajiaoxing.ozonworkbench.modules.product.entity.SourceProductEntity;
import com.dajiaoxing.ozonworkbench.modules.product.mapper.ProductAttributeMapper;
import com.dajiaoxing.ozonworkbench.modules.product.mapper.ProductImageMapper;
import com.dajiaoxing.ozonworkbench.modules.product.mapper.ProductSkuMapper;
import com.dajiaoxing.ozonworkbench.modules.product.mapper.SourceProductMapper;
import com.dajiaoxing.ozonworkbench.modules.product.vo.ProductImportResultVo;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StreamUtils;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@DisplayName("商品采集入库服务测试")
class ProductImportServiceTest {

    @Resource
    private ProductImportService productImportService;

    @Resource
    private ObjectMapper objectMapper;

    @Resource
    private SourceProductMapper sourceProductMapper;
    @Resource
    private ProductSkuMapper productSkuMapper;
    @Resource
    private ProductImageMapper productImageMapper;
    @Resource
    private ProductAttributeMapper productAttributeMapper;


    @Test
    @DisplayName("首次导入商品应成功创建所有关联数据")
    void should_create_product_and_details_on_first_import() throws IOException {
        // 准备
        JsonNode payload = loadJsonFromClasspath("test-payloads/1688_product_sample_1.json");

        // 执行
        ProductImportResultVo result = productImportService.import1688Product(payload);

        // 验证
        assertNotNull(result);
        assertNotNull(result.getProductId());
        assertEquals("1688", result.getSourcePlatform());
        assertEquals("751515286283", result.getSourceProductId());

        // 验证数据库
        SourceProductEntity product = sourceProductMapper.selectById(result.getProductId());
        assertNotNull(product);
        assertEquals("这是一个测试商品标题", product.getTitleCn());

        long skuCount = productSkuMapper.selectCount(Wrappers.<ProductSkuEntity>lambdaQuery().eq(ProductSkuEntity::getProductId, result.getProductId()));
        long imageCount = productImageMapper.selectCount(Wrappers.<ProductImageEntity>lambdaQuery().eq(ProductImageEntity::getProductId, result.getProductId()));
        long attributeCount = productAttributeMapper.selectCount(Wrappers.<ProductAttributeEntity>lambdaQuery().eq(ProductAttributeEntity::getProductId, result.getProductId()));

        assertEquals(2, skuCount, "SKU 数量应为 2");
        // 1 main + 2 detail + 1 sku = 4
        assertEquals(4, imageCount, "图片数量应为 4");
        assertEquals(3, attributeCount, "属性数量应为 3");
    }

    @Test
    @DisplayName("重复导入商品应覆盖主信息并重建明细")
    void should_overwrite_product_and_recreate_details_on_duplicate_import() throws IOException {
        // 准备：首次导入
        JsonNode firstPayload = loadJsonFromClasspath("test-payloads/1688_product_sample_1.json");
        ProductImportResultVo firstResult = productImportService.import1688Product(firstPayload);
        Long productId = firstResult.getProductId();

        // 准备：更新后的数据
        JsonNode updatedPayload = loadJsonFromClasspath("test-payloads/1688_product_sample_1_updated.json");

        // 执行：重复导入
        ProductImportResultVo secondResult = productImportService.import1688Product(updatedPayload);

        // 验证
        assertEquals(productId, secondResult.getProductId(), "重复导入应使用相同的主键 ID");

        // 验证数据库
        SourceProductEntity product = sourceProductMapper.selectById(productId);
        assertNotNull(product);
        assertEquals("这是一个【更新后】的测试商品标题", product.getTitleCn(), "商品标题应被更新");
        assertEquals("5", product.getMinOrderQuantity().toString(), "最小起订量应被更新");

        long skuCount = productSkuMapper.selectCount(Wrappers.<ProductSkuEntity>lambdaQuery().eq(ProductSkuEntity::getProductId, productId));
        long imageCount = productImageMapper.selectCount(Wrappers.<ProductImageEntity>lambdaQuery().eq(ProductImageEntity::getProductId, productId));
        long attributeCount = productAttributeMapper.selectCount(Wrappers.<ProductAttributeEntity>lambdaQuery().eq(ProductAttributeEntity::getProductId, productId));

        assertEquals(1, skuCount, "SKU 数量应被更新为 1");
        // 1 main + 1 detail = 2
        assertEquals(2, imageCount, "图片数量应被更新为 2");
        assertEquals(2, attributeCount, "属性数量应被更新为 2");

        // 验证旧属性已被删除
        long oldAttributeCount = productAttributeMapper.selectCount(
            Wrappers.<ProductAttributeEntity>lambdaQuery()
                .eq(ProductAttributeEntity::getProductId, productId)
                .eq(ProductAttributeEntity::getAttrName, "材质")
        );
        assertEquals(0, oldAttributeCount, "旧属性'材质'应被删除");

        // 验证新属性已添加
        long newAttributeCount = productAttributeMapper.selectCount(
            Wrappers.<ProductAttributeEntity>lambdaQuery()
                .eq(ProductAttributeEntity::getProductId, productId)
                .eq(ProductAttributeEntity::getAttrName, "风格")
        );
        assertEquals(1, newAttributeCount, "新属性'风格'应被添加");
    }

    private JsonNode loadJsonFromClasspath(String path) throws IOException {
        ClassPathResource resource = new ClassPathResource(path);
        String jsonString = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
        return objectMapper.readTree(jsonString);
    }
}
