package com.dajiaoxing.ozonworkbench.modules.workspace.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dajiaoxing.ozonworkbench.common.exception.BizException;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.AiModelEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.AiProviderEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.FieldDefinitionEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.FieldDefinitionGroupEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.FieldOptionEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.PromptTemplateEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.PromptTemplateVersionEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.AiModelMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.AiProviderMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.FieldDefinitionGroupMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.FieldDefinitionMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.FieldOptionMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.PromptTemplateMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.PromptTemplateVersionMapper;
import com.dajiaoxing.ozonworkbench.modules.image.dto.CreateImageGenerationJobRequest;
import com.dajiaoxing.ozonworkbench.modules.image.dto.SaveImageGenerationResultsRequest;
import com.dajiaoxing.ozonworkbench.modules.image.entity.ImageGenerationJobEntity;
import com.dajiaoxing.ozonworkbench.modules.image.dto.SaveImageSlotReferencesRequest;
import com.dajiaoxing.ozonworkbench.modules.image.dto.UpdateImageSlotRequest;
import com.dajiaoxing.ozonworkbench.modules.image.entity.ImageGenerationResultEntity;
import com.dajiaoxing.ozonworkbench.modules.image.entity.ImageSchemeEntity;
import com.dajiaoxing.ozonworkbench.modules.image.entity.ImageSlotDefinitionEntity;
import com.dajiaoxing.ozonworkbench.modules.image.entity.ProductImageSlotEntity;
import com.dajiaoxing.ozonworkbench.modules.image.entity.ProductImageSlotReferenceEntity;
import com.dajiaoxing.ozonworkbench.modules.image.mapper.ImageGenerationJobMapper;
import com.dajiaoxing.ozonworkbench.modules.image.mapper.ImageGenerationResultMapper;
import com.dajiaoxing.ozonworkbench.modules.image.mapper.ImageSchemeMapper;
import com.dajiaoxing.ozonworkbench.modules.image.mapper.ImageSlotDefinitionMapper;
import com.dajiaoxing.ozonworkbench.modules.image.mapper.ProductImageSlotMapper;
import com.dajiaoxing.ozonworkbench.modules.image.mapper.ProductImageSlotReferenceMapper;
import com.dajiaoxing.ozonworkbench.modules.image.vo.ImageGenerationJobVo;
import com.dajiaoxing.ozonworkbench.modules.image.vo.ImageGenerationResultVo;
import com.dajiaoxing.ozonworkbench.modules.image.vo.ProductImageSlotDetailVo;
import com.dajiaoxing.ozonworkbench.modules.image.vo.ProductImageSlotReferenceVo;
import com.dajiaoxing.ozonworkbench.modules.product.entity.ProductImageEntity;
import com.dajiaoxing.ozonworkbench.modules.product.entity.ProductSkuEntity;
import com.dajiaoxing.ozonworkbench.modules.product.entity.ProductAttributeEntity;
import com.dajiaoxing.ozonworkbench.modules.product.entity.SourceProductEntity;
import com.dajiaoxing.ozonworkbench.modules.product.mapper.ProductAttributeMapper;
import com.dajiaoxing.ozonworkbench.modules.product.mapper.ProductImageMapper;
import com.dajiaoxing.ozonworkbench.modules.product.mapper.ProductSkuMapper;
import com.dajiaoxing.ozonworkbench.modules.product.mapper.SourceProductMapper;
import com.dajiaoxing.ozonworkbench.modules.product.vo.ProductImageVo;
import com.dajiaoxing.ozonworkbench.modules.product.vo.ProductSkuVo;
import com.dajiaoxing.ozonworkbench.modules.workspace.dto.BatchSaveProductFieldValuesRequest;
import com.dajiaoxing.ozonworkbench.modules.workspace.dto.CreateDescriptionCandidateRequest;
import com.dajiaoxing.ozonworkbench.modules.workspace.dto.GenerateContentCandidateRequest;
import com.dajiaoxing.ozonworkbench.modules.workspace.dto.CreateTitleCandidateRequest;
import com.dajiaoxing.ozonworkbench.modules.workspace.dto.ProductFieldValueSaveItem;
import com.dajiaoxing.ozonworkbench.modules.workspace.dto.WorkspaceSelectionUpdateRequest;
import com.dajiaoxing.ozonworkbench.modules.workspace.entity.ProductDescriptionCandidateEntity;
import com.dajiaoxing.ozonworkbench.modules.workspace.entity.ProductFieldValueEntity;
import com.dajiaoxing.ozonworkbench.modules.workspace.entity.ProductTitleCandidateEntity;
import com.dajiaoxing.ozonworkbench.modules.workspace.entity.ProductWorkspaceEntity;
import com.dajiaoxing.ozonworkbench.modules.workspace.mapper.ProductDescriptionCandidateMapper;
import com.dajiaoxing.ozonworkbench.modules.workspace.mapper.ProductFieldValueMapper;
import com.dajiaoxing.ozonworkbench.modules.workspace.mapper.ProductTitleCandidateMapper;
import com.dajiaoxing.ozonworkbench.modules.workspace.mapper.ProductWorkspaceMapper;
import com.dajiaoxing.ozonworkbench.modules.workspace.vo.DescriptionCandidateVo;
import com.dajiaoxing.ozonworkbench.modules.workspace.vo.FieldDefinitionGroupVo;
import com.dajiaoxing.ozonworkbench.modules.workspace.vo.FieldDefinitionVo;
import com.dajiaoxing.ozonworkbench.modules.workspace.vo.FieldOptionVo;
import com.dajiaoxing.ozonworkbench.modules.workspace.vo.ProductFieldValueVo;
import com.dajiaoxing.ozonworkbench.modules.workspace.vo.TitleCandidateVo;
import com.dajiaoxing.ozonworkbench.modules.workspace.vo.WorkspaceDetailVo;
import com.dajiaoxing.ozonworkbench.modules.workspace.vo.WorkspaceSummaryVo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 运营工作台业务服务。
 */
@Service
@RequiredArgsConstructor
public class WorkspaceService {

    /**
     * 商品主表 Mapper。
     */
    private final SourceProductMapper sourceProductMapper;
    /**
     * 商品图片 Mapper。
     */
    private final ProductImageMapper productImageMapper;
    /**
     * 商品属性 Mapper。
     */
    private final ProductAttributeMapper productAttributeMapper;
    /**
     * 商品 SKU Mapper。
     */
    private final ProductSkuMapper productSkuMapper;
    /**
     * 商品工作台 Mapper。
     */
    private final ProductWorkspaceMapper productWorkspaceMapper;
    /**
     * 商品字段值 Mapper。
     */
    private final ProductFieldValueMapper productFieldValueMapper;
    /**
     * 标题候选 Mapper。
     */
    private final ProductTitleCandidateMapper productTitleCandidateMapper;
    /**
     * 简介候选 Mapper。
     */
    private final ProductDescriptionCandidateMapper productDescriptionCandidateMapper;
    /**
     * AI 服务商 Mapper。
     */
    private final AiProviderMapper aiProviderMapper;
    /**
     * AI 模型 Mapper。
     */
    private final AiModelMapper aiModelMapper;
    /**
     * 字段分组 Mapper。
     */
    private final FieldDefinitionGroupMapper fieldDefinitionGroupMapper;
    /**
     * 字段定义 Mapper。
     */
    private final FieldDefinitionMapper fieldDefinitionMapper;
    /**
     * 字段选项 Mapper。
     */
    private final FieldOptionMapper fieldOptionMapper;
    /**
     * 提示词模板 Mapper。
     */
    private final PromptTemplateMapper promptTemplateMapper;
    /**
     * 提示词模板版本 Mapper。
     */
    private final PromptTemplateVersionMapper promptTemplateVersionMapper;
    /**
     * 图片方案 Mapper。
     */
    private final ImageSchemeMapper imageSchemeMapper;
    /**
     * 图片槽位定义 Mapper。
     */
    private final ImageSlotDefinitionMapper imageSlotDefinitionMapper;
    /**
     * 商品图片槽位 Mapper。
     */
    private final ProductImageSlotMapper productImageSlotMapper;
    /**
     * 图位参考图 Mapper。
     */
    private final ProductImageSlotReferenceMapper productImageSlotReferenceMapper;
    /**
     * 图片生成任务 Mapper。
     */
    private final ImageGenerationJobMapper imageGenerationJobMapper;
    /**
     * 图片生成结果 Mapper。
     */
    private final ImageGenerationResultMapper imageGenerationResultMapper;
    /**
     * JSON 序列化工具。
     */
    private final ObjectMapper objectMapper;

    /**
     * 查询商品工作台详情，不存在时自动初始化工作台。
     *
     * @param productId 商品主键
     * @return 工作台详情
     */
    @Transactional(rollbackFor = Exception.class)
    public WorkspaceDetailVo getOrInitWorkspaceDetail(Long productId) {
        SourceProductEntity product = sourceProductMapper.selectById(productId);
        if (product == null) {
            throw new BizException("商品不存在");
        }

        ProductWorkspaceEntity workspace = getOrCreateWorkspace(productId);
        ensureImageSchemeAndSlots(workspace);
        List<ProductSkuEntity> skuEntities = productSkuMapper.selectList(
            Wrappers.lambdaQuery(ProductSkuEntity.class)
                .eq(ProductSkuEntity::getProductId, productId)
                .orderByAsc(ProductSkuEntity::getId)
        );
        List<ProductImageEntity> imageEntities = productImageMapper.selectList(
            Wrappers.lambdaQuery(ProductImageEntity.class)
                .eq(ProductImageEntity::getProductId, productId)
                .orderByAsc(ProductImageEntity::getSortOrder)
                .orderByAsc(ProductImageEntity::getId)
        );
        List<FieldDefinitionGroupVo> fieldGroups = buildFieldGroups(workspace.getId(), productId);
        List<TitleCandidateVo> titleCandidates = productTitleCandidateMapper.selectList(
                Wrappers.lambdaQuery(ProductTitleCandidateEntity.class)
                    .eq(ProductTitleCandidateEntity::getWorkspaceId, workspace.getId())
                    .orderByAsc(ProductTitleCandidateEntity::getCandidateNo)
                    .orderByAsc(ProductTitleCandidateEntity::getId)
            ).stream()
            .map(this::toTitleCandidateVo)
            .toList();
        List<DescriptionCandidateVo> descriptionCandidates = productDescriptionCandidateMapper.selectList(
                Wrappers.lambdaQuery(ProductDescriptionCandidateEntity.class)
                    .eq(ProductDescriptionCandidateEntity::getWorkspaceId, workspace.getId())
                    .orderByAsc(ProductDescriptionCandidateEntity::getCandidateNo)
                    .orderByAsc(ProductDescriptionCandidateEntity::getId)
            ).stream()
            .map(this::toDescriptionCandidateVo)
            .toList();

        WorkspaceDetailVo vo = new WorkspaceDetailVo();
        vo.setWorkspace(toWorkspaceSummaryVo(workspace));
        vo.setSkus(skuEntities.stream().map(this::toProductSkuVo).toList());
        vo.setImages(imageEntities.stream().map(this::toProductImageVo).toList());
        vo.setFieldGroups(fieldGroups);
        vo.setTitleCandidates(titleCandidates);
        vo.setDescriptionCandidates(descriptionCandidates);
        vo.setImageSlots(buildImageSlotDetails(workspace, imageEntities));
        return vo;
    }

    /**
     * 保存工作台的当前选中项。
     *
     * @param productId 商品主键
     * @param request 选择项更新请求
     * @return 更新后的工作台摘要
     */
    @Transactional(rollbackFor = Exception.class)
    public WorkspaceSummaryVo updateSelections(Long productId, WorkspaceSelectionUpdateRequest request) {
        ProductWorkspaceEntity workspace = getOrCreateWorkspace(productId);
        workspace.setSelectedSkuId(request.getSelectedSkuId());
        workspace.setSelectedOzonCategoryId(request.getSelectedOzonCategoryId());
        workspace.setCurrentSchemeId(request.getCurrentSchemeId());
        productWorkspaceMapper.updateById(workspace);
        ensureImageSchemeAndSlots(workspace);
        return toWorkspaceSummaryVo(workspace);
    }

    /**
     * 更新指定图位的自定义提示词。
     *
     * @param productId 商品主键
     * @param slotId 图位主键
     * @param request 图位更新请求
     * @return 最新工作台详情
     */
    @Transactional(rollbackFor = Exception.class)
    public WorkspaceDetailVo updateImageSlot(Long productId, Long slotId, UpdateImageSlotRequest request) {
        ProductWorkspaceEntity workspace = getOrCreateWorkspace(productId);
        ProductImageSlotEntity slotEntity = getImageSlotOrThrow(workspace.getId(), slotId);
        slotEntity.setCustomPromptText(StringUtils.isBlank(request.getCustomPromptText()) ? null : request.getCustomPromptText().trim());
        productImageSlotMapper.updateById(slotEntity);
        refreshImageStatus(workspace);
        return getOrInitWorkspaceDetail(productId);
    }

