package com.dajiaoxing.ozonworkbench.modules.workspace.controller;

import com.dajiaoxing.ozonworkbench.common.result.ApiResult;
import com.dajiaoxing.ozonworkbench.modules.image.dto.CreateImageGenerationJobRequest;
import com.dajiaoxing.ozonworkbench.modules.workspace.dto.BatchSaveProductFieldValuesRequest;
import com.dajiaoxing.ozonworkbench.modules.workspace.dto.CreateDescriptionCandidateRequest;
import com.dajiaoxing.ozonworkbench.modules.image.dto.SaveImageGenerationResultsRequest;
import com.dajiaoxing.ozonworkbench.modules.image.dto.SaveImageSlotReferencesRequest;
import com.dajiaoxing.ozonworkbench.modules.image.dto.UpdateImageSlotRequest;
import com.dajiaoxing.ozonworkbench.modules.image.vo.ImageGenerationJobVo;
import com.dajiaoxing.ozonworkbench.modules.workspace.dto.GenerateContentCandidateRequest;
import com.dajiaoxing.ozonworkbench.modules.workspace.dto.CreateTitleCandidateRequest;
import com.dajiaoxing.ozonworkbench.modules.workspace.dto.WorkspaceSelectionUpdateRequest;
import com.dajiaoxing.ozonworkbench.modules.workspace.service.WorkspaceService;
import com.dajiaoxing.ozonworkbench.modules.workspace.vo.DescriptionCandidateVo;
import com.dajiaoxing.ozonworkbench.modules.workspace.vo.TitleCandidateVo;
import com.dajiaoxing.ozonworkbench.modules.workspace.vo.WorkspaceDetailVo;
import com.dajiaoxing.ozonworkbench.modules.workspace.vo.WorkspaceSummaryVo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 运营工作台控制器。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/workspaces")
public class WorkspaceController {

    /**
     * 工作台业务服务。
     */
    private final WorkspaceService workspaceService;

    /**
     * 查询商品工作台详情，不存在时自动初始化。
     *
     * @param productId 商品主键
     * @return 工作台详情
     */
    @GetMapping("/products/{productId}")
    public ApiResult<WorkspaceDetailVo> getWorkspaceDetail(@PathVariable Long productId) {
        return ApiResult.ok(workspaceService.getOrInitWorkspaceDetail(productId));
    }

    /**
     * 保存工作台当前选择项。
     *
     * @param productId 商品主键
     * @param request 选择项更新请求
     * @return 更新后的工作台摘要
     */
    @PutMapping("/products/{productId}/selections")
    public ApiResult<WorkspaceSummaryVo> updateSelections(
        @PathVariable Long productId,
        @RequestBody WorkspaceSelectionUpdateRequest request
    ) {
        return ApiResult.ok(workspaceService.updateSelections(productId, request));
    }

    /**
     * 批量保存商品事实字段值。
     *
     * @param productId 商品主键
     * @param request 字段值保存请求
     * @return 空结果
     */
    @PutMapping("/products/{productId}/field-values")
    public ApiResult<Void> batchSaveFieldValues(
        @PathVariable Long productId,
        @Valid @RequestBody BatchSaveProductFieldValuesRequest request
    ) {
        workspaceService.batchSaveFieldValues(productId, request);
        return ApiResult.ok(null);
    }

    /**
     * 新增标题候选。
     *
     * @param productId 商品主键
     * @param request 标题候选创建请求
     * @return 新增的标题候选
     */
    @PostMapping("/products/{productId}/title-candidates")
    public ApiResult<TitleCandidateVo> createTitleCandidate(
        @PathVariable Long productId,
        @Valid @RequestBody CreateTitleCandidateRequest request
    ) {
        return ApiResult.ok(workspaceService.createTitleCandidate(productId, request));
    }

    /**
     * 调用 AI 为当前商品生成一条标题候选。
     *
     * @param productId 商品主键
     * @param request AI 文案生成请求
     * @return 新增的标题候选
     */
    @PostMapping("/products/{productId}/title-candidates/ai-generate")
    public ApiResult<TitleCandidateVo> generateTitleCandidateByAi(
        @PathVariable Long productId,
        @RequestBody GenerateContentCandidateRequest request
    ) {
        return ApiResult.ok(workspaceService.generateTitleCandidateByAi(productId, request));
    }

    /**
     * 选中指定标题候选。
     *
     * @param productId 商品主键
     * @param candidateId 候选主键
     * @return 最新工作台详情
     */
    @PutMapping("/products/{productId}/title-candidates/{candidateId}/select")
    public ApiResult<WorkspaceDetailVo> selectTitleCandidate(
        @PathVariable Long productId,
        @PathVariable Long candidateId
    ) {
        return ApiResult.ok(workspaceService.selectTitleCandidate(productId, candidateId));
    }

    /**
     * 废弃指定标题候选。
     *
     * @param productId 商品主键
     * @param candidateId 候选主键
     * @return 空结果
     */
    @DeleteMapping("/products/{productId}/title-candidates/{candidateId}")
    public ApiResult<Void> discardTitleCandidate(
        @PathVariable Long productId,
        @PathVariable Long candidateId
    ) {
        workspaceService.discardTitleCandidate(productId, candidateId);
        return ApiResult.ok(null);
    }

    /**
     * 新增简介候选。
     *
     * @param productId 商品主键
     * @param request 简介候选创建请求
     * @return 新增的简介候选
     */
    @PostMapping("/products/{productId}/description-candidates")
    public ApiResult<DescriptionCandidateVo> createDescriptionCandidate(
        @PathVariable Long productId,
        @Valid @RequestBody CreateDescriptionCandidateRequest request
    ) {
        return ApiResult.ok(workspaceService.createDescriptionCandidate(productId, request));
    }

