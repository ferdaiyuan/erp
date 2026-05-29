package com.dajiaoxing.ozonworkbench.modules.workspace.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.FieldDefinitionEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.FieldDefinitionMapper;
import com.dajiaoxing.ozonworkbench.modules.workspace.dto.BatchSaveProductFieldValuesRequest;
import com.dajiaoxing.ozonworkbench.modules.workspace.dto.ProductFieldValueSaveItem;
import com.dajiaoxing.ozonworkbench.modules.workspace.entity.ProductFieldValueEntity;
import com.dajiaoxing.ozonworkbench.modules.workspace.mapper.ProductFieldValueMapper;
import com.dajiaoxing.ozonworkbench.modules.workspace.mapper.ProductTitleCandidateMapper;
import com.dajiaoxing.ozonworkbench.modules.workspace.mapper.ProductWorkspaceMapper;
import com.dajiaoxing.ozonworkbench.modules.workspace.vo.TitleCandidateVo;
import com.dajiaoxing.ozonworkbench.modules.workspace.dto.CreateTitleCandidateRequest;
import jakarta.annotation.Resource;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@DisplayName("运营工作台服务测试")
class WorkspaceServiceTest {

    @Resource
    private WorkspaceService workspaceService;

    @Resource
    private ProductFieldValueMapper productFieldValueMapper;

    @Resource
    private FieldDefinitionMapper fieldDefinitionMapper;

    @Resource
    private ProductTitleCandidateMapper productTitleCandidateMapper;

    @Resource
    private ProductWorkspaceMapper productWorkspaceMapper;

    private Long testProductId = 1L; // 使用模拟数据中的商品1
    private Long testWorkspaceId;
    private FieldDefinitionEntity brandField;

    @BeforeEach
    void setUp() {
        // 确保工作台存在
        testWorkspaceId = workspaceService.getOrCreateWorkspace(testProductId).getId();
        // 获取一个用于测试的字段定义，比如“品牌”
        brandField = fieldDefinitionMapper.selectOne(
            Wrappers.lambdaQuery(FieldDefinitionEntity.class)
                .eq(FieldDefinitionEntity::getFieldCode, "brand")
                .last("limit 1")
        );
        // 如果没有，就创建一个
        if (brandField == null) {
            brandField = new FieldDefinitionEntity().setFieldCode("brand").setFieldName("品牌").setFieldType("text");
            fieldDefinitionMapper.insert(brandField);
        }
    }

    @Test
    @DisplayName("应能成功批量保存事实字段")
    void should_batch_save_field_values() {
        // 准备
        ProductFieldValueSaveItem item = new ProductFieldValueSaveItem();
        item.setFieldDefinitionId(brandField.getId());
        item.setValueType("text");
        item.setNormalizedTextValue("测试品牌");
        item.setConfirmStatus("confirmed");

        BatchSaveProductFieldValuesRequest request = new BatchSaveProductFieldValuesRequest();
        request.setItems(List.of(item));

        // 执行
        workspaceService.batchSaveFieldValues(testProductId, request);

        // 验证
        ProductFieldValueEntity savedValue = productFieldValueMapper.selectOne(
            Wrappers.lambdaQuery(ProductFieldValueEntity.class)
                .eq(ProductFieldValueEntity::getWorkspaceId, testWorkspaceId)
                .eq(ProductFieldValueEntity::getFieldDefinitionId, brandField.getId())
        );

        assertNotNull(savedValue, "字段值应该被保存到数据库中");
        assertEquals("测试品牌", savedValue.getNormalizedTextValue());
        assertEquals("confirmed", savedValue.getConfirmStatus());
    }

    @Test
    @DisplayName("应能成功选中一个标题候选")
    void should_select_title_candidate() {
        // 准备: 创建两个标题候选
        workspaceService.createTitleCandidate(testProductId, new CreateTitleCandidateRequest().setTitleText("候选标题1").setSourceType("manual"));
        TitleCandidateVo candidate2 = workspaceService.createTitleCandidate(testProductId, new CreateTitleCandidateRequest().setTitleText("候选标题2").setSourceType("manual"));

        // 执行: 选中第二个候选
        workspaceService.selectTitleCandidate(testProductId, candidate2.getId());

        // 验证
        com.dajiaoxing.ozonworkbench.modules.workspace.entity.ProductTitleCandidateEntity selectedCandidate = productTitleCandidateMapper.selectById(candidate2.getId());
        assertNotNull(selectedCandidate);
        assertEquals(1, selectedCandidate.getIsSelected(), "被选中的候选 is_selected 应该为 1");

        List<com.dajiaoxing.ozonworkbench.modules.workspace.entity.ProductTitleCandidateEntity> allCandidates = productTitleCandidateMapper.selectList(
            Wrappers.<com.dajiaoxing.ozonworkbench.modules.workspace.entity.ProductTitleCandidateEntity>lambdaQuery().eq(com.dajiaoxing.ozonworkbench.modules.workspace.entity.ProductTitleCandidateEntity::getWorkspaceId, testWorkspaceId)
        );
        long selectedCount = allCandidates.stream().filter(c -> c.getIsSelected() == 1).count();
        assertEquals(1, selectedCount, "只应该有一个标题被选中");

        com.dajiaoxing.ozonworkbench.modules.workspace.entity.ProductWorkspaceEntity workspace = productWorkspaceMapper.selectById(testWorkspaceId);
        assertEquals("confirmed", workspace.getTitleStatus(), "工作台标题状态应更新为 confirmed");
    }
}

