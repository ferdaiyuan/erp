package com.dajiaoxing.ozonworkbench.modules.configcenter.service;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dajiaoxing.ozonworkbench.common.exception.BizException;
import com.dajiaoxing.ozonworkbench.common.util.CodeGenerator;
import com.dajiaoxing.ozonworkbench.modules.configcenter.dto.SaveAiActionDefinitionRequest;
import com.dajiaoxing.ozonworkbench.modules.configcenter.dto.SaveAiModelRequest;
import com.dajiaoxing.ozonworkbench.modules.configcenter.dto.SaveAiProviderRequest;
import com.dajiaoxing.ozonworkbench.modules.configcenter.dto.SaveEnumGroupRequest;
import com.dajiaoxing.ozonworkbench.modules.configcenter.dto.SaveEnumItemRequest;
import com.dajiaoxing.ozonworkbench.modules.configcenter.dto.SaveFieldDefinitionGroupRequest;
import com.dajiaoxing.ozonworkbench.modules.configcenter.dto.SaveFieldDefinitionRequest;
import com.dajiaoxing.ozonworkbench.modules.configcenter.dto.SaveFieldOptionRequest;
import com.dajiaoxing.ozonworkbench.modules.configcenter.dto.SaveImageSchemeRequest;
import com.dajiaoxing.ozonworkbench.modules.configcenter.dto.SaveImageSlotDefinitionRequest;
import com.dajiaoxing.ozonworkbench.modules.configcenter.dto.SavePromptTemplateRequest;
import com.dajiaoxing.ozonworkbench.modules.configcenter.dto.SaveSystemSettingRequest;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.AiActionDefinitionEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.AiModelEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.AiProviderEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.EnumGroupEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.EnumItemEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.FieldDefinitionEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.FieldDefinitionGroupEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.FieldOptionEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.PromptTemplateEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.PromptTemplateVersionEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.SystemSettingEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.AiActionDefinitionMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.AiModelMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.AiProviderMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.EnumGroupMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.EnumItemMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.FieldDefinitionGroupMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.FieldDefinitionMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.FieldOptionMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.PromptTemplateMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.PromptTemplateVersionMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.SystemSettingMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.vo.AiActionDefinitionVo;
import com.dajiaoxing.ozonworkbench.modules.configcenter.vo.AiModelVo;
import com.dajiaoxing.ozonworkbench.modules.configcenter.vo.AiProviderVo;
import com.dajiaoxing.ozonworkbench.modules.configcenter.vo.EnumGroupVo;
import com.dajiaoxing.ozonworkbench.modules.configcenter.vo.EnumItemVo;
import com.dajiaoxing.ozonworkbench.modules.configcenter.vo.FieldDefinitionGroupSimpleVo;
import com.dajiaoxing.ozonworkbench.modules.configcenter.vo.FieldDefinitionSimpleVo;
import com.dajiaoxing.ozonworkbench.modules.configcenter.vo.FieldOptionSimpleVo;
import com.dajiaoxing.ozonworkbench.modules.configcenter.vo.PromptTemplateVersionVo;
import com.dajiaoxing.ozonworkbench.modules.configcenter.vo.PromptTemplateVo;
import com.dajiaoxing.ozonworkbench.modules.configcenter.vo.SystemSettingVo;
import com.dajiaoxing.ozonworkbench.modules.image.entity.ImageSchemeEntity;
import com.dajiaoxing.ozonworkbench.modules.image.entity.ImageSlotDefinitionEntity;
import com.dajiaoxing.ozonworkbench.modules.image.mapper.ImageSchemeMapper;
import com.dajiaoxing.ozonworkbench.modules.image.mapper.ImageSlotDefinitionMapper;
import com.dajiaoxing.ozonworkbench.modules.image.vo.ImageSchemeVo;
import com.dajiaoxing.ozonworkbench.modules.image.vo.ImageSlotDefinitionVo;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 配置中心写入服务。
 */
@Service
@RequiredArgsConstructor
public class ConfigCenterCommandService {

    /**
     * AI 动作定义 Mapper。
     */
    private final AiActionDefinitionMapper aiActionDefinitionMapper;

    /**
     * 枚举组 Mapper。
     */
    private final EnumGroupMapper enumGroupMapper;

    /**
     * 枚举项 Mapper。
     */
    private final EnumItemMapper enumItemMapper;
    /**
     * 字段分组 Mapper。
     */
    private final FieldDefinitionGroupMapper fieldDefinitionGroupMapper;
    /**
     * 字段定义 Mapper。
     */
    private final FieldDefinitionMapper fieldDefinitionMapper;
    /**
     * 字段标准选项 Mapper。
     */
    private final FieldOptionMapper fieldOptionMapper;
    /**
     * 提示词模板主表 Mapper。
     */
    private final PromptTemplateMapper promptTemplateMapper;
    /**
     * 提示词模板版本 Mapper。
     */
    private final PromptTemplateVersionMapper promptTemplateVersionMapper;

    /**
     * AI 服务商 Mapper。
     */
    private final AiProviderMapper aiProviderMapper;

    /**
     * AI 模型 Mapper。
     */
    private final AiModelMapper aiModelMapper;
    /**
     * 图片方案 Mapper。
     */
    private final ImageSchemeMapper imageSchemeMapper;
    /**
     * 图位定义 Mapper。
     */
    private final ImageSlotDefinitionMapper imageSlotDefinitionMapper;
    /**
     * 系统参数 Mapper。
     */
    private final SystemSettingMapper systemSettingMapper;

    /**
     * 新增枚举组。
     *
     * @param request 保存请求
     * @return 新增后的枚举组
     */
    @Transactional(rollbackFor = Exception.class)
    public EnumGroupVo createEnumGroup(SaveEnumGroupRequest request) {
        if (StringUtils.isBlank(request.getEnumGroupCode())) {
            request.setEnumGroupCode(CodeGenerator.generateUuidCode());
        }
        checkEnumGroupCodeUnique(request.getEnumGroupCode(), null);
        EnumGroupEntity entity = new EnumGroupEntity();
        fillEnumGroup(entity, request);
        enumGroupMapper.insert(entity);
        return toEnumGroupVo(entity);
    }

    /**
     * 更新枚举组。
     *
     * @param groupId 枚举组主键
     * @param request 保存请求
     * @return 更新后的枚举组
     */
    @Transactional(rollbackFor = Exception.class)
    public EnumGroupVo updateEnumGroup(Long groupId, SaveEnumGroupRequest request) {
        EnumGroupEntity entity = getEnumGroupOrThrow(groupId);
        checkEnumGroupCodeUnique(request.getEnumGroupCode(), groupId);
        fillEnumGroup(entity, request);
        enumGroupMapper.updateById(entity);
        return toEnumGroupVo(entity);
    }

    /**
     * 删除枚举组。
     *
     * @param groupId 枚举组主键
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteEnumGroup(Long groupId) {
        getEnumGroupOrThrow(groupId);
        Long itemCount = enumItemMapper.selectCount(
            Wrappers.lambdaQuery(EnumItemEntity.class)
                .eq(EnumItemEntity::getEnumGroupId, groupId)
        );
        if (itemCount != null && itemCount > 0) {
            throw new BizException("请先删除该枚举组下的枚举项");
        }
        enumGroupMapper.deleteById(groupId);
    }

    /**
     * 新增枚举项。
     *
     * @param request 保存请求
     * @return 新增后的枚举项
     */
    @Transactional(rollbackFor = Exception.class)
    public EnumItemVo createEnumItem(SaveEnumItemRequest request) {
        getEnumGroupOrThrow(request.getEnumGroupId());
        if (StringUtils.isBlank(request.getItemCode())) {
            request.setItemCode(CodeGenerator.generateUuidCode());
        }
        checkEnumItemCodeUnique(request.getEnumGroupId(), request.getItemCode(), null);
        EnumItemEntity entity = new EnumItemEntity();
        fillEnumItem(entity, request);
        enumItemMapper.insert(entity);
        return toEnumItemVo(entity);
    }

    /**
     * 更新枚举项。
     *
     * @param itemId 枚举项主键
     * @param request 保存请求
     * @return 更新后的枚举项
     */
    @Transactional(rollbackFor = Exception.class)
    public EnumItemVo updateEnumItem(Long itemId, SaveEnumItemRequest request) {
        EnumItemEntity entity = getEnumItemOrThrow(itemId);
        getEnumGroupOrThrow(request.getEnumGroupId());
        checkEnumItemCodeUnique(request.getEnumGroupId(), request.getItemCode(), itemId);
        fillEnumItem(entity, request);
        enumItemMapper.updateById(entity);
        return toEnumItemVo(entity);
    }