    /**
     * 保存指定图位的参考图列表。
     *
     * @param productId 商品主键
     * @param slotId 图位主键
     * @param request 图位参考图保存请求
     * @return 最新工作台详情
     */
    @Transactional(rollbackFor = Exception.class)
    public WorkspaceDetailVo saveImageSlotReferences(Long productId, Long slotId, SaveImageSlotReferencesRequest request) {
        ProductWorkspaceEntity workspace = getOrCreateWorkspace(productId);
        ProductImageSlotEntity slotEntity = getImageSlotOrThrow(workspace.getId(), slotId);

        productImageSlotReferenceMapper.delete(
            Wrappers.lambdaUpdate(ProductImageSlotReferenceEntity.class)
                .eq(ProductImageSlotReferenceEntity::getProductImageSlotId, slotEntity.getId())
        );

        List<Long> imageIds = request.getReferences().stream()
            .map(SaveImageSlotReferencesRequest.ReferenceItem::getProductImageId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
        if (!imageIds.isEmpty()) {
            long validImageCount = productImageMapper.selectCount(
                Wrappers.lambdaQuery(ProductImageEntity.class)
                    .eq(ProductImageEntity::getProductId, productId)
                    .in(ProductImageEntity::getId, imageIds)
            );
            if (validImageCount != imageIds.size()) {
                throw new BizException("参考图中存在不属于当前商品的图片");
            }
        }

        int sortSeed = 0;
        for (SaveImageSlotReferencesRequest.ReferenceItem item : request.getReferences()) {
            ProductImageSlotReferenceEntity entity = new ProductImageSlotReferenceEntity();
            entity.setProductImageSlotId(slotEntity.getId());
            entity.setProductImageId(item.getProductImageId());
            entity.setReferenceType(defaultIfBlank(item.getReferenceType(), "source"));
            entity.setSortOrder(item.getSortOrder() == null ? sortSeed : item.getSortOrder());
            productImageSlotReferenceMapper.insert(entity);
            sortSeed++;
        }

        slotEntity.setSlotStatus(request.getReferences().isEmpty() ? "pending" : "in_progress");
        productImageSlotMapper.updateById(slotEntity);
        refreshImageStatus(workspace);
        return getOrInitWorkspaceDetail(productId);
    }

    /**
     * 选中指定图位的最终结果图。
     *
     * @param productId 商品主键
     * @param slotId 图位主键
     * @param resultId 结果图主键
     * @return 最新工作台详情
     */
    @Transactional(rollbackFor = Exception.class)
    public WorkspaceDetailVo selectImageSlotResult(Long productId, Long slotId, Long resultId) {
        ProductWorkspaceEntity workspace = getOrCreateWorkspace(productId);
        ProductImageSlotEntity slotEntity = getImageSlotOrThrow(workspace.getId(), slotId);
        ImageGenerationResultEntity resultEntity = imageGenerationResultMapper.selectOne(
            Wrappers.lambdaQuery(ImageGenerationResultEntity.class)
                .eq(ImageGenerationResultEntity::getProductImageSlotId, slotEntity.getId())
                .eq(ImageGenerationResultEntity::getId, resultId)
                .last("limit 1")
        );
        if (resultEntity == null) {
            throw new BizException("结果图不存在");
        }

        imageGenerationResultMapper.update(
            null,
            Wrappers.lambdaUpdate(ImageGenerationResultEntity.class)
                .eq(ImageGenerationResultEntity::getProductImageSlotId, slotEntity.getId())
                .set(ImageGenerationResultEntity::getIsSelected, 0)
        );
        resultEntity.setIsSelected(1);
        imageGenerationResultMapper.updateById(resultEntity);

        slotEntity.setFinalSelectedResultId(resultEntity.getId());
        slotEntity.setSlotStatus("selected");
        productImageSlotMapper.updateById(slotEntity);
        refreshImageStatus(workspace);
        return getOrInitWorkspaceDetail(productId);
    }

    /**
     * 为指定图位创建一次图片生成任务。
     *
     * @param productId 商品主键
     * @param slotId 图位主键
     * @param request 图片生成任务创建请求
     * @return 新建的图片生成任务视图对象
     */
    @Transactional(rollbackFor = Exception.class)
    public ImageGenerationJobVo createImageGenerationJob(Long productId, Long slotId, CreateImageGenerationJobRequest request) {
        ProductWorkspaceEntity workspace = getOrCreateWorkspace(productId);
        ProductImageSlotEntity slotEntity = getImageSlotOrThrow(workspace.getId(), slotId);

        ImageGenerationJobEntity entity = new ImageGenerationJobEntity();
        entity.setProductId(productId);
        entity.setWorkspaceId(workspace.getId());
        entity.setProductImageSlotId(slotEntity.getId());
        entity.setGenerationMode(request.getGenerationMode().trim());
        entity.setProviderId(request.getProviderId());
        entity.setModelId(request.getModelId());
        entity.setPromptTemplateId(request.getPromptTemplateId());
        entity.setPromptText(request.getPromptText().trim());
        entity.setRequestPayloadJson(StringUtils.isBlank(request.getRequestPayloadJson()) ? null : request.getRequestPayloadJson().trim());
        entity.setStatus("running");
        entity.setStartedAt(LocalDateTime.now());
        imageGenerationJobMapper.insert(entity);

        slotEntity.setSlotStatus("generating");
        productImageSlotMapper.updateById(slotEntity);
        refreshImageStatus(workspace);
        return toImageGenerationJobVo(entity);
    }

    /**
     * 执行指定图片生成任务，并将上游返回结果自动写回工作台。
     *
     * @param productId 商品主键
     * @param slotId 图位主键
     * @param jobId 图片生成任务主键
     * @return 最新工作台详情
     */
    @Transactional(rollbackFor = Exception.class)
    public WorkspaceDetailVo executeImageGenerationJob(Long productId, Long slotId, Long jobId) {
        ProductWorkspaceEntity workspace = getOrCreateWorkspace(productId);
        ProductImageSlotEntity slotEntity = getImageSlotOrThrow(workspace.getId(), slotId);
        ImageGenerationJobEntity jobEntity = getImageGenerationJobOrThrow(workspace.getId(), slotEntity.getId(), jobId);

        try {
            AiModelEntity modelEntity = getAiModelOrThrow(jobEntity.getModelId());
            AiProviderEntity providerEntity = getAiProviderOrThrow(resolveProviderId(jobEntity, modelEntity));
            Chatgpt2apiImageTaskResult taskResult = executeSupportedImageProvider(productId, slotEntity, jobEntity, providerEntity, modelEntity);

            SaveImageGenerationResultsRequest resultRequest = new SaveImageGenerationResultsRequest();
            resultRequest.setResults(taskResult.results().stream()
                .map(item -> {
                    SaveImageGenerationResultsRequest.ResultItem resultItem = new SaveImageGenerationResultsRequest.ResultItem();
                    resultItem.setResultImageUrl(item.resultImageUrl());
                    resultItem.setResultStorageUrl(item.resultImageUrl());
                    resultItem.setWatermarkedImageUrl(item.resultImageUrl());
                    resultItem.setRevisedPrompt(item.revisedPrompt());
                    resultItem.setWidth(item.width());
                    resultItem.setHeight(item.height());
                    resultItem.setFileSize(item.fileSize());
                    resultItem.setIsSelected(item.isSelected());
                    return resultItem;
                })
                .toList());
            WorkspaceDetailVo detailVo = saveImageGenerationResults(productId, slotId, jobId, resultRequest);
            workspace.setLastAiRunAt(LocalDateTime.now());
            productWorkspaceMapper.updateById(workspace);
            return detailVo;
        } catch (Exception exception) {
            jobEntity.setStatus("failed");
            jobEntity.setErrorMessage(truncateErrorMessage(exception.getMessage()));
            jobEntity.setCompletedAt(LocalDateTime.now());
            imageGenerationJobMapper.updateById(jobEntity);

            slotEntity.setSlotStatus("failed");
            productImageSlotMapper.updateById(slotEntity);
            workspace.setLastAiRunAt(LocalDateTime.now());
            productWorkspaceMapper.updateById(workspace);
            refreshImageStatus(workspace);
            throw exception instanceof BizException
                ? (BizException) exception
                : new BizException(defaultIfBlank(exception.getMessage(), "图片生成任务执行失败"));
        }
    }

    /**
     * 保存指定图片生成任务的结果图列表。
     *
     * @param productId 商品主键
     * @param slotId 图位主键
     * @param jobId 图片生成任务主键
     * @param request 图片生成结果保存请求
     * @return 最新工作台详情
     */
    @Transactional(rollbackFor = Exception.class)
    public WorkspaceDetailVo saveImageGenerationResults(
        Long productId,
        Long slotId,
        Long jobId,
        SaveImageGenerationResultsRequest request
    ) {
        ProductWorkspaceEntity workspace = getOrCreateWorkspace(productId);
        ProductImageSlotEntity slotEntity = getImageSlotOrThrow(workspace.getId(), slotId);
        ImageGenerationJobEntity jobEntity = getImageGenerationJobOrThrow(workspace.getId(), slotEntity.getId(), jobId);

        int nextCandidateNo = resolveNextImageGenerationCandidateNo(slotEntity.getId());
        Long selectedResultId = null;
        boolean hasExplicitSelected = request.getResults().stream()
            .anyMatch(item -> Objects.equals(item.getIsSelected(), 1));

        if (hasExplicitSelected) {
            imageGenerationResultMapper.update(
                null,
                Wrappers.lambdaUpdate(ImageGenerationResultEntity.class)
                    .eq(ImageGenerationResultEntity::getProductImageSlotId, slotEntity.getId())
                    .set(ImageGenerationResultEntity::getIsSelected, 0)
            );
        }

        for (SaveImageGenerationResultsRequest.ResultItem item : request.getResults()) {
            ImageGenerationResultEntity entity = new ImageGenerationResultEntity();
            entity.setJobId(jobEntity.getId());
            entity.setProductId(productId);
            entity.setWorkspaceId(workspace.getId());
            entity.setProductImageSlotId(slotEntity.getId());
            entity.setResultImageUrl(item.getResultImageUrl().trim());
            entity.setResultStorageUrl(StringUtils.isBlank(item.getResultStorageUrl()) ? null : item.getResultStorageUrl().trim());
            entity.setWatermarkedImageUrl(StringUtils.isBlank(item.getWatermarkedImageUrl()) ? null : item.getWatermarkedImageUrl().trim());
            entity.setRevisedPrompt(StringUtils.isBlank(item.getRevisedPrompt()) ? null : item.getRevisedPrompt().trim());
            entity.setCandidateNo(nextCandidateNo++);
            entity.setIsSelected(Objects.equals(item.getIsSelected(), 1) ? 1 : 0);
            entity.setWidth(item.getWidth());
            entity.setHeight(item.getHeight());
            entity.setFileSize(item.getFileSize());
            imageGenerationResultMapper.insert(entity);

            if (entity.getIsSelected() == 1) {
                selectedResultId = entity.getId();
            }
        }

        jobEntity.setStatus("success");
        jobEntity.setCompletedAt(LocalDateTime.now());
        imageGenerationJobMapper.updateById(jobEntity);

        if (selectedResultId != null) {
            slotEntity.setFinalSelectedResultId(selectedResultId);
            slotEntity.setSlotStatus("selected");
        } else {
            slotEntity.setSlotStatus("in_progress");
        }
        productImageSlotMapper.updateById(slotEntity);
        refreshImageStatus(workspace);
        return getOrInitWorkspaceDetail(productId);
    }

    /**
     * 执行当前已支持的 AI 图片服务商。
     *
     * @param productId 商品主键
     * @param slotEntity 图位实体
     * @param jobEntity 任务实体
     * @param providerEntity AI 服务商实体
     * @param modelEntity AI 模型实体
     * @return 上游生成结果
     */
    private Chatgpt2apiImageTaskResult executeSupportedImageProvider(
        Long productId,
        ProductImageSlotEntity slotEntity,
        ImageGenerationJobEntity jobEntity,
        AiProviderEntity providerEntity,
        AiModelEntity modelEntity
    ) {
        String providerCode = defaultIfBlank(providerEntity.getProviderCode(), "").toLowerCase();
        String providerType = defaultIfBlank(providerEntity.getProviderType(), "").toLowerCase();
        if (providerCode.contains("chatgpt2api") || providerType.contains("chatgpt2api")) {
            return executeChatgpt2apiImageTask(productId, slotEntity, jobEntity, providerEntity, modelEntity);
        }
        throw new BizException("暂未支持该 AI 提供商的自动生图执行");
    }

    /**
     * 调用 chatgpt2api 图片任务接口执行生图。
     *
     * @param productId 商品主键
     * @param slotEntity 图位实体
     * @param jobEntity 任务实体
     * @param providerEntity AI 服务商实体
     * @param modelEntity AI 模型实体
     * @return 上游图片任务结果
     */
    private Chatgpt2apiImageTaskResult executeChatgpt2apiImageTask(
        Long productId,
        ProductImageSlotEntity slotEntity,
        ImageGenerationJobEntity jobEntity,
        AiProviderEntity providerEntity,
        AiModelEntity modelEntity
    ) {
        String generationMode = defaultIfBlank(jobEntity.getGenerationMode(), "text_to_image");
        boolean imageToImage = "image_to_image".equalsIgnoreCase(generationMode);
        List<String> sourceImageUrls = imageToImage ? resolveReferenceImageUrls(slotEntity.getId(), productId) : Collections.emptyList();
        if (imageToImage && sourceImageUrls.isEmpty()) {
            throw new BizException("图生图模式至少需要一张参考图");
        }

        String endpointPath = imageToImage ? "edits" : "generations";
        String endpoint = buildChatgpt2apiRootUrl(providerEntity.getBaseUrl()) + "/api/image-tasks/" + endpointPath;
        String clientTaskId = "ozon-workbench-" + jobEntity.getId() + "-" + UUID.randomUUID();

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("client_task_id", clientTaskId);
        payload.put("prompt", jobEntity.getPromptText());
        payload.put("model", modelEntity.getModelCode());
        payload.put("size", resolveImageTaskSize(slotEntity));
        if (imageToImage) {
            payload.put("images", sourceImageUrls.stream()
                .map(url -> Map.of("image_url", url))
                .toList());
        }
        mergeRawRequestPayload(payload, jobEntity.getRequestPayloadJson());

        JsonNode createResponse = performJsonRequest(
            endpoint,
            "POST",
            providerEntity.getApiKey(),
            payload,
            providerEntity.getTimeoutSeconds()
        );
        JsonNode taskNode = pollChatgpt2apiTask(clientTaskId, providerEntity);
        List<GeneratedImageResultItem> results = extractImageResultsFromTask(taskNode, jobEntity.getPromptText());
        if (results.isEmpty()) {
            throw new BizException("上游服务未返回结果图地址");
        }
        return new Chatgpt2apiImageTaskResult(
            results,
            createResponse,
            taskNode
        );
    }

    /**
     * 轮询 chatgpt2api 图片任务结果，直到成功、失败或超时。
     *
     * @param clientTaskId 客户端任务标识
     * @param providerEntity AI 服务商实体
     * @return 成功完成后的任务节点
     */
    private JsonNode pollChatgpt2apiTask(String clientTaskId, AiProviderEntity providerEntity) {
        long timeoutMs = resolveTimeoutMs(providerEntity.getTimeoutSeconds());
        long startedAt = System.currentTimeMillis();
        String endpoint = buildChatgpt2apiRootUrl(providerEntity.getBaseUrl()) + "/api/image-tasks?ids=" + clientTaskId;

        while (System.currentTimeMillis() - startedAt < timeoutMs) {
            try {
                Thread.sleep(2000L);
            } catch (InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
                throw new BizException("图片任务轮询被中断");
            }

            JsonNode responseNode = performJsonRequest(
                endpoint,
                "GET",
                providerEntity.getApiKey(),
                null,
                providerEntity.getTimeoutSeconds()
            );
            JsonNode itemsNode = responseNode.path("items");
            if (!itemsNode.isArray()) {
                continue;
            }
            for (JsonNode itemNode : itemsNode) {
                if (!clientTaskId.equals(readTextValue(itemNode, "id"))) {
                    continue;
                }
                String status = defaultIfBlank(readTextValue(itemNode, "status"), "");
                if ("success".equalsIgnoreCase(status)) {
                    return itemNode;
                }
                if ("error".equalsIgnoreCase(status) || "failed".equalsIgnoreCase(status)) {
                    throw new BizException(defaultIfBlank(readTextValue(itemNode, "error"), "图片任务执行失败"));
                }
            }
            long elapsed = System.currentTimeMillis() - startedAt;
            if (elapsed > timeoutMs) {
                break;
            }
        }

        throw new BizException("图片任务执行超时");
    }

    /**
     * 执行一次 JSON 请求并将响应解析为 JsonNode。
     *
     * @param endpoint 请求地址
     * @param method 请求方法
     * @param apiKey 鉴权密钥
     * @param payload 请求体对象
     * @param timeoutSeconds 超时秒数
     * @return 解析后的 JSON 节点
     */
    private JsonNode performJsonRequest(
        String endpoint,
        String method,
        String apiKey,
        Object payload,
        Integer timeoutSeconds
    ) {
        try {
            HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(resolveTimeoutMs(timeoutSeconds)))
                .build();
            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .timeout(Duration.ofMillis(resolveTimeoutMs(timeoutSeconds)))
                .header("Accept", "application/json");
            if (StringUtils.isNotBlank(apiKey)) {
                requestBuilder.header("Authorization", "Bearer " + apiKey.trim());
            }

            if ("POST".equalsIgnoreCase(method)) {
                requestBuilder.header("Content-Type", "application/json");
                requestBuilder.POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(payload)));
            } else {
                requestBuilder.GET();
            }

