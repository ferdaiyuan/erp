package com.dajiaoxing.ozonworkbench.modules.configcenter.controller;

import com.dajiaoxing.ozonworkbench.common.result.ApiResult;
import com.dajiaoxing.ozonworkbench.modules.configcenter.dto.SaveAiModelRequest;
import com.dajiaoxing.ozonworkbench.modules.configcenter.dto.SaveAiProviderRequest;
import com.dajiaoxing.ozonworkbench.modules.configcenter.dto.SaveAiActionDefinitionRequest;
import com.dajiaoxing.ozonworkbench.modules.configcenter.dto.SaveEnumGroupRequest;
import com.dajiaoxing.ozonworkbench.modules.configcenter.dto.SaveEnumItemRequest;
import com.dajiaoxing.ozonworkbench.modules.configcenter.dto.SaveFieldDefinitionGroupRequest;
import com.dajiaoxing.ozonworkbench.modules.configcenter.dto.SaveFieldDefinitionRequest;
import com.dajiaoxing.ozonworkbench.modules.configcenter.dto.SaveFieldOptionRequest;
import com.dajiaoxing.ozonworkbench.modules.configcenter.dto.SaveImageSchemeRequest;
import com.dajiaoxing.ozonworkbench.modules.configcenter.dto.SaveImageSlotDefinitionRequest;
import com.dajiaoxing.ozonworkbench.modules.configcenter.dto.SavePromptTemplateRequest;
import com.dajiaoxing.ozonworkbench.modules.configcenter.dto.SaveSystemSettingRequest;
import com.dajiaoxing.ozonworkbench.modules.configcenter.service.ConfigCenterCommandService;
import com.dajiaoxing.ozonworkbench.modules.configcenter.service.ConfigCenterQueryService;
import com.dajiaoxing.ozonworkbench.modules.configcenter.vo.AiModelVo;
import com.dajiaoxing.ozonworkbench.modules.configcenter.vo.AiProviderVo;
import com.dajiaoxing.ozonworkbench.modules.configcenter.vo.AiActionDefinitionVo;
import com.dajiaoxing.ozonworkbench.modules.configcenter.vo.EnumGroupVo;
import com.dajiaoxing.ozonworkbench.modules.configcenter.vo.EnumItemVo;
import com.dajiaoxing.ozonworkbench.modules.configcenter.vo.FieldDefinitionGroupSimpleVo;
import com.dajiaoxing.ozonworkbench.modules.configcenter.vo.FieldDefinitionSimpleVo;
import com.dajiaoxing.ozonworkbench.modules.configcenter.vo.FieldOptionSimpleVo;
import com.dajiaoxing.ozonworkbench.modules.configcenter.vo.PromptTemplateVo;
import com.dajiaoxing.ozonworkbench.modules.configcenter.vo.SystemSettingVo;
import com.dajiaoxing.ozonworkbench.modules.image.vo.ImageSchemeVo;
import com.dajiaoxing.ozonworkbench.modules.image.vo.ImageSlotDefinitionVo;
import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台配置中心控制器。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/config")
public class ConfigCenterController {

    /**
     * 配置中心查询服务。
     */
    private final ConfigCenterQueryService configCenterQueryService;
    /**
     * 配置中心写入服务。
     */
    private final ConfigCenterCommandService configCenterCommandService;

    /**
     * 查询枚举组列表。
     *
     * @param keyword 关键字
     * @param withItems 是否同时返回枚举项
     * @return 枚举组列表
     */
    @GetMapping("/enum-groups")
    public ApiResult<List<EnumGroupVo>> listEnumGroups(
        @RequestParam(required = false) String keyword,
        @RequestParam(defaultValue = "false") boolean withItems
    ) {
        return ApiResult.ok(configCenterQueryService.listEnumGroups(keyword, withItems));
    }