    /**
     * 删除枚举项。
     *
     * @param itemId 枚举项主键
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteEnumItem(Long itemId) {
        getEnumItemOrThrow(itemId);
        enumItemMapper.deleteById(itemId);
    }

    /**
     * 新增字段分组。
     *
     * @param request 保存请求
     * @return 新增后的字段分组
     */
    @Transactional(rollbackFor = Exception.class)
    public FieldDefinitionGroupSimpleVo createFieldDefinitionGroup(SaveFieldDefinitionGroupRequest request) {
        if (StringUtils.isBlank(request.getGroupCode())) {
            request.setGroupCode(CodeGenerator.generateUuidCode());
        }
        checkFieldDefinitionGroupCodeUnique(request.getGroupCode(), null);
        FieldDefinitionGroupEntity entity = new FieldDefinitionGroupEntity();
        fillFieldDefinitionGroup(entity, request);
        fieldDefinitionGroupMapper.insert(entity);
        return toFieldDefinitionGroupSimpleVo(entity);
    }

    /**
     * 更新字段分组。
     *
     * @param groupId 分组主键
     * @param request 保存请求
     * @return 更新后的字段分组
     */
    @Transactional(rollbackFor = Exception.class)
    public FieldDefinitionGroupSimpleVo updateFieldDefinitionGroup(Long groupId, SaveFieldDefinitionGroupRequest request) {
        FieldDefinitionGroupEntity entity = getFieldDefinitionGroupOrThrow(groupId);
        checkFieldDefinitionGroupCodeUnique(request.getGroupCode(), groupId);
        fillFieldDefinitionGroup(entity, request);
        fieldDefinitionGroupMapper.updateById(entity);
        return toFieldDefinitionGroupSimpleVo(entity);
    }

    /**
     * 删除字段分组。
     *
     * @param groupId 分组主键
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteFieldDefinitionGroup(Long groupId) {
        getFieldDefinitionGroupOrThrow(groupId);
        Long fieldCount = fieldDefinitionMapper.selectCount(
            Wrappers.lambdaQuery(FieldDefinitionEntity.class)
                .eq(FieldDefinitionEntity::getGroupId, groupId)
        );
        if (fieldCount != null && fieldCount > 0) {
            throw new BizException("请先删除该分组下的字段定义");
        }
        fieldDefinitionGroupMapper.deleteById(groupId);
    }

    /**
     * 新增字段定义。
     *
     * @param request 保存请求
     * @return 新增后的字段定义
     */
    @Transactional(rollbackFor = Exception.class)
    public FieldDefinitionSimpleVo createFieldDefinition(SaveFieldDefinitionRequest request) {
        if (request.getGroupId() != null) {
            getFieldDefinitionGroupOrThrow(request.getGroupId());
        }
        if (StringUtils.isBlank(request.getFieldCode())) {
            request.setFieldCode(CodeGenerator.generateUuidCode());
        }
        checkFieldDefinitionCodeUnique(request.getFieldCode(), null);
        FieldDefinitionEntity entity = new FieldDefinitionEntity();
        fillFieldDefinition(entity, request);
        fieldDefinitionMapper.insert(entity);
        return toFieldDefinitionSimpleVo(entity);
    }

    /**
     * 更新字段定义。
     *
     * @param fieldId 字段定义主键
     * @param request 保存请求
     * @return 更新后的字段定义
     */
    @Transactional(rollbackFor = Exception.class)
    public FieldDefinitionSimpleVo updateFieldDefinition(Long fieldId, SaveFieldDefinitionRequest request) {
        FieldDefinitionEntity entity = getFieldDefinitionOrThrow(fieldId);
        if (request.getGroupId() != null) {
            getFieldDefinitionGroupOrThrow(request.getGroupId());
        }
        checkFieldDefinitionCodeUnique(request.getFieldCode(), fieldId);
        fillFieldDefinition(entity, request);
        fieldDefinitionMapper.updateById(entity);
        return toFieldDefinitionSimpleVo(entity);
    }

    /**
     * 删除字段定义。
     *
     * @param fieldId 字段定义主键
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteFieldDefinition(Long fieldId) {
        getFieldDefinitionOrThrow(fieldId);
        Long optionCount = fieldOptionMapper.selectCount(
            Wrappers.lambdaQuery(FieldOptionEntity.class)
                .eq(FieldOptionEntity::getFieldDefinitionId, fieldId)
        );
        if (optionCount != null && optionCount > 0) {
            throw new BizException("请先删除该字段下的标准选项");
        }
        fieldDefinitionMapper.deleteById(fieldId);
    }

    /**
     * 新增字段标准选项。
     *
     * @param request 保存请求
     * @return 新增后的字段标准选项
     */
    @Transactional(rollbackFor = Exception.class)
    public FieldOptionSimpleVo createFieldOption(SaveFieldOptionRequest request) {
        getFieldDefinitionOrThrow(request.getFieldDefinitionId());
        if (StringUtils.isBlank(request.getOptionCode())) {
            request.setOptionCode(CodeGenerator.generateUuidCode());
        }
        checkFieldOptionCodeUnique(request.getFieldDefinitionId(), request.getOptionCode(), null);
        FieldOptionEntity entity = new FieldOptionEntity();
        fillFieldOption(entity, request);
        fieldOptionMapper.insert(entity);
        return toFieldOptionSimpleVo(entity);
    }

    /**
     * 更新字段标准选项。
     *
     * @param optionId 选项主键
     * @param request 保存请求
     * @return 更新后的字段标准选项
     */
    @Transactional(rollbackFor = Exception.class)
    public FieldOptionSimpleVo updateFieldOption(Long optionId, SaveFieldOptionRequest request) {
        FieldOptionEntity entity = getFieldOptionOrThrow(optionId);
        getFieldDefinitionOrThrow(request.getFieldDefinitionId());
        checkFieldOptionCodeUnique(request.getFieldDefinitionId(), request.getOptionCode(), optionId);
        fillFieldOption(entity, request);
        fieldOptionMapper.updateById(entity);
        return toFieldOptionSimpleVo(entity);
    }

    /**
     * 删除字段标准选项。
     *
     * @param optionId 选项主键
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteFieldOption(Long optionId) {
        getFieldOptionOrThrow(optionId);
        fieldOptionMapper.deleteById(optionId);
    }

    /**
     * 新增 AI 服务商。
     *
     * @param request 保存请求
     * @return 新增后的 AI 服务商
     */
    @Transactional(rollbackFor = Exception.class)
    public AiProviderVo createAiProvider(SaveAiProviderRequest request) {
        if (StringUtils.isBlank(request.getProviderCode())) {
            request.setProviderCode(CodeGenerator.generateUuidCode());
        }
        checkAiProviderCodeUnique(request.getProviderCode(), null);
        AiProviderEntity entity = new AiProviderEntity();
        fillAiProvider(entity, request);
        aiProviderMapper.insert(entity);
        return toAiProviderVo(entity);
    }

    /**
     * 更新 AI 服务商。
     *
     * @param providerId 服务商主键
     * @param request 保存请求
     * @return 更新后的 AI 服务商
     */
    @Transactional(rollbackFor = Exception.class)
    public AiProviderVo updateAiProvider(Long providerId, SaveAiProviderRequest request) {
        AiProviderEntity entity = getAiProviderOrThrow(providerId);
        checkAiProviderCodeUnique(request.getProviderCode(), providerId);
        fillAiProvider(entity, request);
        aiProviderMapper.updateById(entity);
        return toAiProviderVo(entity);
    }

    /**
     * 删除 AI 服务商。
     *
     * @param providerId 服务商主键
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteAiProvider(Long providerId) {
        getAiProviderOrThrow(providerId);
        Long modelCount = aiModelMapper.selectCount(
            Wrappers.lambdaQuery(AiModelEntity.class)
                .eq(AiModelEntity::getProviderId, providerId)
        );
        if (modelCount != null && modelCount > 0) {
            throw new BizException("请先删除该服务商下的模型");
        }
        aiProviderMapper.deleteById(providerId);
    }

    /**
     * 新增 AI 模型。
     *
     * @param request 保存请求
     * @return 新增后的 AI 模型
     */
    @Transactional(rollbackFor = Exception.class)
    public AiModelVo createAiModel(SaveAiModelRequest request) {
        getAiProviderOrThrow(request.getProviderId());
        if (StringUtils.isBlank(request.getModelCode())) {
            request.setModelCode(CodeGenerator.generateUuidCode());
        }
        checkAiModelCodeUnique(request.getProviderId(), request.getModelCode(), null);
        AiModelEntity entity = new AiModelEntity();
        fillAiModel(entity, request);
        aiModelMapper.insert(entity);
        return toAiModelVo(entity);
    }