            HttpResponse<String> response = client.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString());
            JsonNode responseNode = parseJsonSafely(response.body());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                String providerError = extractProviderError(responseNode);
                throw new BizException(defaultIfBlank(providerError, "上游服务请求失败，HTTP " + response.statusCode()));
            }
            return responseNode;
        } catch (JsonProcessingException exception) {
            throw new BizException("请求参数序列化失败");
        } catch (IOException exception) {
            throw new BizException(defaultIfBlank(exception.getMessage(), "请求上游服务失败"));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new BizException("请求上游服务时被中断");
        }
    }

    /**
     * 安全解析上游返回 JSON。
     *
     * @param body 响应正文
     * @return JSON 节点
     */
    private JsonNode parseJsonSafely(String body) {
        try {
            return objectMapper.readTree(defaultIfBlank(body, "{}"));
        } catch (JsonProcessingException exception) {
            throw new BizException("上游服务返回了无法解析的 JSON");
        }
    }

    /**
     * 解析图生图参考图地址列表。\n     *\n     * @param slotId 图位主键
     * @param productId 商品主键
     * @return 可用于上游接口的图片地址列表
     */
    private List<String> resolveReferenceImageUrls(Long slotId, Long productId) {
        List<ProductImageSlotReferenceEntity> referenceEntities = productImageSlotReferenceMapper.selectList(
            Wrappers.lambdaQuery(ProductImageSlotReferenceEntity.class)
                .eq(ProductImageSlotReferenceEntity::getProductImageSlotId, slotId)
                .orderByAsc(ProductImageSlotReferenceEntity::getSortOrder)
                .orderByAsc(ProductImageSlotReferenceEntity::getId)
        );
        if (referenceEntities.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> imageIds = referenceEntities.stream()
            .map(ProductImageSlotReferenceEntity::getProductImageId)
            .filter(Objects::nonNull)
            .distinct()
            .toList();
        if (imageIds.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, ProductImageEntity> imageMap = productImageMapper.selectList(
                Wrappers.lambdaQuery(ProductImageEntity.class)
                    .eq(ProductImageEntity::getProductId, productId)
                    .in(ProductImageEntity::getId, imageIds)
            ).stream()
            .collect(Collectors.toMap(ProductImageEntity::getId, Function.identity(), (left, right) -> left));

        List<String> urls = new ArrayList<>();
        for (ProductImageSlotReferenceEntity referenceEntity : referenceEntities) {
            ProductImageEntity imageEntity = imageMap.get(referenceEntity.getProductImageId());
            if (imageEntity == null) {
                continue;
            }
            String imageUrl = StringUtils.isNotBlank(imageEntity.getStorageUrl())
                ? imageEntity.getStorageUrl().trim()
                : defaultIfBlank(imageEntity.getSourceImageUrl(), "").trim();
            if (StringUtils.isNotBlank(imageUrl)) {
                urls.add(imageUrl);
            }
        }
        return urls;
    }

    /**
     * 将前端自定义的原始 JSON 请求体合并进最终请求。\n     *\n     * @param payload 目标请求体
     * @param requestPayloadJson 原始 JSON 文本
     */
    private void mergeRawRequestPayload(Map<String, Object> payload, String requestPayloadJson) {
        if (StringUtils.isBlank(requestPayloadJson)) {
            return;
        }
        try {
            Map<String, Object> rawPayload = objectMapper.readValue(requestPayloadJson, new TypeReference<>() {
            });
            payload.putAll(rawPayload);
        } catch (JsonProcessingException exception) {
            throw new BizException("原始请求 JSON 不是合法的对象结构");
        }
    }

    /**
     * 构建 chatgpt2api 的根地址。\n     *\n     * @param baseUrl 服务商基础地址
     * @return 去掉结尾斜杠和 /v1 的根地址
     */
    private String buildChatgpt2apiRootUrl(String baseUrl) {
        String normalized = defaultIfBlank(baseUrl, "").trim();
        if (StringUtils.isBlank(normalized)) {
            throw new BizException("AI 服务商未配置接口地址");
        }
        return normalized.replaceAll("/+$", "").replaceAll("/v1$", "");
    }

    /**
     * 解析图位使用的默认图片比例。\n     *\n     * @param slotEntity 图位实体
     * @return 上游图片接口可识别的比例值
     */
    private String resolveImageTaskSize(ProductImageSlotEntity slotEntity) {
        if (slotEntity == null || slotEntity.getSlotDefinitionId() == null) {
            return "3:4";
        }
        ImageSlotDefinitionEntity definitionEntity = imageSlotDefinitionMapper.selectById(slotEntity.getSlotDefinitionId());
        String ratio = definitionEntity == null ? "" : defaultIfBlank(definitionEntity.getDefaultRatio(), "").trim();
        return StringUtils.isBlank(ratio) ? "3:4" : ratio;
    }

    /**
     * 解析任务应使用的服务商主键。\n     *\n     * @param jobEntity 任务实体
     * @param modelEntity 模型实体
     * @return 服务商主键
     */
    private Long resolveProviderId(ImageGenerationJobEntity jobEntity, AiModelEntity modelEntity) {
        if (jobEntity.getProviderId() != null) {
            return jobEntity.getProviderId();
        }
        if (modelEntity != null && modelEntity.getProviderId() != null) {
            return modelEntity.getProviderId();
        }
        throw new BizException("图片生成任务未指定 AI 服务商");
    }

    /**
     * 查询 AI 服务商，查不到则抛业务异常。\n     *\n     * @param providerId 服务商主键
     * @return AI 服务商实体
     */
    private AiProviderEntity getAiProviderOrThrow(Long providerId) {
        if (providerId == null) {
            throw new BizException("图片生成任务未指定 AI 服务商");
        }
        AiProviderEntity entity = aiProviderMapper.selectById(providerId);
        if (entity == null || !Objects.equals(entity.getIsEnabled(), 1)) {
            throw new BizException("AI 服务商不存在或未启用");
        }
        return entity;
    }

    /**
     * 查询 AI 模型，查不到则抛业务异常。\n     *\n     * @param modelId 模型主键
     * @return AI 模型实体
     */
    private AiModelEntity getAiModelOrThrow(Long modelId) {
        if (modelId == null) {
            throw new BizException("图片生成任务未指定 AI 模型");
        }
        AiModelEntity entity = aiModelMapper.selectById(modelId);
        if (entity == null || !Objects.equals(entity.getIsEnabled(), 1)) {
            throw new BizException("AI 模型不存在或未启用");
        }
        return entity;
    }

    /**
     * 从上游任务节点中提取结果图地址。\n     *\n     * @param taskNode 上游任务节点
     * @return 结果图地址
     */
    private List<GeneratedImageResultItem> extractImageResultsFromTask(JsonNode taskNode, String defaultPromptText) {
        List<GeneratedImageResultItem> results = new ArrayList<>();
        JsonNode imagesNode = taskNode.path("images");
        if (imagesNode.isArray()) {
            int index = 0;
            for (JsonNode imageNode : imagesNode) {
                String imageUrl = readTextValue(imageNode, "url");
                if (StringUtils.isBlank(imageUrl)) {
                    imageUrl = readTextValue(imageNode, "image_url");
                }
                if (StringUtils.isNotBlank(imageUrl)) {
                    results.add(buildGeneratedImageResultItem(imageNode, imageUrl, defaultPromptText, index == 0 ? 1 : 0));
                    index++;
                }
            }
        }
        JsonNode dataNode = taskNode.path("data");
        if (dataNode.isArray()) {
            int index = results.isEmpty() ? 0 : results.size();
            for (JsonNode imageNode : dataNode) {
                String imageUrl = readTextValue(imageNode, "url");
                if (StringUtils.isBlank(imageUrl)) {
                    imageUrl = readTextValue(imageNode, "image_url");
                }
                if (StringUtils.isNotBlank(imageUrl)) {
                    results.add(buildGeneratedImageResultItem(imageNode, imageUrl, defaultPromptText, index == 0 ? 1 : 0));
                    index++;
                }
            }
        }
        String singleUrl = readTextValue(taskNode, "result_image_url");
        if (StringUtils.isNotBlank(singleUrl) && results.stream().noneMatch(item -> singleUrl.equals(item.resultImageUrl()))) {
            results.add(buildGeneratedImageResultItem(taskNode, singleUrl, defaultPromptText, results.isEmpty() ? 1 : 0));
        }
        return results;
    }

    /**
     * 组装单张生成结果图信息。\n     *\n     * @param sourceNode 上游图片节点
     * @param imageUrl 图片地址
     * @param defaultPromptText 默认提示词
     * @param isSelected 是否默认选中
     * @return 结果图信息
     */
    private GeneratedImageResultItem buildGeneratedImageResultItem(
        JsonNode sourceNode,
        String imageUrl,
        String defaultPromptText,
        Integer isSelected
    ) {
        String revisedPrompt = readTextValue(sourceNode, "revised_prompt");
        if (StringUtils.isBlank(revisedPrompt)) {
            revisedPrompt = defaultPromptText;
        }
        return new GeneratedImageResultItem(
            imageUrl,
            revisedPrompt,
            readIntegerValue(sourceNode, "width"),
            readIntegerValue(sourceNode, "height"),
            readLongValue(sourceNode, "file_size"),
            isSelected
        );
    }

    /**
     * 提取上游错误信息。\n     *\n     * @param responseNode 上游响应节点
     * @return 可读错误文本
     */
    private String extractProviderError(JsonNode responseNode) {
        String[] fieldNames = new String[]{"error", "message", "detail"};
        for (String fieldName : fieldNames) {
            String text = readTextValue(responseNode, fieldName);
            if (StringUtils.isNotBlank(text)) {
                return text;
            }
        }
        JsonNode errorNode = responseNode.path("error");
        if (errorNode.isObject()) {
            String nestedMessage = readTextValue(errorNode, "message");
            if (StringUtils.isNotBlank(nestedMessage)) {
                return nestedMessage;
            }
        }
        return "";
    }

    /**
     * 读取文本字段值。\n     *\n     * @param node JSON 节点
     * @param fieldName 字段名
     * @return 文本值
     */
    private String readTextValue(JsonNode node, String fieldName) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return "";
        }
        JsonNode targetNode = node.path(fieldName);
        return targetNode.isMissingNode() || targetNode.isNull() ? "" : targetNode.asText("");
    }

    /**
     * 读取整数值字段。\n     *\n     * @param node JSON 节点
     * @param fieldName 字段名
     * @return 整数值
     */
    private Integer readIntegerValue(JsonNode node, String fieldName) {
        JsonNode targetNode = node.path(fieldName);
        return targetNode.isInt() || targetNode.isLong() ? targetNode.asInt() : null;
    }

    /**
     * 读取长整型字段值。\n     *\n     * @param node JSON 节点
     * @param fieldName 字段名
     * @return 长整型值
     */
    private Long readLongValue(JsonNode node, String fieldName) {
        JsonNode targetNode = node.path(fieldName);
        return targetNode.isIntegralNumber() ? targetNode.asLong() : null;
    }

    /**
     * 解析超时时间，未配置时默认 120 秒。\n     *\n     * @param timeoutSeconds 超时秒数
     * @return 毫秒值
     */
    private long resolveTimeoutMs(Integer timeoutSeconds) {
        int safeSeconds = timeoutSeconds == null || timeoutSeconds <= 0 ? 120 : timeoutSeconds;
        return safeSeconds * 1000L;
    }

    /**
     * 截断错误信息，避免数据库字段过长。\n     *\n     * @param message 原始错误信息
     * @return 截断后的错误信息
     */
    private String truncateErrorMessage(String message) {
        String safeMessage = defaultIfBlank(message, "图片生成任务执行失败");
        return safeMessage.length() <= 500 ? safeMessage : safeMessage.substring(0, 500);
    }

    /**
     * chatgpt2api 图片任务结果。\n     *\n     * @param resultImageUrl 结果图地址
     * @param revisedPrompt 修订后的提示词
     * @param width 图片宽度
     * @param height 图片高度
     * @param fileSize 文件大小
     * @param submittedTask 创建任务响应
     * @param finalTask 最终轮询任务结果
     */
    private record Chatgpt2apiImageTaskResult(
        List<GeneratedImageResultItem> results,
        JsonNode submittedTask,
        JsonNode finalTask
    ) {
    }

    /**
     * 单张生成结果图信息。\n     *\n     * @param resultImageUrl 结果图地址
     * @param revisedPrompt 修订后的提示词
     * @param width 图片宽度
     * @param height 图片高度
     * @param fileSize 文件大小
     * @param isSelected 是否默认选中
     */
    private record GeneratedImageResultItem(
        String resultImageUrl,
        String revisedPrompt,
        Integer width,
        Integer height,
        Long fileSize,
        Integer isSelected
    ) {
    }

    /**
     * 文案候选生成结果。\n     *\n     * @param languageCode 语言编码
     * @param contentText 生成正文
     * @param contentTextTranslated 生成译文
     * @param promptTemplateId 提示词模板主键
     * @param providerId AI 服务商主键
     * @param modelId AI 模型主键
     */
    private record GeneratedTextCandidate(
        String languageCode,
        String contentText,
        String contentTextTranslated,
        Long promptTemplateId,
        Long providerId,
        Long modelId
    ) {
    }

    /**
     * 上游文案接口返回结果。\n     *\n     * @param contentText 生成正文
     * @param translatedText 译文内容
     */
    private record GeneratedTextResult(
        String contentText,
        String translatedText
    ) {
    }

    /**
     * 批量保存商品事实字段值，并刷新完成率。\n     *\n     * @param productId 商品主键
     * @param request 字段值批量保存请求
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchSaveFieldValues(Long productId, BatchSaveProductFieldValuesRequest request) {
        ProductWorkspaceEntity workspace = getOrCreateWorkspace(productId);
        Map<Long, ProductFieldValueEntity> existingMap = productFieldValueMapper.selectList(
                Wrappers.lambdaQuery(ProductFieldValueEntity.class)
                    .eq(ProductFieldValueEntity::getWorkspaceId, workspace.getId())
            ).stream()
            .collect(Collectors.toMap(ProductFieldValueEntity::getFieldDefinitionId, Function.identity()));

        for (ProductFieldValueSaveItem item : request.getItems()) {
            ProductFieldValueEntity entity = existingMap.getOrDefault(item.getFieldDefinitionId(), new ProductFieldValueEntity()
                .setProductId(productId)
                .setWorkspaceId(workspace.getId())
                .setFieldDefinitionId(item.getFieldDefinitionId()));

            entity.setValueType(item.getValueType());
            entity.setRawTextValue(item.getRawTextValue());
            entity.setNormalizedTextValue(item.getNormalizedTextValue());
            entity.setNumberValue(item.getNumberValue());
            entity.setBooleanValue(item.getBooleanValue());
            entity.setJsonValue(StringUtils.isBlank(item.getJsonValue()) ? null : item.getJsonValue());
            entity.setSelectedOptionIdsJson(StringUtils.isBlank(item.getSelectedOptionIdsJson()) ? null : item.getSelectedOptionIdsJson());
            entity.setSourceType(item.getSourceType() == null ? "manual" : item.getSourceType());
            entity.setConfirmStatus(item.getConfirmStatus() == null ? "confirmed" : item.getConfirmStatus());
            entity.setConfirmedBy("system");
            entity.setConfirmedAt(LocalDateTime.now());

            if (entity.getId() == null) {
                productFieldValueMapper.insert(entity);
            } else {
                productFieldValueMapper.updateById(entity);
            }
        }

        refreshWorkspaceCompletion(workspace);
    }

    /**
     * 执行一次文案生成任务，并组装为候选结果。\n     *\n     * @param productId 商品主键
     * @param workspace 工作台实体
     * @param targetObjectType 目标对象类型
     * @param request AI 文案生成请求
     * @return 生成后的文案候选结果
     */
    private GeneratedTextCandidate generateTextCandidate(
        Long productId,
        ProductWorkspaceEntity workspace,
        String targetObjectType,
        GenerateContentCandidateRequest request
    ) {
        SourceProductEntity productEntity = sourceProductMapper.selectById(productId);
        if (productEntity == null) {
            throw new BizException("商品不存在");
        }

        PromptTemplateEntity templateEntity = getPromptTemplateOrThrow(request.getPromptTemplateId(), targetObjectType);
        PromptTemplateVersionEntity versionEntity = getCurrentPromptTemplateVersionOrThrow(templateEntity.getId());
        AiModelEntity modelEntity = getTextAiModelOrThrow(request.getModelId(), versionEntity.getDefaultModelId());
        AiProviderEntity providerEntity = getAiProviderOrThrow(resolveContentProviderId(request.getProviderId(), modelEntity));

        String promptText = buildContentPrompt(productEntity, workspace, targetObjectType, request, templateEntity, versionEntity);
        GeneratedTextResult generatedTextResult = executeSupportedTextProvider(providerEntity, modelEntity, promptText);
        return new GeneratedTextCandidate(
            defaultIfBlank(request.getLanguageCode(), "ru"),
            generatedTextResult.contentText(),
            generatedTextResult.translatedText(),
            templateEntity.getId(),
            providerEntity.getId(),
            modelEntity.getId()
        );
    }

    /**
     * 构建文案生成最终提示词。\n     *\n     * @param productEntity 商品实体
     * @param workspace 工作台实体
     * @param targetObjectType 目标对象类型
     * @param request AI 文案生成请求
     * @param templateEntity 提示词模板主实体
     * @param versionEntity 提示词模板当前版本实体
     * @return 最终提示词正文
     */
    private String buildContentPrompt(
        SourceProductEntity productEntity,
        ProductWorkspaceEntity workspace,
        String targetObjectType,
        GenerateContentCandidateRequest request,
        PromptTemplateEntity templateEntity,
        PromptTemplateVersionEntity versionEntity
    ) {
        Map<String, String> context = buildContentContextMap(productEntity, workspace, request, targetObjectType);
        String templateContent = defaultIfBlank(versionEntity.getContentText(), "");
        String renderedTemplate = renderPromptTemplate(templateContent, context).trim();
        if (StringUtils.isBlank(renderedTemplate)) {
            renderedTemplate = buildFallbackContentPrompt(context, targetObjectType);
        }
        if (StringUtils.isNotBlank(request.getExtraInstruction())) {
            renderedTemplate = renderedTemplate + "\\n\\n补充要求：\\n" + request.getExtraInstruction().trim();
        }
        return renderedTemplate;
    }

    /**
     * 构建文案生成上下文字典。\n     *\n     * @param productEntity 商品实体
     * @param workspace 工作台实体
     * @param request AI 文案生成请求
     * @param targetObjectType 目标对象类型
     * @return 上下文键值对
     */
    private Map<String, String> buildContentContextMap(
        SourceProductEntity productEntity,
        ProductWorkspaceEntity workspace,
        GenerateContentCandidateRequest request,
        String targetObjectType
    ) {
        Map<String, String> context = new LinkedHashMap<>();
        context.put("target_object_type", targetObjectType);
        context.put("language_code", defaultIfBlank(request.getLanguageCode(), "ru"));
        context.put("product_title", defaultIfBlank(productEntity.getTitleCn(), ""));
        context.put("source_product_id", defaultIfBlank(productEntity.getSourceProductId(), ""));
        context.put("shop_name", defaultIfBlank(productEntity.getShopName(), ""));
        context.put("display_price", defaultIfBlank(productEntity.getDisplayPrice(), ""));
        context.put("currency", defaultIfBlank(productEntity.getCurrency(), ""));
        context.put("selected_sku", resolveSelectedSkuDisplayText(productEntity.getId(), workspace.getSelectedSkuId()));
        context.put("confirmed_fields", buildConfirmedFieldSummary(workspace.getId()));
        context.put("product_attributes", buildProductAttributeSummary(productEntity.getId()));
        context.put("selected_category_id", workspace.getSelectedOzonCategoryId() == null ? "" : String.valueOf(workspace.getSelectedOzonCategoryId()));
        context.put("extra_instruction", defaultIfBlank(request.getExtraInstruction(), ""));
        if (request.getDynamicVariables() != null && !request.getDynamicVariables().isEmpty()) {
            context.putAll(request.getDynamicVariables());
        }
        return context;
    }

    /**
     * 当模板为空时，构建一份保守的默认提示词。\n     *\n     * @param context 文案上下文
     * @param targetObjectType 目标对象类型
     * @return 兜底提示词
     */
    private String buildFallbackContentPrompt(Map<String, String> context, String targetObjectType) {
        String targetLabel = "product_title".equals(targetObjectType) ? "Ozon 商品标题" : "Ozon 商品简介";
        return "请基于以下商品真实信息，生成一版" + targetLabel + "。\n"
            + "要求：只使用已提供的事实，不要编造未确认信息；语言使用 " + context.get("language_code") + "。\n\n"
            + "商品标题：" + context.get("product_title") + "\n"
            + "当前 SKU：" + context.get("selected_sku") + "\n"
            + "已确认字段：\n" + context.get("confirmed_fields") + "\n\n"
            + "商品属性：\n" + context.get("product_attributes");
    }

    /**
     * 将模板中的占位符替换为实际上下文。\n     *\n     * @param template 模板正文
     * @param context 上下文键值对
     * @return 渲染后的提示词
     */
    private String renderPromptTemplate(String template, Map<String, String> context) {
        String rendered = defaultIfBlank(template, "");
        for (Map.Entry<String, String> entry : context.entrySet()) {
            rendered = rendered.replace("{{" + entry.getKey() + "}}", defaultIfBlank(entry.getValue(), ""));
        }
        return rendered;
    }

    /**
     * 汇总当前商品已确认的事实字段。\n     *\n     * @param workspaceId 工作台主键
     * @return 多行文本摘要
     */
    private String buildConfirmedFieldSummary(Long workspaceId) {
        List<ProductFieldValueEntity> valueEntities = productFieldValueMapper.selectList(
            Wrappers.lambdaQuery(ProductFieldValueEntity.class)
                .eq(ProductFieldValueEntity::getWorkspaceId, workspaceId)
                .orderByAsc(ProductFieldValueEntity::getFieldDefinitionId)
        );
        if (valueEntities.isEmpty()) {
            return "暂无已确认字段";
        }
        List<Long> fieldIds = valueEntities.stream().map(ProductFieldValueEntity::getFieldDefinitionId).distinct().toList();
        Map<Long, FieldDefinitionEntity> fieldMap = fieldDefinitionMapper.selectList(
                Wrappers.lambdaQuery(FieldDefinitionEntity.class)
                    .in(FieldDefinitionEntity::getId, fieldIds)
            ).stream()
            .collect(Collectors.toMap(FieldDefinitionEntity::getId, Function.identity(), (left, right) -> left));
        List<Long> optionIds = valueEntities.stream()
            .map(ProductFieldValueEntity::getSelectedOptionIdsJson)
            .filter(StringUtils::isNotBlank)
            .flatMap(json -> parseOptionIds(json).stream())
            .distinct()
            .toList();
        Map<Long, FieldOptionEntity> optionMap = optionIds.isEmpty() ? Map.of() : fieldOptionMapper.selectList(
                Wrappers.lambdaQuery(FieldOptionEntity.class)
                    .in(FieldOptionEntity::getId, optionIds)
            ).stream()
            .collect(Collectors.toMap(FieldOptionEntity::getId, Function.identity(), (left, right) -> left));

        List<String> lines = new ArrayList<>();
        for (ProductFieldValueEntity valueEntity : valueEntities) {
            FieldDefinitionEntity fieldDefinitionEntity = fieldMap.get(valueEntity.getFieldDefinitionId());
            if (fieldDefinitionEntity == null) {
                continue;
            }
            String displayValue = resolveFieldValueDisplayText(valueEntity, optionMap);
            if (StringUtils.isBlank(displayValue)) {
                continue;
            }
            lines.add(fieldDefinitionEntity.getFieldName() + "：" + displayValue);
        }
        return lines.isEmpty() ? "暂无已确认字段" : String.join("\n", lines);
    }

    /**
     * 汇总当前商品的原始属性信息。\n     *\n     * @param productId 商品主键
     * @return 多行文本摘要
     */
    private String buildProductAttributeSummary(Long productId) {
        List<ProductAttributeEntity> attributeEntities = productAttributeMapper.selectList(
            Wrappers.lambdaQuery(ProductAttributeEntity.class)
                .eq(ProductAttributeEntity::getProductId, productId)
                .orderByAsc(ProductAttributeEntity::getSortOrder)
                .orderByAsc(ProductAttributeEntity::getId)
        );
        if (attributeEntities.isEmpty()) {
            return "暂无商品属性";
        }
        return attributeEntities.stream()
            .map(item -> defaultIfBlank(item.getAttrName(), "属性") + "：" + defaultIfBlank(item.getAttrValue(), ""))
            .collect(Collectors.joining("\n"));
    }

    /**
     * 解析当前选中 SKU 的展示文本。\n     *\n     * @param productId 商品主键
     * @param selectedSkuId 选中的 SKU 主键
     * @return SKU 展示文本
     */
    private String resolveSelectedSkuDisplayText(Long productId, Long selectedSkuId) {
        if (selectedSkuId == null) {
            return "未选择 SKU";
        }
        ProductSkuEntity skuEntity = productSkuMapper.selectOne(
            Wrappers.lambdaQuery(ProductSkuEntity.class)
                .eq(ProductSkuEntity::getProductId, productId)
                .eq(ProductSkuEntity::getId, selectedSkuId)
                .last("limit 1")
        );
        return skuEntity == null ? "未选择 SKU" : defaultIfBlank(skuEntity.getSkuName(), "未命名 SKU");
    }

    /**
     * 执行受支持的文案生成服务商。\n     *\n     * @param providerEntity AI 服务商实体
     * @param modelEntity AI 模型实体
     * @param promptText 最终提示词
     * @return 生成结果
     */
    private GeneratedTextResult executeSupportedTextProvider(
        AiProviderEntity providerEntity,
        AiModelEntity modelEntity,
        String promptText
    ) {
        String providerCode = defaultIfBlank(providerEntity.getProviderCode(), "").toLowerCase();
        String providerType = defaultIfBlank(providerEntity.getProviderType(), "").toLowerCase();
        if (providerCode.contains("chatgpt2api") || providerType.contains("chatgpt2api") || providerCode.contains("openai") || providerType.contains("openai")) {
            return executeOpenAiCompatibleTextTask(providerEntity, modelEntity, promptText);
        }
        throw new BizException("暂未支持该 AI 提供商的自动文案执行");
    }

    /**
     * 执行 OpenAI 兼容的文本生成接口。\n     *\n     * @param providerEntity AI 服务商实体
     * @param modelEntity AI 模型实体
     * @param promptText 最终提示词
     * @return 生成结果
     */
    private GeneratedTextResult executeOpenAiCompatibleTextTask(
        AiProviderEntity providerEntity,
        AiModelEntity modelEntity,
        String promptText
    ) {
        String endpoint = buildOpenAiCompatibleTextEndpoint(providerEntity.getBaseUrl());
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("model", modelEntity.getModelCode());
        payload.put("messages", List.of(Map.of("role", "user", "content", promptText)));
        payload.put("temperature", 0.7);

        JsonNode responseNode = performJsonRequest(
            endpoint,
            "POST",
            providerEntity.getApiKey(),
            payload,
            providerEntity.getTimeoutSeconds()
        );
        String contentText = extractTextContentFromChatResponse(responseNode);
        if (StringUtils.isBlank(contentText)) {
            throw new BizException("上游服务未返回可用文案内容");
        }
        return new GeneratedTextResult(contentText.trim(), "");
    }

    /**
     * 构建 OpenAI 兼容文本生成接口地址。\n     *\n     * @param baseUrl 服务商基础地址
     * @return 文本生成接口地址
     */
    private String buildOpenAiCompatibleTextEndpoint(String baseUrl) {
        String normalized = defaultIfBlank(baseUrl, "").trim().replaceAll("/+$", "");
        if (StringUtils.isBlank(normalized)) {
            throw new BizException("AI 服务商未配置接口地址");
        }
        if (!normalized.endsWith("/v1")) {
            normalized = normalized + "/v1";
        }
        return normalized + "/chat/completions";
    }

    /**
     * 从 OpenAI 兼容响应里提取文本内容。\n     *\n     * @param responseNode 响应 JSON
     * @return 文本结果
     */
    private String extractTextContentFromChatResponse(JsonNode responseNode) {
        JsonNode choicesNode = responseNode.path("choices");
        if (!choicesNode.isArray() || choicesNode.isEmpty()) {
            return "";
        }
        JsonNode contentNode = choicesNode.get(0).path("message").path("content");
        if (contentNode.isTextual()) {
            return contentNode.asText("");
        }
        if (contentNode.isArray()) {
            StringBuilder builder = new StringBuilder();
            for (JsonNode itemNode : contentNode) {
                String textValue = readTextValue(itemNode, "text");
                if (StringUtils.isNotBlank(textValue)) {
                    if (!builder.isEmpty()) {
                        builder.append('\n');
                    }
                    builder.append(textValue.trim());
                }
            }
            return builder.toString();
        }
        return "";
    }

    /**
     * 查询提示词模板，查不到或不匹配目标对象时抛业务异常。\n     *\n     * @param templateId 模板主键
     * @param targetObjectType 目标对象类型
     * @return 提示词模板实体
     */
    private PromptTemplateEntity getPromptTemplateOrThrow(Long templateId, String targetObjectType) {
        if (templateId == null) {
            throw new BizException("请先选择提示词模板");
        }
        PromptTemplateEntity entity = promptTemplateMapper.selectById(templateId);
        if (entity == null || !Objects.equals(entity.getIsEnabled(), 1)) {
            throw new BizException("提示词模板不存在或未启用");
        }
        String templateType = defaultIfBlank(entity.getTemplateType(), "").toLowerCase();
        String actualTargetType = defaultIfBlank(entity.getTargetObjectType(), "").toLowerCase();
        if (!templateType.contains("content") || !actualTargetType.contains(targetObjectType.toLowerCase())) {
            throw new BizException("提示词模板与当前生成对象不匹配");
        }
        return entity;
    }

    /**
     * 查询提示词模板当前版本。\n     *\n     * @param templateId 模板主键
     * @return 当前版本实体
     */
    private PromptTemplateVersionEntity getCurrentPromptTemplateVersionOrThrow(Long templateId) {
        PromptTemplateVersionEntity entity = promptTemplateVersionMapper.selectOne(
            Wrappers.lambdaQuery(PromptTemplateVersionEntity.class)
                .eq(PromptTemplateVersionEntity::getTemplateId, templateId)
                .eq(PromptTemplateVersionEntity::getIsCurrent, 1)
                .orderByDesc(PromptTemplateVersionEntity::getVersionNo)
                .last("limit 1")
        );
        if (entity == null) {
            throw new BizException("提示词模板还没有可用版本");
        }
        return entity;
    }

    /**
     * 解析文案生成应使用的 AI 服务商主键。\n     *\n     * @param providerId 显式传入的服务商主键
     * @param modelEntity 模型实体
     * @return 服务商主键
     */
    private Long resolveContentProviderId(Long providerId, AiModelEntity modelEntity) {
        if (providerId != null) {
            return providerId;
        }
        if (modelEntity != null && modelEntity.getProviderId() != null) {
            return modelEntity.getProviderId();
        }
        throw new BizException("文案生成任务未指定 AI 服务商");
    }

    /**
     * 查询文案生成模型。\n     *\n     * @param modelId 显式传入的模型主键
     * @param defaultModelId 模板默认模型主键
     * @return AI 模型实体
     */
    private AiModelEntity getTextAiModelOrThrow(Long modelId, Long defaultModelId) {
        Long actualModelId = modelId == null ? defaultModelId : modelId;
        if (actualModelId == null) {
            throw new BizException("请先选择 AI 模型");
        }
        AiModelEntity entity = aiModelMapper.selectById(actualModelId);
        String capabilityType = defaultIfBlank(entity.getCapabilityType(), "").toLowerCase();
        String outputMode = defaultIfBlank(entity.getOutputMode(), "").toLowerCase();
        if (!capabilityType.contains("text") && !outputMode.contains("text")) {
            throw new BizException("当前模型不支持文案生成");
        }
        return entity;
    }

    /**
     * 将字段选项 JSON 解析为主键列表。\n     *\n     * @param selectedOptionIdsJson 选项 JSON 文本
     * @return 选项主键列表
     */
    private List<Long> parseOptionIds(String selectedOptionIdsJson) {
        if (StringUtils.isBlank(selectedOptionIdsJson)) {
            return List.of();
        }
        try {
            List<Long> ids = objectMapper.readValue(selectedOptionIdsJson, new TypeReference<List<Long>>() {
            });
            return ids == null ? List.of() : ids.stream().filter(Objects::nonNull).toList();
        } catch (JsonProcessingException exception) {
            return List.of();
        }
    }

    /**
     * 将字段值实体解析为展示文本。\n     *\n     * @param valueEntity 字段值实体
     * @param optionMap 字段选项映射
     * @return 展示文本
     */
    private String resolveFieldValueDisplayText(ProductFieldValueEntity valueEntity, Map<Long, FieldOptionEntity> optionMap) {
        if (valueEntity == null) {
            return "";
        }
        if (StringUtils.isNotBlank(valueEntity.getNormalizedTextValue())) {
            return valueEntity.getNormalizedTextValue().trim();
        }
        if (StringUtils.isNotBlank(valueEntity.getRawTextValue())) {
            return valueEntity.getRawTextValue().trim();
        }
        if (valueEntity.getNumberValue() != null) {
            return valueEntity.getNumberValue().stripTrailingZeros().toPlainString();
        }
        if (valueEntity.getBooleanValue() != null) {
            return Objects.equals(valueEntity.getBooleanValue(), 1) ? "是" : "否";
        }
        List<Long> optionIds = parseOptionIds(valueEntity.getSelectedOptionIdsJson());
        if (!optionIds.isEmpty()) {
            return optionIds.stream()
                .map(optionMap::get)
                .filter(Objects::nonNull)
                .map(FieldOptionEntity::getOptionName)
                .collect(Collectors.joining("、"));
        }
        return defaultIfBlank(valueEntity.getJsonValue(), "").trim();
    }

    /**
     * 新增标题候选。\n     *\n     * @param productId 商品主键
     * @param request 标题候选创建请求
     * @return 新建的标题候选
     */
    @Transactional(rollbackFor = Exception.class)
    public TitleCandidateVo createTitleCandidate(Long productId, CreateTitleCandidateRequest request) {
        ProductWorkspaceEntity workspace = getOrCreateWorkspace(productId);

        ProductTitleCandidateEntity entity = new ProductTitleCandidateEntity();
        entity.setProductId(productId);
        entity.setWorkspaceId(workspace.getId());
        entity.setLanguageCode(defaultIfBlank(request.getLanguageCode(), "ru"));
        entity.setTitleText(request.getTitleText().trim());
        entity.setTitleTextTranslated(StringUtils.isBlank(request.getTitleTextTranslated()) ? null : request.getTitleTextTranslated().trim());
        entity.setCandidateNo(resolveNextTitleCandidateNo(workspace.getId()));
        entity.setSourceType(defaultIfBlank(request.getSourceType(), "manual"));
        entity.setPromptTemplateId(request.getPromptTemplateId());
        entity.setProviderId(request.getProviderId());
        entity.setModelId(request.getModelId());
        entity.setIsSelected(0);
        entity.setStatus("draft");
        productTitleCandidateMapper.insert(entity);

        workspace.setTitleStatus("generated");
        productWorkspaceMapper.updateById(workspace);
        return toTitleCandidateVo(entity);
    }

    /**
     * 调用 AI 生成标题候选。\n     *\n     * @param productId 商品主键
     * @param request AI 文案生成请求
     * @return 新建的标题候选
     */
    @Transactional(rollbackFor = Exception.class)
    public TitleCandidateVo generateTitleCandidateByAi(Long productId, GenerateContentCandidateRequest request) {
        ProductWorkspaceEntity workspace = getOrCreateWorkspace(productId);
        GeneratedTextCandidate generatedCandidate = generateTextCandidate(productId, workspace, "product_title", request);

        ProductTitleCandidateEntity entity = new ProductTitleCandidateEntity();
        entity.setProductId(productId);
        entity.setWorkspaceId(workspace.getId());
        entity.setLanguageCode(generatedCandidate.languageCode());
        entity.setTitleText(generatedCandidate.contentText());
        entity.setTitleTextTranslated(StringUtils.isBlank(generatedCandidate.contentTextTranslated()) ? null : generatedCandidate.contentTextTranslated());
        entity.setCandidateNo(resolveNextTitleCandidateNo(workspace.getId()));
        entity.setSourceType("ai");
        entity.setPromptTemplateId(generatedCandidate.promptTemplateId());
        entity.setProviderId(generatedCandidate.providerId());
        entity.setModelId(generatedCandidate.modelId());
        entity.setIsSelected(0);
        entity.setStatus("generated");
        productTitleCandidateMapper.insert(entity);

        workspace.setTitleStatus("generated");
        workspace.setLastAiRunAt(LocalDateTime.now());
        productWorkspaceMapper.updateById(workspace);
        return toTitleCandidateVo(entity);
    }

    /**
     * 新增简介候选。\n     *\n     * @param productId 商品主键
     * @param request 简介候选创建请求
     * @return 新建的简介候选
     */
    @Transactional(rollbackFor = Exception.class)
    public DescriptionCandidateVo createDescriptionCandidate(Long productId, CreateDescriptionCandidateRequest request) {
        ProductWorkspaceEntity workspace = getOrCreateWorkspace(productId);

        ProductDescriptionCandidateEntity entity = new ProductDescriptionCandidateEntity();
        entity.setProductId(productId);
        entity.setWorkspaceId(workspace.getId());
        entity.setLanguageCode(defaultIfBlank(request.getLanguageCode(), "ru"));
        entity.setDescriptionText(request.getDescriptionText().trim());
        entity.setDescriptionTextTranslated(StringUtils.isBlank(request.getDescriptionTextTranslated()) ? null : request.getDescriptionTextTranslated().trim());
        entity.setCandidateNo(resolveNextDescriptionCandidateNo(workspace.getId()));
        entity.setSourceType(defaultIfBlank(request.getSourceType(), "manual"));
        entity.setPromptTemplateId(request.getPromptTemplateId());
        entity.setProviderId(request.getProviderId());
        entity.setModelId(request.getModelId());
        entity.setIsSelected(0);
        entity.setStatus("draft");
        productDescriptionCandidateMapper.insert(entity);

        workspace.setDescriptionStatus("generated");
        productWorkspaceMapper.updateById(workspace);
        return toDescriptionCandidateVo(entity);
    }

    /**
     * 调用 AI 生成简介候选。\n     *\n     * @param productId 商品主键
     * @param request AI 文案生成请求
     * @return 新建的简介候选
     */
    @Transactional(rollbackFor = Exception.class)
    public DescriptionCandidateVo generateDescriptionCandidateByAi(Long productId, GenerateContentCandidateRequest request) {
        ProductWorkspaceEntity workspace = getOrCreateWorkspace(productId);
        GeneratedTextCandidate generatedCandidate = generateTextCandidate(productId, workspace, "product_description", request);

        ProductDescriptionCandidateEntity entity = new ProductDescriptionCandidateEntity();
        entity.setProductId(productId);
        entity.setWorkspaceId(workspace.getId());
        entity.setLanguageCode(generatedCandidate.languageCode());
        entity.setDescriptionText(generatedCandidate.contentText());
        entity.setDescriptionTextTranslated(StringUtils.isBlank(generatedCandidate.contentTextTranslated()) ? null : generatedCandidate.contentTextTranslated());
        entity.setCandidateNo(resolveNextDescriptionCandidateNo(workspace.getId()));
        entity.setSourceType("ai");
        entity.setPromptTemplateId(generatedCandidate.promptTemplateId());
        entity.setProviderId(generatedCandidate.providerId());
        entity.setModelId(generatedCandidate.modelId());
        entity.setIsSelected(0);
        entity.setStatus("generated");
        productDescriptionCandidateMapper.insert(entity);

        workspace.setDescriptionStatus("generated");
        workspace.setLastAiRunAt(LocalDateTime.now());
        productWorkspaceMapper.updateById(workspace);
        return toDescriptionCandidateVo(entity);
    }

    /**
     * 选中指定标题候选。\n     *\n     * @param productId 商品主键
     * @param candidateId 标题候选主键
     * @return 最新工作台详情
     */
    @Transactional(rollbackFor = Exception.class)
    public WorkspaceDetailVo selectTitleCandidate(Long productId, Long candidateId) {
        ProductWorkspaceEntity workspace = getOrCreateWorkspace(productId);
        ProductTitleCandidateEntity current = getTitleCandidateOrThrow(workspace.getId(), candidateId);

        productTitleCandidateMapper.update(
            null,
            Wrappers.lambdaUpdate(ProductTitleCandidateEntity.class)
                .eq(ProductTitleCandidateEntity::getWorkspaceId, workspace.getId())
                .set(ProductTitleCandidateEntity::getIsSelected, 0)
        );
        current.setIsSelected(1);
        current.setStatus("selected");
        productTitleCandidateMapper.updateById(current);

        workspace.setTitleStatus("confirmed");
        productWorkspaceMapper.updateById(workspace);
        return getOrInitWorkspaceDetail(productId);
    }

    /**
     * 选中指定简介候选。\n     *\n     * @param productId 商品主键
     * @param candidateId 简介候选主键
     * @return 最新工作台详情
     */
    @Transactional(rollbackFor = Exception.class)
    public WorkspaceDetailVo selectDescriptionCandidate(Long productId, Long candidateId) {
        ProductWorkspaceEntity workspace = getOrCreateWorkspace(productId);
        ProductDescriptionCandidateEntity current = getDescriptionCandidateOrThrow(workspace.getId(), candidateId);

        productDescriptionCandidateMapper.update(
            null,
            Wrappers.lambdaUpdate(ProductDescriptionCandidateEntity.class)
                .eq(ProductDescriptionCandidateEntity::getWorkspaceId, workspace.getId())
                .set(ProductDescriptionCandidateEntity::getIsSelected, 0)
        );
        current.setIsSelected(1);
        current.setStatus("selected");
        productDescriptionCandidateMapper.updateById(current);

        workspace.setDescriptionStatus("confirmed");
        productWorkspaceMapper.updateById(workspace);
        return getOrInitWorkspaceDetail(productId);
    }

    /**
     * 废弃指定标题候选。\n     *\n     * @param productId 商品主键
     * @param candidateId 标题候选主键
     */
    @Transactional(rollbackFor = Exception.class)
    public void discardTitleCandidate(Long productId, Long candidateId) {
        ProductWorkspaceEntity workspace = getOrCreateWorkspace(productId);
        ProductTitleCandidateEntity current = getTitleCandidateOrThrow(workspace.getId(), candidateId);
        current.setIsSelected(0);
        current.setStatus("discarded");
        productTitleCandidateMapper.updateById(current);
        refreshTitleStatus(workspace);
    }

    /**
     * 废弃指定简介候选。\n     *\n     * @param productId 商品主键
     * @param candidateId 简介候选主键
     */
    @Transactional(rollbackFor = Exception.class)
    public void discardDescriptionCandidate(Long productId, Long candidateId) {
        ProductWorkspaceEntity workspace = getOrCreateWorkspace(productId);
        ProductDescriptionCandidateEntity current = getDescriptionCandidateOrThrow(workspace.getId(), candidateId);
        current.setIsSelected(0);
        current.setStatus("discarded");
        productDescriptionCandidateMapper.updateById(current);
        refreshDescriptionStatus(workspace);
    }

    /**
     * 查询工作台，不存在时创建默认工作台。\n     *\n     * @param productId 商品主键
     * @return 工作台实体
     */
    private ProductWorkspaceEntity getOrCreateWorkspace(Long productId) {
        ProductWorkspaceEntity workspace = productWorkspaceMapper.selectOne(
            Wrappers.lambdaQuery(ProductWorkspaceEntity.class)
                .eq(ProductWorkspaceEntity::getProductId, productId)
                .last("limit 1")
        );
        if (workspace != null) {
            return workspace;
        }

        ProductWorkspaceEntity created = new ProductWorkspaceEntity();
        created.setProductId(productId);
        created.setWorkspaceStatus("draft");
        created.setFactCompletionRate(BigDecimal.ZERO);
        created.setTitleStatus("pending");
        created.setDescriptionStatus("pending");
        created.setImageStatus("pending");
        productWorkspaceMapper.insert(created);
        return created;
    }

    /**
     * 为工作台补齐默认图片方案和图位实例。\n     *\n     * @param workspace 工作台实体
     */
    private void ensureImageSchemeAndSlots(ProductWorkspaceEntity workspace) {
        Long schemeId = workspace.getCurrentSchemeId();
        if (schemeId == null) {
            ImageSchemeEntity defaultScheme = imageSchemeMapper.selectOne(
                Wrappers.lambdaQuery(ImageSchemeEntity.class)
                    .eq(ImageSchemeEntity::getIsEnabled, 1)
                    .orderByDesc(ImageSchemeEntity::getIsDefault)
                    .orderByAsc(ImageSchemeEntity::getSortOrder)
                    .orderByAsc(ImageSchemeEntity::getId)
                    .last("limit 1")
            );
            if (defaultScheme == null) {
                return;
            }
            schemeId = defaultScheme.getId();
            workspace.setCurrentSchemeId(schemeId);
            productWorkspaceMapper.updateById(workspace);
        }

        List<ImageSlotDefinitionEntity> slotDefinitions = imageSlotDefinitionMapper.selectList(
            Wrappers.lambdaQuery(ImageSlotDefinitionEntity.class)
                .eq(ImageSlotDefinitionEntity::getSchemeId, schemeId)
                .eq(ImageSlotDefinitionEntity::getIsEnabled, 1)
                .orderByAsc(ImageSlotDefinitionEntity::getSortOrder)
                .orderByAsc(ImageSlotDefinitionEntity::getId)
        );
        if (slotDefinitions.isEmpty()) {
            return;
        }

        Map<Long, ProductImageSlotEntity> existingSlotMap = productImageSlotMapper.selectList(
                Wrappers.lambdaQuery(ProductImageSlotEntity.class)
                    .eq(ProductImageSlotEntity::getWorkspaceId, workspace.getId())
                    .eq(ProductImageSlotEntity::getSchemeId, schemeId)
            ).stream()
            .collect(Collectors.toMap(ProductImageSlotEntity::getSlotDefinitionId, Function.identity(), (left, right) -> left));

        for (ImageSlotDefinitionEntity definition : slotDefinitions) {
            if (existingSlotMap.containsKey(definition.getId())) {
                continue;
            }
            ProductImageSlotEntity slotEntity = new ProductImageSlotEntity();
            slotEntity.setProductId(workspace.getProductId());
            slotEntity.setWorkspaceId(workspace.getId());
            slotEntity.setSchemeId(schemeId);
            slotEntity.setSlotDefinitionId(definition.getId());
            slotEntity.setSlotStatus("pending");
            productImageSlotMapper.insert(slotEntity);
        }
    }

    /**
     * 计算下一个标题候选序号。\n     *\n     * @param workspaceId 工作台主键
     * @return 下一个标题候选序号
     */
    private Integer resolveNextTitleCandidateNo(Long workspaceId) {
        List<ProductTitleCandidateEntity> entities = productTitleCandidateMapper.selectList(
            Wrappers.lambdaQuery(ProductTitleCandidateEntity.class)
                .eq(ProductTitleCandidateEntity::getWorkspaceId, workspaceId)
                .orderByDesc(ProductTitleCandidateEntity::getCandidateNo)
                .last("limit 1")
        );
        return entities.isEmpty() ? 1 : entities.get(0).getCandidateNo() + 1;
    }

    /**
     * 计算下一个简介候选序号。\n     *\n     * @param workspaceId 工作台主键
     * @return 下一个简介候选序号
     */
    private Integer resolveNextDescriptionCandidateNo(Long workspaceId) {
        List<ProductDescriptionCandidateEntity> entities = productDescriptionCandidateMapper.selectList(
            Wrappers.lambdaQuery(ProductDescriptionCandidateEntity.class)
                .eq(ProductDescriptionCandidateEntity::getWorkspaceId, workspaceId)
                .orderByDesc(ProductDescriptionCandidateEntity::getCandidateNo)
                .last("limit 1")
        );
        return entities.isEmpty() ? 1 : entities.get(0).getCandidateNo() + 1;
    }

    /**
     * 查询指定标题候选，查不到则抛业务异常。\n     *\n     * @param workspaceId 工作台主键
     * @param candidateId 标题候选主键
     * @return 标题候选实体
     */
    private ProductTitleCandidateEntity getTitleCandidateOrThrow(Long workspaceId, Long candidateId) {
        ProductTitleCandidateEntity entity = productTitleCandidateMapper.selectOne(
            Wrappers.lambdaQuery(ProductTitleCandidateEntity.class)
                .eq(ProductTitleCandidateEntity::getWorkspaceId, workspaceId)
                .eq(ProductTitleCandidateEntity::getId, candidateId)
                .last("limit 1")
        );
        if (entity == null) {
            throw new BizException("标题候选不存在");
        }
        return entity;
    }

    /**
     * 查询指定简介候选，查不到则抛业务异常。\n     *\n     * @param workspaceId 工作台主键
     * @param candidateId 简介候选主键
     * @return 简介候选实体
     */
    private ProductDescriptionCandidateEntity getDescriptionCandidateOrThrow(Long workspaceId, Long candidateId) {
        ProductDescriptionCandidateEntity entity = productDescriptionCandidateMapper.selectOne(
            Wrappers.lambdaQuery(ProductDescriptionCandidateEntity.class)
                .eq(ProductDescriptionCandidateEntity::getWorkspaceId, workspaceId)
                .eq(ProductDescriptionCandidateEntity::getId, candidateId)
                .last("limit 1")
        );
        if (entity == null) {
            throw new BizException("简介候选不存在");
        }
        return entity;
    }

    /**
     * 查询指定图位，查不到则抛业务异常。\n     *\n     * @param workspaceId 工作台主键
     * @param slotId 图位主键
     * @return 图位实体
     */
    private ProductImageSlotEntity getImageSlotOrThrow(Long workspaceId, Long slotId) {
        ProductImageSlotEntity entity = productImageSlotMapper.selectOne(
            Wrappers.lambdaQuery(ProductImageSlotEntity.class)
                .eq(ProductImageSlotEntity::getWorkspaceId, workspaceId)
                .eq(ProductImageSlotEntity::getId, slotId)
                .last("limit 1")
        );
        if (entity == null) {
            throw new BizException("图位不存在");
        }
        return entity;
    }

    /**
     * 查询指定图片生成任务，查不到则抛业务异常。\n     *\n     * @param workspaceId 工作台主键
     * @param slotId 图位主键
     * @param jobId 图片生成任务主键
     * @return 图片生成任务实体
     */
    private ImageGenerationJobEntity getImageGenerationJobOrThrow(Long workspaceId, Long slotId, Long jobId) {
        ImageGenerationJobEntity entity = imageGenerationJobMapper.selectOne(
            Wrappers.lambdaQuery(ImageGenerationJobEntity.class)
                .eq(ImageGenerationJobEntity::getId, jobId)
                .eq(ImageGenerationJobEntity::getWorkspaceId, workspaceId)
                .eq(ImageGenerationJobEntity::getProductImageSlotId, slotId)
                .last("limit 1")
        );
        if (entity == null) {
            throw new BizException("图片生成任务不存在");
        }
        return entity;
    }

    /**
     * 计算某个图位下一个结果图候选序号。\n     *\n     * @param slotId 图位主键
     * @return 下一个候选序号
     */
    private int resolveNextImageGenerationCandidateNo(Long slotId) {
        List<ImageGenerationResultEntity> entities = imageGenerationResultMapper.selectList(
            Wrappers.lambdaQuery(ImageGenerationResultEntity.class)
                .eq(ImageGenerationResultEntity::getProductImageSlotId, slotId)
                .select(ImageGenerationResultEntity::getCandidateNo)
        );
        return entities.stream()
            .map(ImageGenerationResultEntity::getCandidateNo)
            .filter(Objects::nonNull)
            .max(Integer::compareTo)
            .orElse(0) + 1;
    }

    /**
     * 组装工作台字段分组、字段定义和值。\n     *\n     * @param workspaceId 工作台主键
     * @param productId 商品主键
     * @return 字段分组列表
     */
    private List<FieldDefinitionGroupVo> buildFieldGroups(Long workspaceId, Long productId) {
        List<FieldDefinitionGroupEntity> groupEntities = fieldDefinitionGroupMapper.selectList(
            Wrappers.lambdaQuery(FieldDefinitionGroupEntity.class)
                .eq(FieldDefinitionGroupEntity::getIsEnabled, 1)
                .orderByAsc(FieldDefinitionGroupEntity::getSortOrder)
                .orderByAsc(FieldDefinitionGroupEntity::getId)
        );
        List<FieldDefinitionEntity> fieldEntities = fieldDefinitionMapper.selectList(
            Wrappers.lambdaQuery(FieldDefinitionEntity.class)
                .eq(FieldDefinitionEntity::getShowInWorkspace, 1)
                .eq(FieldDefinitionEntity::getIsEnabled, 1)
                .orderByAsc(FieldDefinitionEntity::getSortOrder)
                .orderByAsc(FieldDefinitionEntity::getId)
        );
        Map<Long, ProductFieldValueEntity> valueMap = productFieldValueMapper.selectList(
                Wrappers.lambdaQuery(ProductFieldValueEntity.class)
                    .eq(ProductFieldValueEntity::getWorkspaceId, workspaceId)
                    .eq(ProductFieldValueEntity::getProductId, productId)
            ).stream()
            .collect(Collectors.toMap(ProductFieldValueEntity::getFieldDefinitionId, Function.identity()));
        Map<Long, List<FieldOptionVo>> optionMap = fieldOptionMapper.selectList(
                Wrappers.lambdaQuery(FieldOptionEntity.class)
                    .in(!fieldEntities.isEmpty(), FieldOptionEntity::getFieldDefinitionId, fieldEntities.stream().map(FieldDefinitionEntity::getId).toList())
                    .eq(FieldOptionEntity::getIsEnabled, 1)
                    .orderByAsc(FieldOptionEntity::getSortOrder)
                    .orderByAsc(FieldOptionEntity::getId)
            ).stream()
            .collect(Collectors.groupingBy(FieldOptionEntity::getFieldDefinitionId,
                Collectors.mapping(this::toFieldOptionVo, Collectors.toList())));

        Map<Long, List<FieldDefinitionVo>> groupedFields = fieldEntities.stream()
            .map(entity -> toFieldDefinitionVo(entity, valueMap.get(entity.getId()), optionMap.get(entity.getId()))).filter(Objects::nonNull) // Add filter for nulls
            .collect(Collectors.groupingBy(FieldDefinitionVo::getGroupId, LinkedHashMap::new, Collectors.toList()));

        return groupEntities.stream()
            .map(group -> {
                FieldDefinitionGroupVo vo = new FieldDefinitionGroupVo();
                vo.setId(group.getId());
                vo.setGroupCode(group.getGroupCode());
                vo.setGroupName(group.getGroupName());
                vo.setSortOrder(group.getSortOrder());
                vo.setIsEnabled(group.getIsEnabled());
                vo.setFields(groupedFields.getOrDefault(group.getId(), Collections.emptyList()));
                return vo;
            })
            .toList();
    }

    /**
     * 刷新商品事实确认完成率。\n     *\n     * @param workspace 工作台实体
     */
    private void refreshWorkspaceCompletion(ProductWorkspaceEntity workspace) {
        long totalCount = fieldDefinitionMapper.selectCount(
            Wrappers.lambdaQuery(FieldDefinitionEntity.class)
                .eq(FieldDefinitionEntity::getShowInWorkspace, 1)
                .eq(FieldDefinitionEntity::getIsEnabled, 1)
        );
        long confirmedCount = productFieldValueMapper.selectCount(
            Wrappers.lambdaQuery(ProductFieldValueEntity.class)
                .eq(ProductFieldValueEntity::getWorkspaceId, workspace.getId())
                .eq(ProductFieldValueEntity::getConfirmStatus, "confirmed")
        );
        BigDecimal completionRate = BigDecimal.ZERO;
        if (totalCount > 0) {
            completionRate = BigDecimal.valueOf(confirmedCount)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(totalCount), 2, java.math.RoundingMode.HALF_UP);
        }
        workspace.setFactCompletionRate(completionRate);
        workspace.setWorkspaceStatus(confirmedCount > 0 ? "in_progress" : workspace.getWorkspaceStatus());
        productWorkspaceMapper.updateById(workspace);
    }

    /**
     * 根据标题候选状态刷新工作台标题状态。\n     *\n     * @param workspace 工作台实体
     */
    private void refreshTitleStatus(ProductWorkspaceEntity workspace) {
        long selectedCount = productTitleCandidateMapper.selectCount(
            Wrappers.lambdaQuery(ProductTitleCandidateEntity.class)
                .eq(ProductTitleCandidateEntity::getWorkspaceId, workspace.getId())
                .eq(ProductTitleCandidateEntity::getIsSelected, 1)
        );
        long activeCount = productTitleCandidateMapper.selectCount(
            Wrappers.lambdaQuery(ProductTitleCandidateEntity.class)
                .eq(ProductTitleCandidateEntity::getWorkspaceId, workspace.getId())
                .ne(ProductTitleCandidateEntity::getStatus, "discarded")
        );
        workspace.setTitleStatus(selectedCount > 0 ? "confirmed" : (activeCount > 0 ? "generated" : "pending"));
        productWorkspaceMapper.updateById(workspace);
    }

    /**
     * 根据简介候选状态刷新工作台简介状态。\n     *\n     * @param workspace 工作台实体
     */
    private void refreshDescriptionStatus(ProductWorkspaceEntity workspace) {
        long selectedCount = productDescriptionCandidateMapper.selectCount(
            Wrappers.lambdaQuery(ProductDescriptionCandidateEntity.class)
                .eq(ProductDescriptionCandidateEntity::getWorkspaceId, workspace.getId())
                .eq(ProductDescriptionCandidateEntity::getIsSelected, 1)
        );
        long activeCount = productDescriptionCandidateMapper.selectCount(
            Wrappers.lambdaQuery(ProductDescriptionCandidateEntity.class)
                .eq(ProductDescriptionCandidateEntity::getWorkspaceId, workspace.getId())
                .ne(ProductDescriptionCandidateEntity::getStatus, "discarded")
        );
        workspace.setDescriptionStatus(selectedCount > 0 ? "confirmed" : (activeCount > 0 ? "generated" : "pending"));
        productWorkspaceMapper.updateById(workspace);
    }

    /**
     * 根据图位选择情况刷新工作台图片状态。\n     *\n     * @param workspace 工作台实体
     */
    private void refreshImageStatus(ProductWorkspaceEntity workspace) {
        List<ProductImageSlotEntity> slotEntities = productImageSlotMapper.selectList(
            Wrappers.lambdaQuery(ProductImageSlotEntity.class)
                .eq(ProductImageSlotEntity::getWorkspaceId, workspace.getId())
        );
        if (slotEntities.isEmpty()) {
            workspace.setImageStatus("pending");
        } else {
            long selectedCount = slotEntities.stream()
                .filter(item -> item.getFinalSelectedResultId() != null)
                .count();
            long activeCount = slotEntities.stream()
                .filter(item -> !"pending".equals(item.getSlotStatus()))
                .count();
            if (selectedCount == slotEntities.size()) {
                workspace.setImageStatus("confirmed");
            } else if (selectedCount > 0 || activeCount > 0) {
                workspace.setImageStatus("in_progress");
            } else {
                workspace.setImageStatus("pending");
            }
        }
        productWorkspaceMapper.updateById(workspace);
    }

    /**
     * 在字符串为空时使用默认值。\n     *\n     * @param value 原始值
     * @param defaultValue 默认值
     * @return 清洗后的字符串
     */
    private String defaultIfBlank(String value, String defaultValue) {
        return StringUtils.isBlank(value) ? defaultValue : value.trim();
    }

    /**
     * 将工作台实体转换为摘要视图对象。\n     *\n     * @param entity 工作台实体
     * @return 工作台摘要视图对象
     */
    private WorkspaceSummaryVo toWorkspaceSummaryVo(ProductWorkspaceEntity entity) {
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
     * 将 SKU 实体转换为视图对象。\n     *\n     * @param entity SKU 实体
     * @return SKU 视图对象
     */
    private ProductSkuVo toProductSkuVo(ProductSkuEntity entity) {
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
     * 将商品图片实体转换为视图对象。\n     *\n     * @param entity 商品图片实体
     * @return 商品图片视图对象
     */
    private ProductImageVo toProductImageVo(ProductImageEntity entity) {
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
     * 将字段定义实体和值转换为视图对象。\n     *\n     * @param entity 字段定义实体
     * @param valueEntity 字段值实体
     * @param options 字段标准选项列表
     * @return 字段定义视图对象
     */
    private FieldDefinitionVo toFieldDefinitionVo(
        FieldDefinitionEntity entity,
        ProductFieldValueEntity valueEntity,
        List<FieldOptionVo> options
    ) {
        FieldDefinitionVo vo = new FieldDefinitionVo();
        vo.setId(entity.getId());
        vo.setGroupId(entity.getGroupId());
        vo.setFieldCode(entity.getFieldCode());
        vo.setFieldName(entity.getFieldName());
        vo.setFieldType(entity.getFieldType());
        vo.setIsRequired(entity.getIsRequired());
        vo.setIsEnabled(entity.getIsEnabled());
        vo.setAllowAiGenerate(entity.getAllowAiGenerate());
        vo.setAllowManualEdit(entity.getAllowManualEdit());
        vo.setAllowMultiple(entity.getAllowMultiple());
        vo.setAllowFreeText(entity.getAllowFreeText());
        vo.setUseStandardOptions(entity.getUseStandardOptions());
        vo.setShowInWorkspace(entity.getShowInWorkspace());
        vo.setParticipateInTitle(entity.getParticipateInTitle());
        vo.setParticipateInDescription(entity.getParticipateInDescription());
        vo.setParticipateInImagePrompt(entity.getParticipateInImagePrompt());
        vo.setSortOrder(entity.getSortOrder());
        vo.setHelpText(entity.getHelpText());
        vo.setRemark(entity.getRemark());
        vo.setValue(toProductFieldValueVo(valueEntity));
        vo.setOptions(options == null ? List.of() : options);
        return vo;
    }

    /**
     * 将字段值实体转换为视图对象。\n     *\n     * @param entity 字段值实体
     * @return 字段值视图对象
     */
    private ProductFieldValueVo toProductFieldValueVo(ProductFieldValueEntity entity) {
        if (entity == null) {
            return null;
        }
        ProductFieldValueVo vo = new ProductFieldValueVo();
        vo.setId(entity.getId());
        vo.setFieldDefinitionId(entity.getFieldDefinitionId());
        vo.setValueType(entity.getValueType());
        vo.setRawTextValue(entity.getRawTextValue());
        vo.setNormalizedTextValue(entity.getNormalizedTextValue());
        vo.setNumberValue(entity.getNumberValue());
        vo.setBooleanValue(entity.getBooleanValue());
        vo.setJsonValue(entity.getJsonValue());
        vo.setSelectedOptionIdsJson(entity.getSelectedOptionIdsJson());
        vo.setSourceType(entity.getSourceType());
        vo.setConfirmStatus(entity.getConfirmStatus());
        vo.setConfirmedBy(entity.getConfirmedBy());
        vo.setConfirmedAt(entity.getConfirmedAt());
        return vo;
    }

    /**
     * 将字段标准选项实体转换为视图对象。\n     *\n     * @param entity 字段标准选项实体
     * @return 字段标准选项视图对象
     */
    private FieldOptionVo toFieldOptionVo(FieldOptionEntity entity) {
        FieldOptionVo vo = new FieldOptionVo();
        vo.setId(entity.getId());
        vo.setOptionCode(entity.getOptionCode());
        vo.setOptionName(entity.getOptionName());
        vo.setOptionNameEn(entity.getOptionNameEn());
        vo.setOptionNameRu(entity.getOptionNameRu());
        vo.setSortOrder(entity.getSortOrder());
        vo.setIsEnabled(entity.getIsEnabled());
        vo.setIsRecommendedForTitle(entity.getIsRecommendedForTitle());
        vo.setIsRecommendedForImage(entity.getIsRecommendedForImage());
        return vo;
    }

    /**
     * 将标题候选实体转换为视图对象。\n     *\n     * @param entity 标题候选实体
     * @return 标题候选视图对象
     */
    private TitleCandidateVo toTitleCandidateVo(ProductTitleCandidateEntity entity) {
        TitleCandidateVo vo = new TitleCandidateVo();
        vo.setId(entity.getId());
        vo.setLanguageCode(entity.getLanguageCode());
        vo.setTitleText(entity.getTitleText());
        vo.setTitleTextTranslated(entity.getTitleTextTranslated());
        vo.setCandidateNo(entity.getCandidateNo());
        vo.setSourceType(entity.getSourceType());
        vo.setPromptTemplateId(entity.getPromptTemplateId());
        vo.setProviderId(entity.getProviderId());
        vo.setModelId(entity.getModelId());
        vo.setIsSelected(entity.getIsSelected());
        vo.setStatus(entity.getStatus());
        vo.setCreatedAt(entity.getCreatedAt());
        return vo;
    }

    /**
     * 将简介候选实体转换为视图对象。\n     *\n     * @param entity 简介候选实体
     * @return 简介候选视图对象
     */
    private DescriptionCandidateVo toDescriptionCandidateVo(ProductDescriptionCandidateEntity entity) {
        DescriptionCandidateVo vo = new DescriptionCandidateVo();
        vo.setId(entity.getId());
        vo.setLanguageCode(entity.getLanguageCode());
        vo.setDescriptionText(entity.getDescriptionText());
        vo.setDescriptionTextTranslated(entity.getDescriptionTextTranslated());
        vo.setCandidateNo(entity.getCandidateNo());
        vo.setSourceType(entity.getSourceType());
        vo.setPromptTemplateId(entity.getPromptTemplateId());
        vo.setProviderId(entity.getProviderId());
        vo.setModelId(entity.getModelId());
        vo.setIsSelected(entity.getIsSelected());
        vo.setStatus(entity.getStatus());
        vo.setCreatedAt(entity.getCreatedAt());
        return vo;
    }

    /**
     * 组装工作台图片图位详情列表。\n     *\n     * @param workspace 工作台实体
     * @param imageEntities 商品图片实体列表
     * @return 图位详情列表
     */
    private List<ProductImageSlotDetailVo> buildImageSlotDetails(ProductWorkspaceEntity workspace, List<ProductImageEntity> imageEntities) {
        if (workspace.getCurrentSchemeId() == null) {
            return List.of();
        }

        List<ProductImageSlotEntity> slotEntities = productImageSlotMapper.selectList(
            Wrappers.lambdaQuery(ProductImageSlotEntity.class)
                .eq(ProductImageSlotEntity::getWorkspaceId, workspace.getId())
                .eq(ProductImageSlotEntity::getSchemeId, workspace.getCurrentSchemeId())
                .orderByAsc(ProductImageSlotEntity::getId)
        );
        if (slotEntities.isEmpty()) {
            return List.of();
        }

        List<Long> slotDefinitionIds = slotEntities.stream().map(ProductImageSlotEntity::getSlotDefinitionId).distinct().toList();
        List<Long> slotIds = slotEntities.stream().map(ProductImageSlotEntity::getId).toList();

        Map<Long, ImageSlotDefinitionEntity> slotDefinitionMap = imageSlotDefinitionMapper.selectList(
                Wrappers.lambdaQuery(ImageSlotDefinitionEntity.class)
                    .in(ImageSlotDefinitionEntity::getId, slotDefinitionIds)
            ).stream()
            .collect(Collectors.toMap(ImageSlotDefinitionEntity::getId, Function.identity()));

        Map<Long, List<ProductImageSlotReferenceVo>> referenceMap = productImageSlotReferenceMapper.selectList(
                Wrappers.lambdaQuery(ProductImageSlotReferenceEntity.class)
                    .in(ProductImageSlotReferenceEntity::getProductImageSlotId, slotIds)
                    .orderByAsc(ProductImageSlotReferenceEntity::getSortOrder)
                    .orderByAsc(ProductImageSlotReferenceEntity::getId)
            ).stream()
            .map(this::toProductImageSlotReferenceVo)
            .collect(Collectors.groupingBy(ProductImageSlotReferenceVo::getProductImageSlotId, LinkedHashMap::new, Collectors.toList()));

        Map<Long, List<ImageGenerationResultVo>> resultMap = imageGenerationResultMapper.selectList(
                Wrappers.lambdaQuery(ImageGenerationResultEntity.class)
                    .in(ImageGenerationResultEntity::getProductImageSlotId, slotIds)
                    .orderByAsc(ImageGenerationResultEntity::getCandidateNo)
                    .orderByAsc(ImageGenerationResultEntity::getId)
            ).stream()
            .map(this::toImageGenerationResultVo)
            .collect(Collectors.groupingBy(ImageGenerationResultVo::getProductImageSlotId, LinkedHashMap::new, Collectors.toList()));

        return slotEntities.stream()
            .map(slot -> toProductImageSlotDetailVo(slot, slotDefinitionMap.get(slot.getSlotDefinitionId()),
                referenceMap.getOrDefault(slot.getId(), List.of()),
                resultMap.getOrDefault(slot.getId(), List.of()))).filter(Objects::nonNull) // Add filter for nulls
            .collect(Collectors.toList());
    }

    /**
     * 将图位实体及其附属数据转换为详情视图对象。\n     *\n     * @param slotEntity 图位实体
     * @param definitionEntity 图位定义实体
     * @param references 参考图列表
     * @param results 结果图列表
     * @return 图位详情视图对象
     */
    private ProductImageSlotDetailVo toProductImageSlotDetailVo(
        ProductImageSlotEntity slotEntity,
        ImageSlotDefinitionEntity definitionEntity,
        List<ProductImageSlotReferenceVo> references,
        List<ImageGenerationResultVo> results
    ) {
        ProductImageSlotDetailVo vo = new ProductImageSlotDetailVo();
        vo.setId(slotEntity.getId());
        vo.setProductId(slotEntity.getProductId());
        vo.setWorkspaceId(slotEntity.getWorkspaceId());
        vo.setSchemeId(slotEntity.getSchemeId());
        vo.setSlotDefinitionId(slotEntity.getSlotDefinitionId());
        if (definitionEntity != null) {
            vo.setSlotCode(definitionEntity.getSlotCode());
            vo.setSlotName(definitionEntity.getSlotName());
            vo.setSlotDescription(definitionEntity.getSlotDescription());
            vo.setSortOrder(definitionEntity.getSortOrder());
            vo.setIsRequired(definitionEntity.getIsRequired());
            vo.setAllowTextToImage(definitionEntity.getAllowTextToImage());
            vo.setAllowImageToImage(definitionEntity.getAllowImageToImage());
            vo.setAllowMultiReference(definitionEntity.getAllowMultiReference());
            vo.setDefaultPromptTemplateId(definitionEntity.getDefaultPromptTemplateId());
            vo.setDefaultModelId(definitionEntity.getDefaultModelId());
            vo.setDefaultRatio(definitionEntity.getDefaultRatio());
        }
        vo.setCustomPromptText(slotEntity.getCustomPromptText());
        vo.setFinalSelectedResultId(slotEntity.getFinalSelectedResultId());
        vo.setSlotStatus(slotEntity.getSlotStatus());
        vo.setReferences(references);
        vo.setResults(results);
        return vo;
    }

    /**
     * 将图位参考图实体转换为视图对象。\n     *\n     * @param entity 图位参考图实体
     * @return 图位参考图视图对象
     */
    private ProductImageSlotReferenceVo toProductImageSlotReferenceVo(ProductImageSlotReferenceEntity entity) {
        ProductImageSlotReferenceVo vo = new ProductImageSlotReferenceVo();
        vo.setId(entity.getId());
        vo.setProductImageSlotId(entity.getProductImageSlotId());
        vo.setProductImageId(entity.getProductImageId());
        vo.setReferenceType(entity.getReferenceType());
        vo.setSortOrder(entity.getSortOrder());
        return vo;
    }

    /**
     * 将图片生成结果实体转换为视图对象。\n     *\n     * @param entity 图片生成结果实体
     * @return 图片生成结果视图对象
     */
    private ImageGenerationResultVo toImageGenerationResultVo(ImageGenerationResultEntity entity) {
        ImageGenerationResultVo vo = new ImageGenerationResultVo();
        vo.setId(entity.getId());
        vo.setJobId(entity.getJobId());
        vo.setProductId(entity.getProductId());
        vo.setWorkspaceId(entity.getWorkspaceId());
        vo.setProductImageSlotId(entity.getProductImageSlotId());
        vo.setResultImageUrl(entity.getResultImageUrl());
        vo.setResultStorageUrl(entity.getResultStorageUrl());
        vo.setWatermarkedImageUrl(entity.getWatermarkedImageUrl());
        vo.setRevisedPrompt(entity.getRevisedPrompt());
        vo.setCandidateNo(entity.getCandidateNo());
        vo.setIsSelected(entity.getIsSelected());
        vo.setWidth(entity.getWidth());
        vo.setHeight(entity.getHeight());
        vo.setFileSize(entity.getFileSize());
        vo.setCreatedAt(entity.getCreatedAt());
        return vo;
    }

    /**
     * 将图片生成任务实体转换为视图对象。\n     *\n     * @param entity 图片生成任务实体
     * @return 图片生成任务视图对象
     */
    private ImageGenerationJobVo toImageGenerationJobVo(ImageGenerationJobEntity entity) {
        ImageGenerationJobVo vo = new ImageGenerationJobVo();
        vo.setId(entity.getId());
        vo.setProductId(entity.getProductId());
        vo.setWorkspaceId(entity.getWorkspaceId());
        vo.setProductImageSlotId(entity.getProductImageSlotId());
        vo.setGenerationMode(entity.getGenerationMode());
        vo.setProviderId(entity.getProviderId());
        vo.setModelId(entity.getModelId());
        vo.setPromptTemplateId(entity.getPromptTemplateId());
        vo.setPromptText(entity.getPromptText());
        vo.setStatus(entity.getStatus());
        vo.setErrorMessage(entity.getErrorMessage());
        vo.setStartedAt(entity.getStartedAt());
        vo.setCompletedAt(entity.getCompletedAt());
        vo.setCreatedAt(entity.getCreatedAt());
        return vo;
    }
}