    /**
     * 查询枚举组详情。
     *
     * @param groupId 枚举组主键
     * @param withItems 是否同时返回枚举项
     * @return 枚举组详情
     */
    @GetMapping("/enum-groups/{groupId}")
    public ApiResult<EnumGroupVo> getEnumGroupDetail(
        @PathVariable Long groupId,
        @RequestParam(defaultValue = "true") boolean withItems
    ) {
        return ApiResult.ok(configCenterQueryService.getEnumGroupDetail(groupId, withItems));
    }

    /**
     * 根据枚举组编码查询枚举项列表。
     *
     * @param groupCode 枚举组编码
     * @return 枚举项列表
     */
    @GetMapping("/enum-groups/{groupCode}/items")
    public ApiResult<List<EnumItemVo>> listEnumItems(@PathVariable String groupCode) {
        return ApiResult.ok(configCenterQueryService.listEnumItemsByGroupCode(groupCode));
    }

    /**
     * 新增枚举组。
     *
     * @param request 保存请求
     * @return 新增后的枚举组
     */
    @PostMapping("/enum-groups")
    public ApiResult<EnumGroupVo> createEnumGroup(@Valid @RequestBody SaveEnumGroupRequest request) {
        return ApiResult.ok(configCenterCommandService.createEnumGroup(request));
    }

    /**
     * 更新枚举组。
     *
     * @param groupId 枚举组主键
     * @param request 保存请求
     * @return 更新后的枚举组
     */
    @PutMapping("/enum-groups/{groupId}")
    public ApiResult<EnumGroupVo> updateEnumGroup(
        @PathVariable Long groupId,
        @Valid @RequestBody SaveEnumGroupRequest request
    ) {
        return ApiResult.ok(configCenterCommandService.updateEnumGroup(groupId, request));
    }

    /**
     * 删除枚举组。
     *
     * @param groupId 枚举组主键
     * @return 空结果
     */
    @DeleteMapping("/enum-groups/{groupId}")
    public ApiResult<Void> deleteEnumGroup(@PathVariable Long groupId) {
        configCenterCommandService.deleteEnumGroup(groupId);
        return ApiResult.ok(null);
    }

    /**
     * 新增枚举项。
     *
     * @param request 保存请求
     * @return 新增后的枚举项
     */
    @PostMapping("/enum-items")
    public ApiResult<EnumItemVo> createEnumItem(@Valid @RequestBody SaveEnumItemRequest request) {
        return ApiResult.ok(configCenterCommandService.createEnumItem(request));
    }

    /**
     * 更新枚举项。
     *
     * @param itemId 枚举项主键
     * @param request 保存请求
     * @return 更新后的枚举项
     */
    @PutMapping("/enum-items/{itemId}")
    public ApiResult<EnumItemVo> updateEnumItem(
        @PathVariable Long itemId,
        @Valid @RequestBody SaveEnumItemRequest request
    ) {
        return ApiResult.ok(configCenterCommandService.updateEnumItem(itemId, request));
    }

    /**
     * 删除枚举项。
     *
     * @param itemId 枚举项主键
     * @return 空结果
     */
    @DeleteMapping("/enum-items/{itemId}")
    public ApiResult<Void> deleteEnumItem(@PathVariable Long itemId) {
        configCenterCommandService.deleteEnumItem(itemId);
        return ApiResult.ok(null);
    }

    /**
     * 查询 AI 服务商列表。
     *
     * @return AI 服务商列表
     */
    @GetMapping("/ai/providers")
    public ApiResult<List<AiProviderVo>> listAiProviders() {
        return ApiResult.ok(configCenterQueryService.listAiProviders());
    }

    /**
     * 查询 AI 服务商详情。
     *
     * @param providerId AI 服务商主键
     * @return AI 服务商详情
     */
    @GetMapping("/ai/providers/{providerId}")
    public ApiResult<AiProviderVo> getAiProviderDetail(@PathVariable Long providerId) {
        return ApiResult.ok(configCenterQueryService.getAiProviderDetail(providerId));
    }