    /**
     * 更新 AI 模型。
     *
     * @param modelId 模型主键
     * @param request 保存请求
     * @return 更新后的 AI 模型
     */
    @Transactional(rollbackFor = Exception.class)
    public AiModelVo updateAiModel(Long modelId, SaveAiModelRequest request) {
        AiModelEntity entity = getAiModelOrThrow(modelId);
        getAiProviderOrThrow(request.getProviderId());
        checkAiModelCodeUnique(request.getProviderId(), request.getModelCode(), modelId);
        fillAiModel(entity, request);
        aiModelMapper.updateById(entity);
        return toAiModelVo(entity);
    }

    /**
     * 删除 AI 模型。
     *
     * @param modelId 模型主键
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteAiModel(Long modelId) {
        getAiModelOrThrow(modelId);
        aiModelMapper.deleteById(modelId);
    }

    /**
     * 新增 AI 动作定义。
     *
     * @param request 保存请求
     * @return 新增后的 AI 动作定义
     */
    @Transactional(rollbackFor = Exception.class)
    public AiActionDefinitionVo createAiActionDefinition(SaveAiActionDefinitionRequest request) {
        if (StringUtils.isBlank(request.getActionCode())) {
            request.setActionCode(CodeGenerator.generateUuidCode());
        }
        checkAiActionCodeUnique(request.getActionCode(), null);
        if (request.getDefaultPromptTemplateId() != null) {
            getPromptTemplateOrThrow(request.getDefaultPromptTemplateId());
        }
        if (request.getDefaultModelId() != null) {
            getAiModelOrThrow(request.getDefaultModelId());
        }
        AiActionDefinitionEntity entity = new AiActionDefinitionEntity();
        fillAiActionDefinition(entity, request);
        aiActionDefinitionMapper.insert(entity);
        return toAiActionDefinitionVo(entity);
    }

    /**
     * 更新 AI 动作定义。
     *
     * @param actionId 动作主键
     * @param request 保存请求
     * @return 更新后的 AI 动作定义
     */
    @Transactional(rollbackFor = Exception.class)
    public AiActionDefinitionVo updateAiActionDefinition(Long actionId, SaveAiActionDefinitionRequest request) {
        AiActionDefinitionEntity entity = getAiActionDefinitionOrThrow(actionId);
        checkAiActionCodeUnique(request.getActionCode(), actionId);
        if (request.getDefaultPromptTemplateId() != null) {
            getPromptTemplateOrThrow(request.getDefaultPromptTemplateId());
        }
        if (request.getDefaultModelId() != null) {
            getAiModelOrThrow(request.getDefaultModelId());
        }
        fillAiActionDefinition(entity, request);
        aiActionDefinitionMapper.updateById(entity);
        return toAiActionDefinitionVo(entity);
    }

    /**
     * 删除 AI 动作定义。
     *
     * @param actionId 动作主键
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteAiActionDefinition(Long actionId) {
        getAiActionDefinitionOrThrow(actionId);
        aiActionDefinitionMapper.deleteById(actionId);
    }

    /**
     * 新增系统参数。
     *
     * @param request 保存请求
     * @return 新增后的系统参数
     */
    @Transactional(rollbackFor = Exception.class)
    public SystemSettingVo createSystemSetting(SaveSystemSettingRequest request) {
        checkSystemSettingUnique(request.getSettingGroup(), request.getSettingKey(), null);
        SystemSettingEntity entity = new SystemSettingEntity();
        fillSystemSetting(entity, request);
        systemSettingMapper.insert(entity);
        return toSystemSettingVo(entity);
    }

    /**
     * 更新系统参数。
     *
     * @param settingId 系统参数主键
     * @param request 保存请求
     * @return 更新后的系统参数
     */
    @Transactional(rollbackFor = Exception.class)
    public SystemSettingVo updateSystemSetting(Long settingId, SaveSystemSettingRequest request) {
        SystemSettingEntity entity = getSystemSettingOrThrow(settingId);
        checkSystemSettingUnique(request.getSettingGroup(), request.getSettingKey(), settingId);
        fillSystemSetting(entity, request);
        systemSettingMapper.updateById(entity);
        return toSystemSettingVo(entity);
    }

    /**
     * 删除系统参数。
     *
     * @param settingId 系统参数主键
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteSystemSetting(Long settingId) {
        getSystemSettingOrThrow(settingId);
        systemSettingMapper.deleteById(settingId);
    }

    /**
     * 新增提示词模板。
     *
     * @param request 保存请求
     * @return 新增后的提示词模板
     */
    @Transactional(rollbackFor = Exception.class)
    public PromptTemplateVo createPromptTemplate(SavePromptTemplateRequest request) {
        if (StringUtils.isBlank(request.getTemplateCode())) {
            request.setTemplateCode(CodeGenerator.generateUuidCode());
        }
        checkPromptTemplateCodeUnique(request.getTemplateCode(), null);
        if (request.getDefaultModelId() != null) {
            getAiModelOrThrow(request.getDefaultModelId());
        }
        PromptTemplateEntity entity = new PromptTemplateEntity();
        fillPromptTemplate(entity, request);
        promptTemplateMapper.insert(entity);
        PromptTemplateVersionEntity versionEntity = createPromptTemplateVersion(entity.getId(), request, 1);
        return toPromptTemplateVo(entity, versionEntity);
    }

    /**
     * 更新提示词模板。
     *
     * @param templateId 模板主键
     * @param request 保存请求
     * @return 更新后的提示词模板
     */
    @Transactional(rollbackFor = Exception.class)
    public PromptTemplateVo updatePromptTemplate(Long templateId, SavePromptTemplateRequest request) {
        PromptTemplateEntity entity = getPromptTemplateOrThrow(templateId);
        checkPromptTemplateCodeUnique(request.getTemplateCode(), templateId);
        if (request.getDefaultModelId() != null) {
            getAiModelOrThrow(request.getDefaultModelId());
        }
        fillPromptTemplate(entity, request);
        promptTemplateMapper.updateById(entity);
        PromptTemplateVersionEntity currentVersion = getCurrentPromptTemplateVersion(templateId);
        if (currentVersion == null) {
            currentVersion = createPromptTemplateVersion(templateId, request, 1);
        } else if (isPromptTemplateVersionChanged(currentVersion, request)) {
            promptTemplateVersionMapper.update(
                null,
                Wrappers.lambdaUpdate(PromptTemplateVersionEntity.class)
                    .eq(PromptTemplateVersionEntity::getTemplateId, templateId)
                    .eq(PromptTemplateVersionEntity::getIsCurrent, 1)
                    .set(PromptTemplateVersionEntity::getIsCurrent, 0)
            );
            currentVersion = createPromptTemplateVersion(templateId, request, currentVersion.getVersionNo() + 1);
        }
        return toPromptTemplateVo(entity, currentVersion);
    }

    /**
     * 删除提示词模板。
     *
     * @param templateId 模板主键
     */
    @Transactional(rollbackFor = Exception.class)
    public void deletePromptTemplate(Long templateId) {
        getPromptTemplateOrThrow(templateId);
        promptTemplateMapper.deleteById(templateId);
        promptTemplateVersionMapper.delete(
            Wrappers.lambdaQuery(PromptTemplateVersionEntity.class)
                .eq(PromptTemplateVersionEntity::getTemplateId, templateId)
        );
    }

    /**
     * 新增图片方案。
     *
     * @param request 保存请求
     * @return 新增后的图片方案
     */
    @Transactional(rollbackFor = Exception.class)
    public ImageSchemeVo createImageScheme(SaveImageSchemeRequest request) {
        if (StringUtils.isBlank(request.getSchemeCode())) {
            request.setSchemeCode(CodeGenerator.generateUuidCode());
        }
        checkImageSchemeCodeUnique(request.getSchemeCode(), null);
        if (request.getIsDefault() != null && request.getIsDefault() == 1) {
            clearDefaultImageScheme();
        }
        ImageSchemeEntity entity = new ImageSchemeEntity();
        fillImageScheme(entity, request);
        imageSchemeMapper.insert(entity);
        return toImageSchemeVo(entity);
    }