    /**
     * 调用 AI 为当前商品生成一条简介候选。
     *
     * @param productId 商品主键
     * @param request AI 文案生成请求
     * @return 新增的简介候选
     */
    @PostMapping("/products/{productId}/description-candidates/ai-generate")
    public ApiResult<DescriptionCandidateVo> generateDescriptionCandidateByAi(
        @PathVariable Long productId,
        @RequestBody GenerateContentCandidateRequest request
    ) {
        return ApiResult.ok(workspaceService.generateDescriptionCandidateByAi(productId, request));
    }

    /**
     * 选中指定简介候选。
     *
     * @param productId 商品主键
     * @param candidateId 候选主键
     * @return 最新工作台详情
     */
    @PutMapping("/products/{productId}/description-candidates/{candidateId}/select")
    public ApiResult<WorkspaceDetailVo> selectDescriptionCandidate(
        @PathVariable Long productId,
        @PathVariable Long candidateId
    ) {
        return ApiResult.ok(workspaceService.selectDescriptionCandidate(productId, candidateId));
    }

    /**
     * 废弃指定简介候选。
     *
     * @param productId 商品主键
     * @param candidateId 候选主键
     * @return 空结果
     */
    @DeleteMapping("/products/{productId}/description-candidates/{candidateId}")
    public ApiResult<Void> discardDescriptionCandidate(
        @PathVariable Long productId,
        @PathVariable Long candidateId
    ) {
        workspaceService.discardDescriptionCandidate(productId, candidateId);
        return ApiResult.ok(null);
    }

    /**
     * 更新指定图位的自定义提示词。
     *
     * @param productId 商品主键
     * @param slotId 图位主键
     * @param request 图位更新请求
     * @return 最新工作台详情
     */
    @PutMapping("/products/{productId}/image-slots/{slotId}")
    public ApiResult<WorkspaceDetailVo> updateImageSlot(
        @PathVariable Long productId,
        @PathVariable Long slotId,
        @RequestBody UpdateImageSlotRequest request
    ) {
        return ApiResult.ok(workspaceService.updateImageSlot(productId, slotId, request));
    }

    /**
     * 保存指定图位的参考图列表。
     *
     * @param productId 商品主键
     * @param slotId 图位主键
     * @param request 图位参考图保存请求
     * @return 最新工作台详情
     */
    @PutMapping("/products/{productId}/image-slots/{slotId}/references")
    public ApiResult<WorkspaceDetailVo> saveImageSlotReferences(
        @PathVariable Long productId,
        @PathVariable Long slotId,
        @Valid @RequestBody SaveImageSlotReferencesRequest request
    ) {
        return ApiResult.ok(workspaceService.saveImageSlotReferences(productId, slotId, request));
    }

    /**
     * 选中指定图位的最终结果图。
     *
     * @param productId 商品主键
     * @param slotId 图位主键
     * @param resultId 结果图主键
     * @return 最新工作台详情
     */
    @PutMapping("/products/{productId}/image-slots/{slotId}/results/{resultId}/select")
    public ApiResult<WorkspaceDetailVo> selectImageSlotResult(
        @PathVariable Long productId,
        @PathVariable Long slotId,
        @PathVariable Long resultId
    ) {
        return ApiResult.ok(workspaceService.selectImageSlotResult(productId, slotId, resultId));
    }

    /**
     * 为指定图位创建一次图片生成任务。
     *
     * @param productId 商品主键
     * @param slotId 图位主键
     * @param request 图片生成任务创建请求
     * @return 新创建的图片生成任务
     */
    @PostMapping("/products/{productId}/image-slots/{slotId}/generation-jobs")
    public ApiResult<ImageGenerationJobVo> createImageGenerationJob(
        @PathVariable Long productId,
        @PathVariable Long slotId,
        @Valid @RequestBody CreateImageGenerationJobRequest request
    ) {
        return ApiResult.ok(workspaceService.createImageGenerationJob(productId, slotId, request));
    }

    /**
     * 执行指定图片生成任务，并将结果自动写回当前图位。
     *
     * @param productId 商品主键
     * @param slotId 图位主键
     * @param jobId 图片生成任务主键
     * @return 最新工作台详情
     */
    @PostMapping("/products/{productId}/image-slots/{slotId}/generation-jobs/{jobId}/execute")
    public ApiResult<WorkspaceDetailVo> executeImageGenerationJob(
        @PathVariable Long productId,
        @PathVariable Long slotId,
        @PathVariable Long jobId
    ) {
        return ApiResult.ok(workspaceService.executeImageGenerationJob(productId, slotId, jobId));
    }

    /**
     * 保存指定图片生成任务的结果图列表。
     *
     * @param productId 商品主键
     * @param slotId 图位主键
     * @param jobId 图片生成任务主键
     * @param request 结果图保存请求
     * @return 最新工作台详情
     */
    @PostMapping("/products/{productId}/image-slots/{slotId}/generation-jobs/{jobId}/results")
    public ApiResult<WorkspaceDetailVo> saveImageGenerationResults(
        @PathVariable Long productId,
        @PathVariable Long slotId,
        @PathVariable Long jobId,
        @Valid @RequestBody SaveImageGenerationResultsRequest request
    ) {
        return ApiResult.ok(workspaceService.saveImageGenerationResults(productId, slotId, jobId, request));
    }
}