    /**
     * 新增 AI 服务商。
     *
     * @param request 保存请求
     * @return 新增后的 AI 服务商
     */
    @PostMapping("/ai/providers")
    public ApiResult<AiProviderVo> createAiProvider(@Valid @RequestBody SaveAiProviderRequest request) {
        return ApiResult.ok(configCenterCommandService.createAiProvider(request));
    }

    /**
     * 更新 AI 服务商。
     *
     * @param providerId 服务商主键
     * @param request 保存请求
     * @return 更新后的 AI 服务商
     */
    @PutMapping("/ai/providers/{providerId}")
    public ApiResult<AiProviderVo> updateAiProvider(
        @PathVariable Long providerId,
        @Valid @RequestBody SaveAiProviderRequest request
    ) {
        return ApiResult.ok(configCenterCommandService.updateAiProvider(providerId, request));
    }

    /**
     * 删除 AI 服务商。
     *
     * @param providerId 服务商主键
     * @return 空结果
     */
    @DeleteMapping("/ai/providers/{providerId}")
    public ApiResult<Void> deleteAiProvider(@PathVariable Long providerId) {
        configCenterCommandService.deleteAiProvider(providerId);
        return ApiResult.ok(null);
    }

    /**
     * 查询 AI 模型列表。
     *
     * @param providerId 服务商主键
     * @param modelType 模型能力类型
     * @return AI 模型列表
     */
    @GetMapping("/ai/models")
    public ApiResult<List<AiModelVo>> listAiModels(
        @RequestParam(required = false) Long providerId,
        @RequestParam(required = false) String modelType
    ) {
        return ApiResult.ok(configCenterQueryService.listAiModels(providerId, modelType));
    }

    /**
     * 查询 AI 模型详情。
     *
     * @param modelId AI 模型主键
     * @return AI 模型详情
     */
    @GetMapping("/ai/models/{modelId}")
    public ApiResult<AiModelVo> getAiModelDetail(@PathVariable Long modelId) {
        return ApiResult.ok(configCenterQueryService.getAiModelDetail(modelId));
    }