    /**
     * 更新图片方案。
     *
     * @param schemeId 方案主键
     * @param request 保存请求
     * @return 更新后的图片方案
     */
    @Transactional(rollbackFor = Exception.class)
    public ImageSchemeVo updateImageScheme(Long schemeId, SaveImageSchemeRequest request) {
        ImageSchemeEntity entity = getImageSchemeOrThrow(schemeId);
        checkImageSchemeCodeUnique(request.getSchemeCode(), schemeId);
        if (request.getIsDefault() != null && request.getIsDefault() == 1) {
            clearDefaultImageScheme();
        }
        fillImageScheme(entity, request);
        imageSchemeMapper.updateById(entity);
        return toImageSchemeVo(entity);
    }

    /**
     * 删除图片方案。
     *
     * @param schemeId 方案主键
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteImageScheme(Long schemeId) {
        getImageSchemeOrThrow(schemeId);
        Long slotCount = imageSlotDefinitionMapper.selectCount(
            Wrappers.lambdaQuery(ImageSlotDefinitionEntity.class)
                .eq(ImageSlotDefinitionEntity::getSchemeId, schemeId)
        );
        if (slotCount != null && slotCount > 0) {
            throw new BizException("请先删除该图片方案下的图位定义");
        }
        imageSchemeMapper.deleteById(schemeId);
    }

    /**
     * 新增图位定义。
     *
     * @param request 保存请求
     * @return 新增后的图位定义
     */
    @Transactional(rollbackFor = Exception.class)
    public ImageSlotDefinitionVo createImageSlotDefinition(SaveImageSlotDefinitionRequest request) {
        getImageSchemeOrThrow(request.getSchemeId());
        if (StringUtils.isBlank(request.getSlotCode())) {
            request.setSlotCode(CodeGenerator.generateUuidCode());
        }
        checkImageSlotCodeUnique(request.getSchemeId(), request.getSlotCode(), null);
        ImageSlotDefinitionEntity entity = new ImageSlotDefinitionEntity();
        fillImageSlotDefinition(entity, request);
        imageSlotDefinitionMapper.insert(entity);
        return toImageSlotDefinitionVo(entity);
    }

    /**
     * 更新图位定义。
     *
     * @param slotId 图位主键
     * @param request 保存请求
     * @return 更新后的图位定义
     */
    @Transactional(rollbackFor = Exception.class)
    public ImageSlotDefinitionVo updateImageSlotDefinition(Long slotId, SaveImageSlotDefinitionRequest request) {
        ImageSlotDefinitionEntity entity = getImageSlotDefinitionOrThrow(slotId);
        getImageSchemeOrThrow(request.getSchemeId());
        checkImageSlotCodeUnique(request.getSchemeId(), request.getSlotCode(), slotId);
        fillImageSlotDefinition(entity, request);
        imageSlotDefinitionMapper.updateById(entity);
        return toImageSlotDefinitionVo(entity);
    }

    /**
     * 删除图位定义。
     *
     * @param slotId 图位主键
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteImageSlotDefinition(Long slotId) {
        getImageSlotDefinitionOrThrow(slotId);
        imageSlotDefinitionMapper.deleteById(slotId);
    }

    /**
     * 校验枚举组编码唯一性。
     *
     * @param groupCode 枚举组编码
     * @param excludeId 排除的主键
     */
    private void checkEnumGroupCodeUnique(String groupCode, Long excludeId) {
        Long count = enumGroupMapper.selectCount(
            Wrappers.lambdaQuery(EnumGroupEntity.class)
                .eq(EnumGroupEntity::getEnumGroupCode, groupCode.trim())
                .ne(excludeId != null, EnumGroupEntity::getId, excludeId)
        );
        if (count != null && count > 0) {
            throw new BizException("枚举组编码已存在");
        }
    }

    /**
     * 校验枚举项编码唯一性。
     *
     * @param groupId 枚举组主键
     * @param itemCode 枚举项编码
     * @param excludeId 排除的主键
     */
    private void checkEnumItemCodeUnique(Long groupId, String itemCode, Long excludeId) {
        Long count = enumItemMapper.selectCount(
            Wrappers.lambdaQuery(EnumItemEntity.class)
                .eq(EnumItemEntity::getEnumGroupId, groupId)
                .eq(EnumItemEntity::getItemCode, itemCode.trim())
                .ne(excludeId != null, EnumItemEntity::getId, excludeId)
        );
        if (count != null && count > 0) {
            throw new BizException("同一枚举组下的枚举项编码已存在");
        }
    }

    /**
     * 校验 AI 服务商编码唯一性。
     *
     * @param providerCode 服务商编码
     * @param excludeId 排除的主键
     */
    private void checkAiProviderCodeUnique(String providerCode, Long excludeId) {
        Long count = aiProviderMapper.selectCount(
            Wrappers.lambdaQuery(AiProviderEntity.class)
                .eq(AiProviderEntity::getProviderCode, providerCode.trim())
                .ne(excludeId != null, AiProviderEntity::getId, excludeId)
        );
        if (count != null && count > 0) {
            throw new BizException("AI 服务商编码已存在");
        }
    }

    /**
     * 校验 AI 模型编码唯一性。
     *
     * @param providerId 服务商主键
     * @param modelCode 模型编码
     * @param excludeId 排除的主键
     */
    private void checkAiModelCodeUnique(Long providerId, String modelCode, Long excludeId) {
        Long count = aiModelMapper.selectCount(
            Wrappers.lambdaQuery(AiModelEntity.class)
                .eq(AiModelEntity::getProviderId, providerId)
                .eq(AiModelEntity::getModelCode, modelCode.trim())
                .ne(excludeId != null, AiModelEntity::getId, excludeId)
        );
        if (count != null && count > 0) {
            throw new BizException("同一服务商下的模型编码已存在");
        }
    }

    /**
     * 校验提示词模板编码唯一性。
     *
     * @param templateCode 模板编码
     * @param excludeId 排除的主键
     */
    private void checkPromptTemplateCodeUnique(String templateCode, Long excludeId) {
        Long count = promptTemplateMapper.selectCount(
            Wrappers.lambdaQuery(PromptTemplateEntity.class)
                .eq(PromptTemplateEntity::getTemplateCode, templateCode.trim())
                .ne(excludeId != null, PromptTemplateEntity::getId, excludeId)
        );
        if (count != null && count > 0) {
            throw new BizException("提示词模板编码已存在");
        }
    }

    /**
     * 校验字段分组编码唯一性。
     *
     * @param groupCode 分组编码
     * @param excludeId 排除的主键
     */
    private void checkFieldDefinitionGroupCodeUnique(String groupCode, Long excludeId) {
        Long count = fieldDefinitionGroupMapper.selectCount(
            Wrappers.lambdaQuery(FieldDefinitionGroupEntity.class)
                .eq(FieldDefinitionGroupEntity::getGroupCode, groupCode.trim())
                .ne(excludeId != null, FieldDefinitionGroupEntity::getId, excludeId)
        );
        if (count != null && count > 0) {
            throw new BizException("字段分组编码已存在");
        }
    }

    /**
     * 校验字段编码唯一性。
     *
     * @param fieldCode 字段编码
     * @param excludeId 排除的主键
     */
    private void checkFieldDefinitionCodeUnique(String fieldCode, Long excludeId) {
        Long count = fieldDefinitionMapper.selectCount(
            Wrappers.lambdaQuery(FieldDefinitionEntity.class)
                .eq(FieldDefinitionEntity::getFieldCode, fieldCode.trim())
                .ne(excludeId != null, FieldDefinitionEntity::getId, excludeId)
        );
        if (count != null && count > 0) {
            throw new BizException("字段编码已存在");
        }
    }

    /**
     * 校验字段标准选项编码唯一性。
     *
     * @param fieldDefinitionId 字段定义主键
     * @param optionCode 选项编码
     * @param excludeId 排除的主键
     */
    private void checkFieldOptionCodeUnique(Long fieldDefinitionId, String optionCode, Long excludeId) {
        Long count = fieldOptionMapper.selectCount(
            Wrappers.lambdaQuery(FieldOptionEntity.class)
                .eq(FieldOptionEntity::getFieldDefinitionId, fieldDefinitionId)
                .eq(FieldOptionEntity::getOptionCode, optionCode.trim())
                .ne(excludeId != null, FieldOptionEntity::getId, excludeId)
        );
        if (count != null && count > 0) {
            throw new BizException("同一字段下的标准选项编码已存在");
        }
    }

    /**
     * 校验图片方案编码唯一性。
     *
     * @param schemeCode 方案编码
     * @param excludeId 排除的主键
     */
    private void checkImageSchemeCodeUnique(String schemeCode, Long excludeId) {
        Long count = imageSchemeMapper.selectCount(
            Wrappers.lambdaQuery(ImageSchemeEntity.class)
                .eq(ImageSchemeEntity::getSchemeCode, schemeCode.trim())
                .ne(excludeId != null, ImageSchemeEntity::getId, excludeId)
        );
        if (count != null && count > 0) {
            throw new BizException("图片方案编码已存在");
        }
    }

    /**
     * 校验图位编码唯一性。
     *
     * @param schemeId 方案主键
     * @param slotCode 图位编码
     * @param excludeId 排除的主键
     */
    private void checkImageSlotCodeUnique(Long schemeId, String slotCode, Long excludeId) {
        Long count = imageSlotDefinitionMapper.selectCount(
            Wrappers.lambdaQuery(ImageSlotDefinitionEntity.class)
                .eq(ImageSlotDefinitionEntity::getSchemeId, schemeId)
                .eq(ImageSlotDefinitionEntity::getSlotCode, slotCode.trim())
                .ne(excludeId != null, ImageSlotDefinitionEntity::getId, excludeId)
        );
        if (count != null && count > 0) {
            throw new BizException("同一图片方案下的图位编码已存在");
        }
    }

    /**
     * 校验 AI 动作编码唯一性。
     *
     * @param actionCode 动作编码
     * @param excludeId 排除的主键
     */
    private void checkAiActionCodeUnique(String actionCode, Long excludeId) {
        Long count = aiActionDefinitionMapper.selectCount(
            Wrappers.lambdaQuery(AiActionDefinitionEntity.class)
                .eq(AiActionDefinitionEntity::getActionCode, actionCode.trim())
                .ne(excludeId != null, AiActionDefinitionEntity::getId, excludeId)
        );
        if (count != null && count > 0) {
            throw new BizException("AI 动作编码已存在");
        }
    }

    /**
     * 校验系统参数分组和参数键的唯一性。
     *
     * @param settingGroup 参数分组
     * @param settingKey 参数键
     * @param excludeId 排除的主键
     */
    private void checkSystemSettingUnique(String settingGroup, String settingKey, Long excludeId) {
        Long count = systemSettingMapper.selectCount(
            Wrappers.lambdaQuery(SystemSettingEntity.class)
                .eq(SystemSettingEntity::getSettingGroup, settingGroup.trim())
                .eq(SystemSettingEntity::getSettingKey, settingKey.trim())
                .ne(excludeId != null, SystemSettingEntity::getId, excludeId)
        );
        if (count != null && count > 0) {
            throw new BizException("同一分组下的参数键不能重复");
        }
    }

    /**
     * 查询枚举组，不存在时抛出异常。
     *
     * @param groupId 枚举组主键
     * @return 枚举组实体
     */
    private EnumGroupEntity getEnumGroupOrThrow(Long groupId) {
        EnumGroupEntity entity = enumGroupMapper.selectById(groupId);
        if (entity == null) {
            throw new BizException("枚举组不存在");
        }
        return entity;
    }

    /**
     * 查询枚举项，不存在时抛出异常。
     *
     * @param itemId 枚举项主键
     * @return 枚举项实体
     */
    private EnumItemEntity getEnumItemOrThrow(Long itemId) {
        EnumItemEntity entity = enumItemMapper.selectById(itemId);
        if (entity == null) {
            throw new BizException("枚举项不存在");
        }
        return entity;
    }

    /**
     * 查询 AI 服务商，不存在时抛出异常。
     *
     * @param providerId 服务商主键
     * @return AI 服务商实体
     */
    private AiProviderEntity getAiProviderOrThrow(Long providerId) {
        AiProviderEntity entity = aiProviderMapper.selectById(providerId);
        if (entity == null) {
            throw new BizException("AI 服务商不存在");
        }
        return entity;
    }

    /**
     * 查询字段分组，不存在时抛出异常。
     *
     * @param groupId 分组主键
     * @return 字段分组实体
     */
    private FieldDefinitionGroupEntity getFieldDefinitionGroupOrThrow(Long groupId) {
        FieldDefinitionGroupEntity entity = fieldDefinitionGroupMapper.selectById(groupId);
        if (entity == null) {
            throw new BizException("字段分组不存在");
        }
        return entity;
    }

    /**
     * 查询字段定义，不存在时抛出异常。
     *
     * @param fieldId 字段定义主键
     * @return 字段定义实体
     */
    private FieldDefinitionEntity getFieldDefinitionOrThrow(Long fieldId) {
        FieldDefinitionEntity entity = fieldDefinitionMapper.selectById(fieldId);
        if (entity == null) {
            throw new BizException("字段定义不存在");
        }
        return entity;
    }

    /**
     * 查询字段标准选项，不存在时抛出异常。
     *
     * @param optionId 选项主键
     * @return 字段标准选项实体
     */
    private FieldOptionEntity getFieldOptionOrThrow(Long optionId) {
        FieldOptionEntity entity = fieldOptionMapper.selectById(optionId);
        if (entity == null) {
            throw new BizException("字段标准选项不存在");
        }
        return entity;
    }

    private boolean isValidFieldType(String fieldType) {
        // 定义有效的字段类型列表
        List<String> validTypes = List.of("TEXT", "NUMBER", "ENUM", "BOOLEAN", "DATE", "DATETIME", "IMAGE", "MULTI_TEXT");
        return validTypes.contains(fieldType);
    }

    /**
     * 查询 AI 模型，不存在时抛出异常。
     *
     * @param modelId 模型主键
     * @return AI 模型实体
     */
    private AiModelEntity getAiModelOrThrow(Long modelId) {
        AiModelEntity entity = aiModelMapper.selectById(modelId);
        if (entity == null) {
            throw new BizException("AI 模型不存在");
        }
        return entity;
    }

    /**
     * 查询提示词模板，不存在时抛出异常。
     *
     * @param templateId 模板主键
     * @return 提示词模板实体
     */
    private PromptTemplateEntity getPromptTemplateOrThrow(Long templateId) {
        PromptTemplateEntity entity = promptTemplateMapper.selectById(templateId);
        if (entity == null) {
            throw new BizException("提示词模板不存在");
        }
        return entity;
    }

    /**
     * 查询图片方案，不存在时抛出异常。
     *
     * @param schemeId 图片方案主键
     * @return 图片方案实体
     */
    private ImageSchemeEntity getImageSchemeOrThrow(Long schemeId) {
        ImageSchemeEntity entity = imageSchemeMapper.selectById(schemeId);
        if (entity == null) {
            throw new BizException("图片方案不存在");
        }
        return entity;
    }

    /**
     * 查询图位定义，不存在时抛出异常。
     *
     * @param slotId 图位主键
     * @return 图位定义实体
     */
    private ImageSlotDefinitionEntity getImageSlotDefinitionOrThrow(Long slotId) {
        ImageSlotDefinitionEntity entity = imageSlotDefinitionMapper.selectById(slotId);
        if (entity == null) {
            throw new BizException("图位定义不存在");
        }
        return entity;
    }

    /**
     * 查询 AI 动作定义，不存在时抛出异常。
     *
     * @param actionId 动作主键
     * @return AI 动作定义实体
     */
    private AiActionDefinitionEntity getAiActionDefinitionOrThrow(Long actionId) {
        AiActionDefinitionEntity entity = aiActionDefinitionMapper.selectById(actionId);
        if (entity == null) {
            throw new BizException("AI 动作定义不存在");
        }
        return entity;
    }

    /**
     * 查询系统参数，不存在时抛出异常。
     *
     * @param settingId 系统参数主键
     * @return 系统参数实体
     */
    private SystemSettingEntity getSystemSettingOrThrow(Long settingId) {
        SystemSettingEntity entity = systemSettingMapper.selectById(settingId);
        if (entity == null) {
            throw new BizException("系统参数不存在");
        }
        return entity;
    }