    /**
     * 查询系统参数列表。
     *
     * @param settingGroup 参数分组
     * @param keyword 关键字
     * @param isEnabled 是否启用
     * @return 系统参数列表
     */
    @GetMapping("/system-settings")
    public ApiResult<List<SystemSettingVo>> listSystemSettings(
        @RequestParam(required = false) String settingGroup,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) Integer isEnabled
    ) {
        return ApiResult.ok(configCenterQueryService.listSystemSettings(settingGroup, keyword, isEnabled));
    }

    /**
     * 查询系统参数详情。
     *
     * @param settingId 系统参数主键
     * @return 系统参数详情
     */
    @GetMapping("/system-settings/{settingId}")
    public ApiResult<SystemSettingVo> getSystemSettingDetail(@PathVariable Long settingId) {
        return ApiResult.ok(configCenterQueryService.getSystemSettingDetail(settingId));
    }

    /**
     * 新增系统参数。
     *
     * @param request 保存请求
     * @return 新增后的系统参数
     */
    @PostMapping("/system-settings")
    public ApiResult<SystemSettingVo> createSystemSetting(@Valid @RequestBody SaveSystemSettingRequest request) {
        return ApiResult.ok(configCenterCommandService.createSystemSetting(request));
    }

    /**
     * 更新系统参数。
     *
     * @param settingId 系统参数主键
     * @param request 保存请求
     * @return 更新后的系统参数
     */
    @PutMapping("/system-settings/{settingId}")
    public ApiResult<SystemSettingVo> updateSystemSetting(
        @PathVariable Long settingId,
        @Valid @RequestBody SaveSystemSettingRequest request
    ) {
        return ApiResult.ok(configCenterCommandService.updateSystemSetting(settingId, request));
    }

    /**
     * 删除系统参数。
     *
     * @param settingId 系统参数主键
     * @return 空结果
     */
    @DeleteMapping("/system-settings/{settingId}")
    public ApiResult<Void> deleteSystemSetting(@PathVariable Long settingId) {
        configCenterCommandService.deleteSystemSetting(settingId);
        return ApiResult.ok(null);
    }

    /**
     * 查询 AI 动作定义列表。
     *
     * @param targetObjectType 作用对象类型
     * @param isEnabled 是否启用
     * @return AI 动作定义列表
     */
    @GetMapping("/ai/actions")
    public ApiResult<List<AiActionDefinitionVo>> listAiActionDefinitions(
        @RequestParam(required = false) String targetObjectType,
        @RequestParam(required = false) Integer isEnabled
    ) {
        return ApiResult.ok(configCenterQueryService.listAiActionDefinitions(targetObjectType, isEnabled));
    }

    /**
     * 查询 AI 动作定义详情。
     *
     * @param actionId AI 动作定义主键
     * @return AI 动作定义详情
     */
    @GetMapping("/ai/actions/{actionId}")
    public ApiResult<AiActionDefinitionVo> getAiActionDefinitionDetail(@PathVariable Long actionId) {
        return ApiResult.ok(configCenterQueryService.getAiActionDefinitionDetail(actionId));
    }

    /**
     * 新增 AI 动作定义。
     *
     * @param request 保存请求
     * @return 新增后的 AI 动作定义
     */
    @PostMapping("/ai/actions")
    public ApiResult<AiActionDefinitionVo> createAiActionDefinition(
        @Valid @RequestBody SaveAiActionDefinitionRequest request
    ) {
        return ApiResult.ok(configCenterCommandService.createAiActionDefinition(request));
    }

    /**
     * 更新 AI 动作定义。
     *
     * @param actionId 动作主键
     * @param request 保存请求
     * @return 更新后的 AI 动作定义
     */
    @PutMapping("/ai/actions/{actionId}")
    public ApiResult<AiActionDefinitionVo> updateAiActionDefinition(
        @PathVariable Long actionId,
        @Valid @RequestBody SaveAiActionDefinitionRequest request
    ) {
        return ApiResult.ok(configCenterCommandService.updateAiActionDefinition(actionId, request));
    }

    /**
     * 删除 AI 动作定义。
     *
     * @param actionId 动作主键
     * @return 空结果
     */
    @DeleteMapping("/ai/actions/{actionId}")
    public ApiResult<Void> deleteAiActionDefinition(@PathVariable Long actionId) {
        configCenterCommandService.deleteAiActionDefinition(actionId);
        return ApiResult.ok(null);
    }

    /**
     * 新增 AI 模型。
     *
     * @param request 保存请求
     * @return 新增后的 AI 模型
     */
    @PostMapping("/ai/models")
    public ApiResult<AiModelVo> createAiModel(@Valid @RequestBody SaveAiModelRequest request) {
        return ApiResult.ok(configCenterCommandService.createAiModel(request));
    }

    /**
     * 更新 AI 模型。
     *
     * @param modelId 模型主键
     * @param request 保存请求
     * @return 更新后的 AI 模型
     */
    @PutMapping("/ai/models/{modelId}")
    public ApiResult<AiModelVo> updateAiModel(
        @PathVariable Long modelId,
        @Valid @RequestBody SaveAiModelRequest request
    ) {
        return ApiResult.ok(configCenterCommandService.updateAiModel(modelId, request));
    }

    /**
     * 删除 AI 模型。
     *
     * @param modelId 模型主键
     * @return 空结果
     */
    @DeleteMapping("/ai/models/{modelId}")
    public ApiResult<Void> deleteAiModel(@PathVariable Long modelId) {
        configCenterCommandService.deleteAiModel(modelId);
        return ApiResult.ok(null);
    }

    /**
     * 查询提示词模板列表。
     *
     * @param templateType 模板类型
     * @param targetObjectType 作用对象类型
     * @param withCurrentVersion 是否返回当前版本
     * @return 提示词模板列表
     */
    @GetMapping("/prompt-templates")
    public ApiResult<List<PromptTemplateVo>> listPromptTemplates(
        @RequestParam(required = false) String templateType,
        @RequestParam(required = false) String targetObjectType,
        @RequestParam(defaultValue = "true") boolean withCurrentVersion
    ) {
        return ApiResult.ok(configCenterQueryService.listPromptTemplates(templateType, targetObjectType, withCurrentVersion));
    }

    /**
     * 查询提示词模板详情。
     *
     * @param templateId 模板主键
     * @return 提示词模板详情
     */
    @GetMapping("/prompt-templates/{templateId}")
    public ApiResult<PromptTemplateVo> getPromptTemplateDetail(@PathVariable Long templateId) {
        return ApiResult.ok(configCenterQueryService.getPromptTemplateDetail(templateId));
    }

    /**
     * 新增提示词模板。
     *
     * @param request 保存请求
     * @return 新增后的提示词模板
     */
    @PostMapping("/prompt-templates")
    public ApiResult<PromptTemplateVo> createPromptTemplate(@Valid @RequestBody SavePromptTemplateRequest request) {
        return ApiResult.ok(configCenterCommandService.createPromptTemplate(request));
    }

    /**
     * 更新提示词模板。
     *
     * @param templateId 模板主键
     * @param request 保存请求
     * @return 更新后的提示词模板
     */
    @PutMapping("/prompt-templates/{templateId}")
    public ApiResult<PromptTemplateVo> updatePromptTemplate(
        @PathVariable Long templateId,
        @Valid @RequestBody SavePromptTemplateRequest request
    ) {
        return ApiResult.ok(configCenterCommandService.updatePromptTemplate(templateId, request));
    }

    /**
     * 删除提示词模板。
     *
     * @param templateId 模板主键
     * @return 空结果
     */
    @DeleteMapping("/prompt-templates/{templateId}")
    public ApiResult<Void> deletePromptTemplate(@PathVariable Long templateId) {
        configCenterCommandService.deletePromptTemplate(templateId);
        return ApiResult.ok(null);
    }

    /**
     * 查询字段定义分组列表。
     *
     * @param withFields 是否返回字段定义
     * @param withOptions 是否返回标准选项
     * @return 字段定义分组列表
     */
    @GetMapping("/field-definition-groups")
    public ApiResult<List<FieldDefinitionGroupSimpleVo>> listFieldDefinitionGroups(
        @RequestParam(defaultValue = "true") boolean withFields,
        @RequestParam(defaultValue = "true") boolean withOptions
    ) {
        return ApiResult.ok(configCenterQueryService.listFieldDefinitionGroups(withFields, withOptions));
    }

    /**
     * 查询字段定义分组详情。
     *
     * @param groupId 分组主键
     * @param withFields 是否返回字段定义
     * @param withOptions 是否返回标准选项
     * @return 字段定义分组详情
     */
    @GetMapping("/field-definition-groups/{groupId}")
    public ApiResult<FieldDefinitionGroupSimpleVo> getFieldDefinitionGroupDetail(
        @PathVariable Long groupId,
        @RequestParam(defaultValue = "true") boolean withFields,
        @RequestParam(defaultValue = "true") boolean withOptions
    ) {
        return ApiResult.ok(configCenterQueryService.getFieldDefinitionGroupDetail(groupId, withFields, withOptions));
    }

    /**
     * 新增字段分组。
     *
     * @param request 保存请求
     * @return 新增后的字段分组
     */
    @PostMapping("/field-definition-groups")
    public ApiResult<FieldDefinitionGroupSimpleVo> createFieldDefinitionGroup(
        @Valid @RequestBody SaveFieldDefinitionGroupRequest request
    ) {
        return ApiResult.ok(configCenterCommandService.createFieldDefinitionGroup(request));
    }

    /**
     * 更新字段分组。
     *
     * @param groupId 分组主键
     * @param request 保存请求
     * @return 更新后的字段分组
     */
    @PutMapping("/field-definition-groups/{groupId}")
    public ApiResult<FieldDefinitionGroupSimpleVo> updateFieldDefinitionGroup(
        @PathVariable Long groupId,
        @Valid @RequestBody SaveFieldDefinitionGroupRequest request
    ) {
        return ApiResult.ok(configCenterCommandService.updateFieldDefinitionGroup(groupId, request));
    }

    /**
     * 删除字段分组。
     *
     * @param groupId 分组主键
     * @return 空结果
     */
    @DeleteMapping("/field-definition-groups/{groupId}")
    public ApiResult<Void> deleteFieldDefinitionGroup(@PathVariable Long groupId) {
        configCenterCommandService.deleteFieldDefinitionGroup(groupId);
        return ApiResult.ok(null);
    }

    /**
     * 新增字段定义。
     *
     * @param request 保存请求
     * @return 新增后的字段定义
     */
    @PostMapping("/field-definitions")
    public ApiResult<FieldDefinitionSimpleVo> createFieldDefinition(
        @Valid @RequestBody SaveFieldDefinitionRequest request
    ) {
        return ApiResult.ok(configCenterCommandService.createFieldDefinition(request));
    }

    /**
     * 更新字段定义。
     *
     * @param fieldId 字段主键
     * @param request 保存请求
     * @return 更新后的字段定义
     */
    @PutMapping("/field-definitions/{fieldId}")
    public ApiResult<FieldDefinitionSimpleVo> updateFieldDefinition(
        @PathVariable Long fieldId,
        @Valid @RequestBody SaveFieldDefinitionRequest request
    ) {
        return ApiResult.ok(configCenterCommandService.updateFieldDefinition(fieldId, request));
    }

    /**
     * 查询字段定义详情。
     *
     * @param fieldId 字段主键
     * @param withOptions 是否返回标准选项
     * @return 字段定义详情
     */
    @GetMapping("/field-definitions/{fieldId}")
    public ApiResult<FieldDefinitionSimpleVo> getFieldDefinitionDetail(
        @PathVariable Long fieldId,
        @RequestParam(defaultValue = "true") boolean withOptions
    ) {
        return ApiResult.ok(configCenterQueryService.getFieldDefinitionDetail(fieldId, withOptions));
    }

    /**
     * 删除字段定义。
     *
     * @param fieldId 字段主键
     * @return 空结果
     */
    @DeleteMapping("/field-definitions/{fieldId}")
    public ApiResult<Void> deleteFieldDefinition(@PathVariable Long fieldId) {
        configCenterCommandService.deleteFieldDefinition(fieldId);
        return ApiResult.ok(null);
    }

    /**
     * 新增字段标准选项。
     *
     * @param request 保存请求
     * @return 新增后的字段标准选项
     */
    @PostMapping("/field-options")
    public ApiResult<FieldOptionSimpleVo> createFieldOption(@Valid @RequestBody SaveFieldOptionRequest request) {
        return ApiResult.ok(configCenterCommandService.createFieldOption(request));
    }

    /**
     * 更新字段标准选项。
     *
     * @param optionId 选项主键
     * @param request 保存请求
     * @return 更新后的字段标准选项
     */
    @PutMapping("/field-options/{optionId}")
    public ApiResult<FieldOptionSimpleVo> updateFieldOption(
        @PathVariable Long optionId,
        @Valid @RequestBody SaveFieldOptionRequest request
    ) {
        return ApiResult.ok(configCenterCommandService.updateFieldOption(optionId, request));
    }

    /**
     * 删除字段标准选项。
     *
     * @param optionId 选项主键
     * @return 空结果
     */
    @DeleteMapping("/field-options/{optionId}")
    public ApiResult<Void> deleteFieldOption(@PathVariable Long optionId) {
        configCenterCommandService.deleteFieldOption(optionId);
        return ApiResult.ok(null);
    }

    /**
     * 查询字段标准选项详情。
     *
     * @param optionId 选项主键
     * @return 字段标准选项详情
     */
    @GetMapping("/field-options/{optionId}")
    public ApiResult<FieldOptionSimpleVo> getFieldOptionDetail(@PathVariable Long optionId) {
        return ApiResult.ok(configCenterQueryService.getFieldOptionDetail(optionId));
    }

    /**
     * 查询图片方案列表。
     *
     * @param withSlots 是否返回图片槽位定义
     * @return 图片方案列表
     */
    @GetMapping("/image-schemes")
    public ApiResult<List<ImageSchemeVo>> listImageSchemes(
        @RequestParam(defaultValue = "true") boolean withSlots
    ) {
        return ApiResult.ok(configCenterQueryService.listImageSchemes(withSlots));
    }

    /**
     * 查询图片方案详情。
     *
     * @param schemeId 方案主键
     * @param withSlots 是否返回图片图位定义
     * @return 图片方案详情
     */
    @GetMapping("/image-schemes/{schemeId}")
    public ApiResult<ImageSchemeVo> getImageSchemeDetail(
        @PathVariable Long schemeId,
        @RequestParam(defaultValue = "true") boolean withSlots
    ) {
        return ApiResult.ok(configCenterQueryService.getImageSchemeDetail(schemeId, withSlots));
    }

    /**
     * 新增图片方案。
     *
     * @param request 保存请求
     * @return 新增后的图片方案
     */
    @PostMapping("/image-schemes")
    public ApiResult<ImageSchemeVo> createImageScheme(@Valid @RequestBody SaveImageSchemeRequest request) {
        return ApiResult.ok(configCenterCommandService.createImageScheme(request));
    }

    /**
     * 更新图片方案。
     *
     * @param schemeId 方案主键
     * @param request 保存请求
     * @return 更新后的图片方案
     */
    @PutMapping("/image-schemes/{schemeId}")
    public ApiResult<ImageSchemeVo> updateImageScheme(
        @PathVariable Long schemeId,
        @Valid @RequestBody SaveImageSchemeRequest request
    ) {
        return ApiResult.ok(configCenterCommandService.updateImageScheme(schemeId, request));
    }

    /**
     * 删除图片方案。
     *
     * @param schemeId 方案主键
     * @return 空结果
     */
    @DeleteMapping("/image-schemes/{schemeId}")
    public ApiResult<Void> deleteImageScheme(@PathVariable Long schemeId) {
        configCenterCommandService.deleteImageScheme(schemeId);
        return ApiResult.ok(null);
    }

    /**
     * 新增图位定义。
     *
     * @param request 保存请求
     * @return 新增后的图位定义
     */
    @PostMapping("/image-slot-definitions")
    public ApiResult<ImageSlotDefinitionVo> createImageSlotDefinition(
        @Valid @RequestBody SaveImageSlotDefinitionRequest request
    ) {
        return ApiResult.ok(configCenterCommandService.createImageSlotDefinition(request));
    }

    /**
     * 更新图位定义。
     *
     * @param slotId 图位主键
     * @param request 保存请求
     * @return 更新后的图位定义
     */
    @PutMapping("/image-slot-definitions/{slotId}")
    public ApiResult<ImageSlotDefinitionVo> updateImageSlotDefinition(
        @PathVariable Long slotId,
        @Valid @RequestBody SaveImageSlotDefinitionRequest request
    ) {
        return ApiResult.ok(configCenterCommandService.updateImageSlotDefinition(slotId, request));
    }

    /**
     * 删除图位定义。
     *
     * @param slotId 图位主键
     * @return 空结果
     */
    @DeleteMapping("/image-slot-definitions/{slotId}")
    public ApiResult<Void> deleteImageSlotDefinition(@PathVariable Long slotId) {
        configCenterCommandService.deleteImageSlotDefinition(slotId);
        return ApiResult.ok(null);
    }

    /**
     * 查询图片图位定义详情。
     *
     * @param slotId 图位主键
     * @return 图片图位定义详情
     */
    @GetMapping("/image-slot-definitions/{slotId}")
    public ApiResult<ImageSlotDefinitionVo> getImageSlotDefinitionDetail(@PathVariable Long slotId) {
        return ApiResult.ok(configCenterQueryService.getImageSlotDefinitionDetail(slotId));
    }
}