    /**
     * 将保存请求写入枚举组实体。
     *
     * @param entity 枚举组实体
     * @param request 保存请求
     */
    private void fillEnumGroup(EnumGroupEntity entity, SaveEnumGroupRequest request) {
        entity.setEnumGroupCode(request.getEnumGroupCode().trim());
        entity.setEnumGroupName(request.getEnumGroupName().trim());
        entity.setDescription(StringUtils.isBlank(request.getDescription()) ? "" : request.getDescription().trim());
        entity.setIsEnabled(request.getIsEnabled() == null ? 1 : request.getIsEnabled());
        entity.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
    }

    /**
     * 将保存请求写入 AI 动作定义实体。
     *
     * @param entity AI 动作定义实体
     * @param request 保存请求
     */
    private void fillAiActionDefinition(AiActionDefinitionEntity entity, SaveAiActionDefinitionRequest request) {
        entity.setActionCode(request.getActionCode().trim());
        entity.setActionName(request.getActionName().trim());
        entity.setTargetObjectType(request.getTargetObjectType().trim());
        entity.setInputScopeJson(StringUtils.isBlank(request.getInputScopeJson()) ? null : request.getInputScopeJson().trim());
        entity.setOutputTargetType(request.getOutputTargetType().trim());
        entity.setDefaultPromptTemplateId(request.getDefaultPromptTemplateId());
        entity.setDefaultModelId(request.getDefaultModelId());
        entity.setAllowMultiCandidate(request.getAllowMultiCandidate() == null ? 1 : request.getAllowMultiCandidate());
        entity.setRequireManualConfirm(request.getRequireManualConfirm() == null ? 1 : request.getRequireManualConfirm());
        entity.setIsEnabled(request.getIsEnabled() == null ? 1 : request.getIsEnabled());
        entity.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        entity.setRemark(StringUtils.isBlank(request.getRemark()) ? "" : request.getRemark().trim());
    }

    /**
     * 将保存请求写入系统参数实体。
     *
     * @param entity 系统参数实体
     * @param request 保存请求
     */
    private void fillSystemSetting(SystemSettingEntity entity, SaveSystemSettingRequest request) {
        entity.setSettingGroup(request.getSettingGroup().trim());
        entity.setSettingKey(request.getSettingKey().trim());
        entity.setSettingName(request.getSettingName().trim());
        entity.setSettingValue(request.getSettingValue().trim());
        entity.setValueType(StringUtils.isBlank(request.getValueType()) ? "string" : request.getValueType().trim());
        entity.setIsEnabled(request.getIsEnabled() == null ? 1 : request.getIsEnabled());
        entity.setRemark(StringUtils.isBlank(request.getRemark()) ? "" : request.getRemark().trim());
    }

    /**
     * 将保存请求写入枚举项实体。
     *
     * @param entity 枚举项实体
     * @param request 保存请求
     */
    private void fillEnumItem(EnumItemEntity entity, SaveEnumItemRequest request) {
        entity.setEnumGroupId(request.getEnumGroupId());
        entity.setItemCode(request.getItemCode().trim());
        entity.setItemName(request.getItemName().trim());
        entity.setItemValue(request.getItemValue().trim());
        entity.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        entity.setIsEnabled(request.getIsEnabled() == null ? 1 : request.getIsEnabled());
        entity.setRemark(StringUtils.isBlank(request.getRemark()) ? "" : request.getRemark().trim());
    }

    /**
     * 将保存请求写入 AI 服务商实体。
     *
     * @param entity AI 服务商实体
     * @param request 保存请求
     */
    private void fillAiProvider(AiProviderEntity entity, SaveAiProviderRequest request) {
        entity.setProviderCode(request.getProviderCode().trim());
        entity.setProviderName(request.getProviderName().trim());
        entity.setBaseUrl(request.getBaseUrl().trim());
        entity.setApiKey(StringUtils.isBlank(request.getApiKey()) ? "" : request.getApiKey().trim());
        entity.setProviderType(StringUtils.isBlank(request.getProviderType()) ? "openai_compatible" : request.getProviderType().trim());
        entity.setTimeoutSeconds(request.getTimeoutSeconds() == null ? 120 : request.getTimeoutSeconds());
        entity.setIsEnabled(request.getIsEnabled() == null ? 1 : request.getIsEnabled());
        entity.setRemark(StringUtils.isBlank(request.getRemark()) ? "" : request.getRemark().trim());
    }

    /**
     * 将保存请求写入 AI 模型实体。
     *
     * @param entity AI 模型实体
     * @param request 保存请求
     */
    private void fillAiModel(AiModelEntity entity, SaveAiModelRequest request) {
        entity.setProviderId(request.getProviderId());
        entity.setModelCode(request.getModelCode().trim());
        entity.setModelName(request.getModelName().trim());
        entity.setCapabilityType(request.getCapabilityType().trim());
        entity.setInputMode(StringUtils.isBlank(request.getInputMode()) ? "text" : request.getInputMode().trim());
        entity.setOutputMode(StringUtils.isBlank(request.getOutputMode()) ? "text" : request.getOutputMode().trim());
        entity.setIsEnabled(request.getIsEnabled() == null ? 1 : request.getIsEnabled());
        entity.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        entity.setRemark(StringUtils.isBlank(request.getRemark()) ? "" : request.getRemark().trim());
    }

    /**
     * 将保存请求写入提示词模板主表实体。
     *
     * @param entity 提示词模板主表实体
     * @param request 保存请求
     */
    private void fillPromptTemplate(PromptTemplateEntity entity, SavePromptTemplateRequest request) {
        entity.setTemplateCode(request.getTemplateCode().trim());
        entity.setTemplateName(request.getTemplateName().trim());
        entity.setTemplateType(request.getTemplateType().trim());
        entity.setTargetObjectType(request.getTargetObjectType().trim());
        entity.setDescription(StringUtils.isBlank(request.getDescription()) ? "" : request.getDescription().trim());
        entity.setIsEnabled(request.getIsEnabled() == null ? 1 : request.getIsEnabled());
    }

    /**
     * 将保存请求写入字段分组实体。
     *
     * @param entity 字段分组实体
     * @param request 保存请求
     */
    private void fillFieldDefinitionGroup(FieldDefinitionGroupEntity entity, SaveFieldDefinitionGroupRequest request) {
        entity.setGroupCode(request.getGroupCode().trim());
        entity.setGroupName(request.getGroupName().trim());
        entity.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        entity.setIsEnabled(request.getIsEnabled() == null ? 1 : request.getIsEnabled());
        entity.setRemark(StringUtils.isBlank(request.getRemark()) ? "" : request.getRemark().trim());
    }

    /**
     * 将保存请求写入字段定义实体。
     *
     * @param entity 字段定义实体
     * @param request 保存请求
     */
    private void fillFieldDefinition(FieldDefinitionEntity entity, SaveFieldDefinitionRequest request) {
        entity.setGroupId(request.getGroupId());
        entity.setFieldCode(request.getFieldCode().trim());
        entity.setFieldName(request.getFieldName().trim());
        entity.setFieldType(request.getFieldType().trim());
        // 校验 fieldType 是否为有效值
        if (!isValidFieldType(request.getFieldType().trim())) {
            throw new BizException("无效的字段类型: " + request.getFieldType());
        }
        entity.setIsRequired(request.getIsRequired() == null ? 0 : request.getIsRequired());
        entity.setIsEnabled(request.getIsEnabled() == null ? 1 : request.getIsEnabled());
        entity.setAllowAiGenerate(request.getAllowAiGenerate() == null ? 0 : request.getAllowAiGenerate());
        entity.setAllowManualEdit(request.getAllowManualEdit() == null ? 1 : request.getAllowManualEdit());
        entity.setAllowMultiple(request.getAllowMultiple() == null ? 0 : request.getAllowMultiple());
        entity.setAllowFreeText(request.getAllowFreeText() == null ? 1 : request.getAllowFreeText());
        entity.setUseStandardOptions(request.getUseStandardOptions() == null ? 0 : request.getUseStandardOptions());
        entity.setShowInWorkspace(request.getShowInWorkspace() == null ? 1 : request.getShowInWorkspace());
        entity.setParticipateInTitle(request.getParticipateInTitle() == null ? 0 : request.getParticipateInTitle());
        entity.setParticipateInDescription(request.getParticipateInDescription() == null ? 0 : request.getParticipateInDescription());
        entity.setParticipateInImagePrompt(request.getParticipateInImagePrompt() == null ? 0 : request.getParticipateInImagePrompt());
        entity.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        entity.setHelpText(StringUtils.isBlank(request.getHelpText()) ? "" : request.getHelpText().trim());
        entity.setRemark(StringUtils.isBlank(request.getRemark()) ? "" : request.getRemark().trim());
    }

    /**
     * 将保存请求写入字段标准选项实体。
     *
     * @param entity 字段标准选项实体
     * @param request 保存请求
     */
    private void fillFieldOption(FieldOptionEntity entity, SaveFieldOptionRequest request) {
        entity.setFieldDefinitionId(request.getFieldDefinitionId());
        entity.setOptionCode(request.getOptionCode().trim());
        entity.setOptionName(request.getOptionName().trim());
        entity.setOptionNameEn(StringUtils.isBlank(request.getOptionNameEn()) ? "" : request.getOptionNameEn().trim());
        entity.setOptionNameRu(StringUtils.isBlank(request.getOptionNameRu()) ? "" : request.getOptionNameRu().trim());
        entity.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        entity.setIsEnabled(request.getIsEnabled() == null ? 1 : request.getIsEnabled());
        entity.setIsRecommendedForTitle(request.getIsRecommendedForTitle() == null ? 0 : request.getIsRecommendedForTitle());
        entity.setIsRecommendedForImage(request.getIsRecommendedForImage() == null ? 0 : request.getIsRecommendedForImage());
        entity.setRemark(StringUtils.isBlank(request.getRemark()) ? "" : request.getRemark().trim());
    }

    /**
     * 将保存请求写入图片方案实体。
     *
     * @param entity 图片方案实体
     * @param request 保存请求
     */
    private void fillImageScheme(ImageSchemeEntity entity, SaveImageSchemeRequest request) {
        entity.setSchemeCode(request.getSchemeCode().trim());
        entity.setSchemeName(request.getSchemeName().trim());
        entity.setPlatformCode(StringUtils.isBlank(request.getPlatformCode()) ? "ozon" : request.getPlatformCode().trim());
        entity.setDescription(StringUtils.isBlank(request.getDescription()) ? "" : request.getDescription().trim());
        entity.setIsDefault(request.getIsDefault() == null ? 0 : request.getIsDefault());
        entity.setIsEnabled(request.getIsEnabled() == null ? 1 : request.getIsEnabled());
        entity.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
    }

    /**
     * 创建提示词模板版本记录。
     *
     * @param templateId 模板主键
     * @param request 保存请求
     * @param versionNo 版本号
     * @return 新增后的提示词模板版本实体
     */
    private PromptTemplateVersionEntity createPromptTemplateVersion(
        Long templateId,
        SavePromptTemplateRequest request,
        Integer versionNo
    ) {
        PromptTemplateVersionEntity versionEntity = new PromptTemplateVersionEntity();
        versionEntity.setTemplateId(templateId);
        versionEntity.setVersionNo(versionNo);
        versionEntity.setContentText(request.getContentText().trim());
        versionEntity.setVariablesJson(org.apache.commons.lang3.StringUtils.trimToEmpty(request.getVariablesJson()));
        versionEntity.setDefaultModelId(request.getDefaultModelId());
        versionEntity.setIsCurrent(1);
        promptTemplateVersionMapper.insert(versionEntity);
        return versionEntity;
    }

    /**
     * 判断提示词模板版本内容是否发生变化。
     *
     * @param currentVersion 当前版本实体
     * @param request 保存请求
     * @return 是否发生变化
     */
    private boolean isPromptTemplateVersionChanged(
        PromptTemplateVersionEntity currentVersion,
        SavePromptTemplateRequest request
    ) {
        return !StringUtils.equals(
                org.apache.commons.lang3.StringUtils.trimToEmpty(currentVersion.getContentText()),
                request.getContentText().trim()
            )
            || !StringUtils.equals(
                org.apache.commons.lang3.StringUtils.trimToEmpty(currentVersion.getVariablesJson()),
                org.apache.commons.lang3.StringUtils.trimToEmpty(request.getVariablesJson())
            )
            || !Objects.equals(currentVersion.getDefaultModelId(), request.getDefaultModelId());
    }

    /**
     * 获取提示词模板当前版本。
     *
     * @param templateId 模板主键
     * @return 当前版本实体；不存在时返回空
     */
    private PromptTemplateVersionEntity getCurrentPromptTemplateVersion(Long templateId) {
        return promptTemplateVersionMapper.selectOne(
            Wrappers.lambdaQuery(PromptTemplateVersionEntity.class)
                .eq(PromptTemplateVersionEntity::getTemplateId, templateId)
                .eq(PromptTemplateVersionEntity::getIsCurrent, 1)
                .orderByDesc(PromptTemplateVersionEntity::getVersionNo)
                .last("limit 1")
        );
    }

    /**
     * 将保存请求写入图位定义实体。
     *
     * @param entity 图位定义实体
     * @param request 保存请求
     */
    private void fillImageSlotDefinition(ImageSlotDefinitionEntity entity, SaveImageSlotDefinitionRequest request) {
        entity.setSchemeId(request.getSchemeId());
        entity.setSlotCode(request.getSlotCode().trim());
        entity.setSlotName(request.getSlotName().trim());
        entity.setSlotDescription(StringUtils.isBlank(request.getSlotDescription()) ? "" : request.getSlotDescription().trim());
        entity.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        entity.setIsRequired(request.getIsRequired() == null ? 0 : request.getIsRequired());
        entity.setAllowTextToImage(request.getAllowTextToImage() == null ? 1 : request.getAllowTextToImage());
        entity.setAllowImageToImage(request.getAllowImageToImage() == null ? 1 : request.getAllowImageToImage());
        entity.setAllowMultiReference(request.getAllowMultiReference() == null ? 1 : request.getAllowMultiReference());
        entity.setDefaultPromptTemplateId(request.getDefaultPromptTemplateId());
        entity.setDefaultModelId(request.getDefaultModelId());
        entity.setDefaultRatio(StringUtils.isBlank(request.getDefaultRatio()) ? "3:4" : request.getDefaultRatio().trim());
        entity.setIsEnabled(request.getIsEnabled() == null ? 1 : request.getIsEnabled());
    }

    /**
     * 清空默认图片方案标记。
     */
    private void clearDefaultImageScheme() {
        imageSchemeMapper.update(
            null,
            Wrappers.lambdaUpdate(ImageSchemeEntity.class)
                .set(ImageSchemeEntity::getIsDefault, 0)
        );
    }

    /**
     * 将枚举组实体转换为视图对象。
     *
     * @param entity 枚举组实体
     * @return 枚举组视图对象
     */
    private EnumGroupVo toEnumGroupVo(EnumGroupEntity entity) {
        EnumGroupVo vo = new EnumGroupVo();
        vo.setId(entity.getId());
        vo.setGroupCode(entity.getEnumGroupCode());
        vo.setGroupName(entity.getEnumGroupName());
        vo.setDescription(entity.getDescription());
        vo.setSortOrder(entity.getSortOrder());
        vo.setIsEnabled(entity.getIsEnabled());
        vo.setItems(List.of());
        return vo;
    }

    /**
     * 将字段分组实体转换为简要视图对象。
     *
     * @param entity 字段分组实体
     * @return 字段分组视图对象
     */
    private FieldDefinitionGroupSimpleVo toFieldDefinitionGroupSimpleVo(FieldDefinitionGroupEntity entity) {
        FieldDefinitionGroupSimpleVo vo = new FieldDefinitionGroupSimpleVo();
        vo.setId(entity.getId());
        vo.setGroupCode(entity.getGroupCode());
        vo.setGroupName(entity.getGroupName());
        vo.setSortOrder(entity.getSortOrder());
        vo.setIsEnabled(entity.getIsEnabled());
        vo.setRemark(entity.getRemark());
        vo.setFields(List.of());
        return vo;
    }

    /**
     * 将字段定义实体转换为简要视图对象。
     *
     * @param entity 字段定义实体
     * @return 字段定义视图对象
     */
    private FieldDefinitionSimpleVo toFieldDefinitionSimpleVo(FieldDefinitionEntity entity) {
        FieldDefinitionSimpleVo vo = new FieldDefinitionSimpleVo();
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
        vo.setOptions(List.of());
        return vo;
    }

    /**
     * 将字段标准选项实体转换为简要视图对象。
     *
     * @param entity 字段标准选项实体
     * @return 字段标准选项视图对象
     */
    private FieldOptionSimpleVo toFieldOptionSimpleVo(FieldOptionEntity entity) {
        FieldOptionSimpleVo vo = new FieldOptionSimpleVo();
        vo.setId(entity.getId());
        vo.setOptionCode(entity.getOptionCode());
        vo.setOptionName(entity.getOptionName());
        vo.setOptionNameEn(entity.getOptionNameEn());
        vo.setOptionNameRu(entity.getOptionNameRu());
        vo.setSortOrder(entity.getSortOrder());
        vo.setIsEnabled(entity.getIsEnabled());
        return vo;
    }

    /**
     * 将枚举项实体转换为视图对象。
     *
     * @param entity 枚举项实体
     * @return 枚举项视图对象
     */
    private EnumItemVo toEnumItemVo(EnumItemEntity entity) {
        EnumItemVo vo = new EnumItemVo();
        vo.setId(entity.getId());
        vo.setItemCode(entity.getItemCode());
        vo.setItemName(entity.getItemName());
        vo.setItemValue(entity.getItemValue());
        vo.setSortOrder(entity.getSortOrder());
        vo.setIsEnabled(entity.getIsEnabled());
        vo.setRemark(entity.getRemark());
        return vo;
    }

    /**
     * 将 AI 服务商实体转换为视图对象。
     *
     * @param entity AI 服务商实体
     * @return AI 服务商视图对象
     */
    private AiProviderVo toAiProviderVo(AiProviderEntity entity) {
        AiProviderVo vo = new AiProviderVo();
        vo.setId(entity.getId());
        vo.setProviderCode(entity.getProviderCode());
        vo.setProviderName(entity.getProviderName());
        vo.setBaseUrl(entity.getBaseUrl());
        vo.setApiKey(entity.getApiKey());
        vo.setProviderType(entity.getProviderType());
        vo.setTimeoutSeconds(entity.getTimeoutSeconds());
        vo.setIsEnabled(entity.getIsEnabled());
        vo.setRemark(entity.getRemark());
        return vo;
    }

    /**
     * 将 AI 模型实体转换为视图对象。
     *
     * @param entity AI 模型实体
     * @return AI 模型视图对象
     */
    private AiModelVo toAiModelVo(AiModelEntity entity) {
        AiModelVo vo = new AiModelVo();
        vo.setId(entity.getId());
        vo.setProviderId(entity.getProviderId());
        vo.setModelCode(entity.getModelCode());
        vo.setModelName(entity.getModelName());
        vo.setModelType(entity.getCapabilityType());
        vo.setIsEnabled(entity.getIsEnabled());
        return vo;
    }

    /**
     * 将 AI 动作定义实体转换为视图对象。
     *
     * @param entity AI 动作定义实体
     * @return AI 动作定义视图对象
     */
    private AiActionDefinitionVo toAiActionDefinitionVo(AiActionDefinitionEntity entity) {
        AiActionDefinitionVo vo = new AiActionDefinitionVo();
        vo.setId(entity.getId());
        vo.setActionCode(entity.getActionCode());
        vo.setActionName(entity.getActionName());
        vo.setTargetObjectType(entity.getTargetObjectType());
        vo.setInputScopeJson(entity.getInputScopeJson());
        vo.setOutputTargetType(entity.getOutputTargetType());
        vo.setDefaultPromptTemplateId(entity.getDefaultPromptTemplateId());
        vo.setDefaultModelId(entity.getDefaultModelId());
        vo.setAllowMultiCandidate(entity.getAllowMultiCandidate());
        vo.setRequireManualConfirm(entity.getRequireManualConfirm());
        vo.setIsEnabled(entity.getIsEnabled());
        vo.setSortOrder(entity.getSortOrder());
        vo.setRemark(entity.getRemark());
        return vo;
    }

    /**
     * 将系统参数实体转换为视图对象。
     *
     * @param entity 系统参数实体
     * @return 系统参数视图对象
     */
    private SystemSettingVo toSystemSettingVo(SystemSettingEntity entity) {
        SystemSettingVo vo = new SystemSettingVo();
        vo.setId(entity.getId());
        vo.setSettingGroup(entity.getSettingGroup());
        vo.setSettingKey(entity.getSettingKey());
        vo.setSettingName(entity.getSettingName());
        vo.setSettingValue(entity.getSettingValue());
        vo.setValueType(entity.getValueType());
        vo.setIsEnabled(entity.getIsEnabled());
        vo.setRemark(entity.getRemark());
        return vo;
    }

    /**
     * 将图片方案实体转换为视图对象。
     *
     * @param entity 图片方案实体
     * @return 图片方案视图对象
     */
    private ImageSchemeVo toImageSchemeVo(ImageSchemeEntity entity) {
        ImageSchemeVo vo = new ImageSchemeVo();
        vo.setId(entity.getId());
        vo.setSchemeCode(entity.getSchemeCode());
        vo.setSchemeName(entity.getSchemeName());
        vo.setPlatformCode(entity.getPlatformCode());
        vo.setDescription(entity.getDescription());
        vo.setIsDefault(entity.getIsDefault());
        vo.setIsEnabled(entity.getIsEnabled());
        vo.setSortOrder(entity.getSortOrder());
        vo.setSlots(List.of());
        return vo;
    }

    /**
     * 将图位定义实体转换为视图对象。
     *
     * @param entity 图位定义实体
     * @return 图位定义视图对象
     */
    private ImageSlotDefinitionVo toImageSlotDefinitionVo(ImageSlotDefinitionEntity entity) {
        ImageSlotDefinitionVo vo = new ImageSlotDefinitionVo();
        vo.setId(entity.getId());
        vo.setSchemeId(entity.getSchemeId());
        vo.setSlotCode(entity.getSlotCode());
        vo.setSlotName(entity.getSlotName());
        vo.setSlotDescription(entity.getSlotDescription());
        vo.setSortOrder(entity.getSortOrder());
        vo.setIsRequired(entity.getIsRequired());
        vo.setAllowTextToImage(entity.getAllowTextToImage());
        vo.setAllowImageToImage(entity.getAllowImageToImage());
        vo.setAllowMultiReference(entity.getAllowMultiReference());
        vo.setDefaultPromptTemplateId(entity.getDefaultPromptTemplateId());
        vo.setDefaultModelId(entity.getDefaultModelId());
        vo.setDefaultRatio(entity.getDefaultRatio());
        vo.setIsEnabled(entity.getIsEnabled());
        return vo;
    }

    /**
     * 将提示词模板主表实体转换为视图对象。
     *
     * @param entity 提示词模板主表实体
     * @param versionEntity 当前版本实体
     * @return 提示词模板视图对象
     */
    private PromptTemplateVo toPromptTemplateVo(PromptTemplateEntity entity, PromptTemplateVersionEntity versionEntity) {
        PromptTemplateVo vo = new PromptTemplateVo();
        vo.setId(entity.getId());
        vo.setTemplateCode(entity.getTemplateCode());
        vo.setTemplateName(entity.getTemplateName());
        vo.setTemplateType(entity.getTemplateType());
        vo.setTargetObjectType(entity.getTargetObjectType());
        vo.setDescription(entity.getDescription());
        vo.setIsEnabled(entity.getIsEnabled());
        vo.setCurrentVersion(versionEntity == null ? null : toPromptTemplateVersionVo(versionEntity));
        return vo;
    }

    /**
     * 将提示词模板版本实体转换为视图对象。
     *
     * @param entity 提示词模板版本实体
     * @return 提示词模板版本视图对象
     */
    private PromptTemplateVersionVo toPromptTemplateVersionVo(PromptTemplateVersionEntity entity) {
        PromptTemplateVersionVo vo = new PromptTemplateVersionVo();
        vo.setId(entity.getId());
        vo.setTemplateId(entity.getTemplateId());
        vo.setVersionNo(entity.getVersionNo());
        vo.setContentText(entity.getContentText());
        vo.setVariablesJson(entity.getVariablesJson());
        vo.setDefaultModelId(entity.getDefaultModelId());
        vo.setIsCurrent(entity.getIsCurrent());
        vo.setCreatedAt(entity.getCreatedAt());
        return vo;
    }
}
