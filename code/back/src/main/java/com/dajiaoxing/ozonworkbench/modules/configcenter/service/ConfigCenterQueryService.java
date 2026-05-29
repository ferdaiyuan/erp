package com.dajiaoxing.ozonworkbench.modules.configcenter.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dajiaoxing.ozonworkbench.common.exception.BizException;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.AiModelEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.AiProviderEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.AiActionDefinitionEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.EnumGroupEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.EnumItemEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.FieldDefinitionEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.FieldDefinitionGroupEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.FieldOptionEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.PromptTemplateEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.PromptTemplateVersionEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.entity.SystemSettingEntity;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.AiModelMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.AiProviderMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.AiActionDefinitionMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.EnumGroupMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.EnumItemMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.FieldDefinitionGroupMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.FieldDefinitionMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.FieldOptionMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.PromptTemplateMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.PromptTemplateVersionMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.mapper.SystemSettingMapper;
import com.dajiaoxing.ozonworkbench.modules.configcenter.vo.AiModelVo;
import com.dajiaoxing.ozonworkbench.modules.configcenter.vo.AiProviderVo;
import com.dajiaoxing.ozonworkbench.modules.configcenter.vo.AiActionDefinitionVo;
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
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 配置中心查询服务。
 */
@Service
@RequiredArgsConstructor
public class ConfigCenterQueryService {

    /**
     * 枚举组 Mapper。
     */
    private final EnumGroupMapper enumGroupMapper;
    /**
     * 枚举项 Mapper。
     */
    private final EnumItemMapper enumItemMapper;
    /**
     * AI 服务商 Mapper。
     */
    private final AiProviderMapper aiProviderMapper;
    /**
     * AI 动作定义 Mapper。
     */
    private final AiActionDefinitionMapper aiActionDefinitionMapper;
    /**
     * AI 模型 Mapper。
     */
    private final AiModelMapper aiModelMapper;
    /**
     * 字段定义分组 Mapper。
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
     * 图片方案 Mapper。
     */
    private final ImageSchemeMapper imageSchemeMapper;
    /**
     * 图片槽位定义 Mapper。
     */
    private final ImageSlotDefinitionMapper imageSlotDefinitionMapper;
    /**
     * 系统参数 Mapper。
     */
    private final SystemSettingMapper systemSettingMapper;

    /**
     * 查询枚举组列表。
     *
     * @param keyword 关键字
     * @param withItems 是否同时加载枚举项
     * @return 枚举组列表
     */
    public List<EnumGroupVo> listEnumGroups(String keyword, boolean withItems) {
        List<EnumGroupEntity> groups = enumGroupMapper.selectList(
            Wrappers.lambdaQuery(EnumGroupEntity.class)
                .and(StringUtils.isNotBlank(keyword), w -> w
                    .like(EnumGroupEntity::getEnumGroupCode, keyword)
                    .or()
                    .like(EnumGroupEntity::getEnumGroupName, keyword))
                .orderByAsc(EnumGroupEntity::getSortOrder)
                .orderByAsc(EnumGroupEntity::getId)
        );
        Map<Long, List<EnumItemVo>> itemsByGroupId = Map.of();
        if (withItems && !groups.isEmpty()) {
            itemsByGroupId = enumItemMapper.selectList(
                    Wrappers.lambdaQuery(EnumItemEntity.class)
                        .in(EnumItemEntity::getEnumGroupId, groups.stream().map(EnumGroupEntity::getId).toList())
                        .orderByAsc(EnumItemEntity::getSortOrder)
                        .orderByAsc(EnumItemEntity::getId)
                ).stream()
                .collect(Collectors.groupingBy(EnumItemEntity::getEnumGroupId,
                    Collectors.mapping(this::toEnumItemVo, Collectors.toList())));
        }

        Map<Long, List<EnumItemVo>> finalItemsByGroupId = itemsByGroupId;
        return groups.stream().map(group -> toEnumGroupVo(group, finalItemsByGroupId.get(group.getId()))).toList();
    }

    /**
     * 查询枚举组详情。
     *
     * @param groupId 枚举组主键
     * @param withItems 是否同时加载枚举项
     * @return 枚举组详情
     */
    public EnumGroupVo getEnumGroupDetail(Long groupId, boolean withItems) {
        EnumGroupEntity group = getEnumGroupOrThrow(groupId);
        List<EnumItemVo> items = withItems
            ? enumItemMapper.selectList(
                    Wrappers.lambdaQuery(EnumItemEntity.class)
                        .eq(EnumItemEntity::getEnumGroupId, groupId)
                        .orderByAsc(EnumItemEntity::getSortOrder)
                        .orderByAsc(EnumItemEntity::getId)
                ).stream().map(this::toEnumItemVo).toList()
            : List.of();
        return toEnumGroupVo(group, items);
    }

    /**
     * 根据枚举组编码查询枚举项列表。
     *
     * @param groupCode 枚举组编码
     * @return 枚举项列表
     */
    public List<EnumItemVo> listEnumItemsByGroupCode(String groupCode) {
        EnumGroupEntity group = enumGroupMapper.selectOne(
            Wrappers.lambdaQuery(EnumGroupEntity.class)
                .eq(EnumGroupEntity::getEnumGroupCode, groupCode)
                .last("limit 1")
        );
        if (group == null) {
            return List.of();
        }
        return enumItemMapper.selectList(
                Wrappers.lambdaQuery(EnumItemEntity.class)
                    .eq(EnumItemEntity::getEnumGroupId, group.getId())
                    .orderByAsc(EnumItemEntity::getSortOrder)
                    .orderByAsc(EnumItemEntity::getId)
            ).stream()
            .map(this::toEnumItemVo)
            .toList();
    }

    /**
     * 查询 AI 服务商列表。
     *
     * @return AI 服务商列表
     */
    public List<AiProviderVo> listAiProviders() {
        return aiProviderMapper.selectList(
                Wrappers.lambdaQuery(AiProviderEntity.class)
                    .orderByAsc(AiProviderEntity::getId)
            ).stream()
            .map(this::toAiProviderVo)
            .toList();
    }

    /**
     * 查询 AI 服务商详情。
     *
     * @param providerId AI 服务商主键
     * @return AI 服务商详情
     */
    public AiProviderVo getAiProviderDetail(Long providerId) {
        return toAiProviderVo(getAiProviderOrThrow(providerId));
    }

    /**
     * 查询 AI 模型列表。
     *
     * @param providerId 服务商主键
     * @param modelType 模型能力类型
     * @return AI 模型列表
     */
    public List<AiModelVo> listAiModels(Long providerId, String modelType) {
        return aiModelMapper.selectList(
                Wrappers.lambdaQuery(AiModelEntity.class)
                    .eq(providerId != null, AiModelEntity::getProviderId, providerId)
                    .eq(StringUtils.isNotBlank(modelType), AiModelEntity::getCapabilityType, modelType)
                    .orderByAsc(AiModelEntity::getId)
            ).stream()
            .map(this::toAiModelVo)
            .toList();
    }

    /**
     * 查询 AI 模型详情。
     *
     * @param modelId AI 模型主键
     * @return AI 模型详情
     */
    public AiModelVo getAiModelDetail(Long modelId) {
        return toAiModelVo(getAiModelOrThrow(modelId));
    }

    /**
     * 查询 AI 动作定义列表。
     *
     * @param targetObjectType 作用对象类型
     * @param isEnabled 是否启用
     * @return AI 动作定义列表
     */
    public List<AiActionDefinitionVo> listAiActionDefinitions(String targetObjectType, Integer isEnabled) {
        return aiActionDefinitionMapper.selectList(
                Wrappers.lambdaQuery(AiActionDefinitionEntity.class)
                    .eq(StringUtils.isNotBlank(targetObjectType), AiActionDefinitionEntity::getTargetObjectType, targetObjectType)
                    .eq(isEnabled != null, AiActionDefinitionEntity::getIsEnabled, isEnabled)
                    .orderByAsc(AiActionDefinitionEntity::getSortOrder)
                    .orderByAsc(AiActionDefinitionEntity::getId)
            ).stream()
            .map(this::toAiActionDefinitionVo)
            .toList();
    }

    /**
     * 查询 AI 动作定义详情。
     *
     * @param actionId AI 动作定义主键
     * @return AI 动作定义详情
     */
    public AiActionDefinitionVo getAiActionDefinitionDetail(Long actionId) {
        return toAiActionDefinitionVo(getAiActionDefinitionOrThrow(actionId));
    }

    /**
     * 查询系统参数列表。
     *
     * @param settingGroup 参数分组
     * @param keyword 关键字
     * @param isEnabled 是否启用
     * @return 系统参数列表
     */
    public List<SystemSettingVo> listSystemSettings(String settingGroup, String keyword, Integer isEnabled) {
        return systemSettingMapper.selectList(
                Wrappers.lambdaQuery(SystemSettingEntity.class)
                    .eq(StringUtils.isNotBlank(settingGroup), SystemSettingEntity::getSettingGroup, settingGroup)
                    .eq(isEnabled != null, SystemSettingEntity::getIsEnabled, isEnabled)
                    .and(StringUtils.isNotBlank(keyword), wrapper -> wrapper
                        .like(SystemSettingEntity::getSettingKey, keyword)
                        .or()
                        .like(SystemSettingEntity::getSettingName, keyword))
                    .orderByAsc(SystemSettingEntity::getSettingGroup)
                    .orderByAsc(SystemSettingEntity::getSettingKey)
                    .orderByAsc(SystemSettingEntity::getId)
            ).stream()
            .map(this::toSystemSettingVo)
            .toList();
    }

    /**
     * 查询系统参数详情。
     *
     * @param settingId 系统参数主键
     * @return 系统参数详情
     */
    public SystemSettingVo getSystemSettingDetail(Long settingId) {
        return toSystemSettingVo(getSystemSettingOrThrow(settingId));
    }

    /**
     * 查询字段定义分组及其字段配置。
     *
     * @param withFields 是否加载字段定义
     * @param withOptions 是否加载字段标准选项
     * @return 字段定义分组列表
     */
    public List<FieldDefinitionGroupSimpleVo> listFieldDefinitionGroups(boolean withFields, boolean withOptions) {
        List<FieldDefinitionGroupEntity> groups = fieldDefinitionGroupMapper.selectList(
            Wrappers.lambdaQuery(FieldDefinitionGroupEntity.class)
                .orderByAsc(FieldDefinitionGroupEntity::getSortOrder)
                .orderByAsc(FieldDefinitionGroupEntity::getId)
        );
        if (!withFields || groups.isEmpty()) {
            return groups.stream().map(group -> toFieldDefinitionGroupSimpleVo(group, List.of())).toList();
        }

        List<FieldDefinitionEntity> fieldEntities = fieldDefinitionMapper.selectList(
            Wrappers.lambdaQuery(FieldDefinitionEntity.class)
                .in(FieldDefinitionEntity::getGroupId, groups.stream().map(FieldDefinitionGroupEntity::getId).toList())
                .orderByAsc(FieldDefinitionEntity::getSortOrder)
                .orderByAsc(FieldDefinitionEntity::getId)
        );
        Map<Long, List<FieldOptionSimpleVo>> optionsByFieldId = Map.of();
        if (withOptions && !fieldEntities.isEmpty()) {
            optionsByFieldId = fieldOptionMapper.selectList(
                    Wrappers.lambdaQuery(FieldOptionEntity.class)
                        .in(FieldOptionEntity::getFieldDefinitionId, fieldEntities.stream().map(FieldDefinitionEntity::getId).toList())
                        .orderByAsc(FieldOptionEntity::getSortOrder)
                        .orderByAsc(FieldOptionEntity::getId)
                ).stream()
                .collect(Collectors.groupingBy(FieldOptionEntity::getFieldDefinitionId,
                    Collectors.mapping(this::toFieldOptionSimpleVo, Collectors.toList())));
        }
        Map<Long, List<FieldOptionSimpleVo>> finalOptionsByFieldId = optionsByFieldId;
        Map<Long, List<FieldDefinitionSimpleVo>> fieldsByGroupId = fieldEntities.stream()
            .map(field -> toFieldDefinitionSimpleVo(field, finalOptionsByFieldId.get(field.getId())))
            .collect(Collectors.groupingBy(FieldDefinitionSimpleVo::getGroupId, Collectors.toList()));

        return groups.stream()
            .map(group -> toFieldDefinitionGroupSimpleVo(group, fieldsByGroupId.getOrDefault(group.getId(), List.of())))
            .toList();
    }

    /**
     * 查询字段定义分组详情。
     *
     * @param groupId 字段分组主键
     * @param withFields 是否加载字段定义
     * @param withOptions 是否加载字段标准选项
     * @return 字段定义分组详情
     */
    public FieldDefinitionGroupSimpleVo getFieldDefinitionGroupDetail(Long groupId, boolean withFields, boolean withOptions) {
        FieldDefinitionGroupEntity group = getFieldDefinitionGroupOrThrow(groupId);
        if (!withFields) {
            return toFieldDefinitionGroupSimpleVo(group, List.of());
        }

        List<FieldDefinitionEntity> fieldEntities = fieldDefinitionMapper.selectList(
            Wrappers.lambdaQuery(FieldDefinitionEntity.class)
                .eq(FieldDefinitionEntity::getGroupId, groupId)
                .orderByAsc(FieldDefinitionEntity::getSortOrder)
                .orderByAsc(FieldDefinitionEntity::getId)
        );
        Map<Long, List<FieldOptionSimpleVo>> optionsByFieldId = Map.of();
        if (withOptions && !fieldEntities.isEmpty()) {
            optionsByFieldId = fieldOptionMapper.selectList(
                    Wrappers.lambdaQuery(FieldOptionEntity.class)
                        .in(FieldOptionEntity::getFieldDefinitionId, fieldEntities.stream().map(FieldDefinitionEntity::getId).toList())
                        .orderByAsc(FieldOptionEntity::getSortOrder)
                        .orderByAsc(FieldOptionEntity::getId)
                ).stream()
                .collect(Collectors.groupingBy(FieldOptionEntity::getFieldDefinitionId,
                    Collectors.mapping(this::toFieldOptionSimpleVo, Collectors.toList())));
        }
        Map<Long, List<FieldOptionSimpleVo>> finalOptionsByFieldId = optionsByFieldId;
        List<FieldDefinitionSimpleVo> fields = fieldEntities.stream()
            .map(field -> toFieldDefinitionSimpleVo(field, finalOptionsByFieldId.get(field.getId())))
            .toList();
        return toFieldDefinitionGroupSimpleVo(group, fields);
    }

    /**
     * 查询字段定义详情。
     *
     * @param fieldId 字段定义主键
     * @param withOptions 是否加载字段标准选项
     * @return 字段定义详情
     */
    public FieldDefinitionSimpleVo getFieldDefinitionDetail(Long fieldId, boolean withOptions) {
        FieldDefinitionEntity field = getFieldDefinitionOrThrow(fieldId);
        List<FieldOptionSimpleVo> options = withOptions
            ? fieldOptionMapper.selectList(
                    Wrappers.lambdaQuery(FieldOptionEntity.class)
                        .eq(FieldOptionEntity::getFieldDefinitionId, fieldId)
                        .orderByAsc(FieldOptionEntity::getSortOrder)
                        .orderByAsc(FieldOptionEntity::getId)
                ).stream().map(this::toFieldOptionSimpleVo).toList()
            : List.of();
        return toFieldDefinitionSimpleVo(field, options);
    }

    /**
     * 查询字段标准选项详情。
     *
     * @param optionId 字段标准选项主键
     * @return 字段标准选项详情
     */
    public FieldOptionSimpleVo getFieldOptionDetail(Long optionId) {
        return toFieldOptionSimpleVo(getFieldOptionOrThrow(optionId));
    }

    /**
     * 查询图片方案及其槽位定义。
     *
     * @param withSlots 是否加载图片槽位定义
     * @return 图片方案列表
     */
    public List<ImageSchemeVo> listImageSchemes(boolean withSlots) {
        List<ImageSchemeEntity> schemes = imageSchemeMapper.selectList(
            Wrappers.lambdaQuery(ImageSchemeEntity.class)
                .orderByAsc(ImageSchemeEntity::getSortOrder)
                .orderByAsc(ImageSchemeEntity::getId)
        );
        if (!withSlots || schemes.isEmpty()) {
            return schemes.stream().map(scheme -> toImageSchemeVo(scheme, List.of())).toList();
        }

        Map<Long, List<ImageSlotDefinitionVo>> slotsBySchemeId = imageSlotDefinitionMapper.selectList(
                Wrappers.lambdaQuery(ImageSlotDefinitionEntity.class)
                    .in(ImageSlotDefinitionEntity::getSchemeId, schemes.stream().map(ImageSchemeEntity::getId).toList())
                    .orderByAsc(ImageSlotDefinitionEntity::getSortOrder)
                    .orderByAsc(ImageSlotDefinitionEntity::getId)
            ).stream()
            .map(this::toImageSlotDefinitionVo)
            .collect(Collectors.groupingBy(ImageSlotDefinitionVo::getSchemeId, Collectors.toList()));

        return schemes.stream()
            .map(scheme -> toImageSchemeVo(scheme, slotsBySchemeId.getOrDefault(scheme.getId(), List.of())))
            .toList();
    }

    /**
     * 查询图片方案详情。
     *
     * @param schemeId 图片方案主键
     * @param withSlots 是否加载图片图位定义
     * @return 图片方案详情
     */
    public ImageSchemeVo getImageSchemeDetail(Long schemeId, boolean withSlots) {
        ImageSchemeEntity scheme = getImageSchemeOrThrow(schemeId);
        if (!withSlots) {
            return toImageSchemeVo(scheme, List.of());
        }
        List<ImageSlotDefinitionVo> slots = imageSlotDefinitionMapper.selectList(
                Wrappers.lambdaQuery(ImageSlotDefinitionEntity.class)
                    .eq(ImageSlotDefinitionEntity::getSchemeId, schemeId)
                    .orderByAsc(ImageSlotDefinitionEntity::getSortOrder)
                    .orderByAsc(ImageSlotDefinitionEntity::getId)
            ).stream()
            .map(this::toImageSlotDefinitionVo)
            .toList();
        return toImageSchemeVo(scheme, slots);
    }

    /**
     * 查询图片图位定义详情。
     *
     * @param slotId 图片图位定义主键
     * @return 图片图位定义详情
     */
    public ImageSlotDefinitionVo getImageSlotDefinitionDetail(Long slotId) {
        return toImageSlotDefinitionVo(getImageSlotDefinitionOrThrow(slotId));
    }

    /**
     * 查询提示词模板列表。
     *
     * @param templateType 模板类型
     * @param targetObjectType 作用对象类型
     * @param withCurrentVersion 是否返回当前版本
     * @return 提示词模板列表
     */
    public List<PromptTemplateVo> listPromptTemplates(
        String templateType,
        String targetObjectType,
        boolean withCurrentVersion
    ) {
        List<PromptTemplateEntity> templates = promptTemplateMapper.selectList(
            Wrappers.lambdaQuery(PromptTemplateEntity.class)
                .eq(StringUtils.isNotBlank(templateType), PromptTemplateEntity::getTemplateType, templateType)
                .eq(StringUtils.isNotBlank(targetObjectType), PromptTemplateEntity::getTargetObjectType, targetObjectType)
                .orderByAsc(PromptTemplateEntity::getId)
        );
        if (!withCurrentVersion || templates.isEmpty()) {
            return templates.stream().map(entity -> toPromptTemplateVo(entity, null)).toList();
        }
        Map<Long, PromptTemplateVersionVo> currentVersionByTemplateId = promptTemplateVersionMapper.selectList(
                Wrappers.lambdaQuery(PromptTemplateVersionEntity.class)
                    .in(PromptTemplateVersionEntity::getTemplateId, templates.stream().map(PromptTemplateEntity::getId).toList())
                    .eq(PromptTemplateVersionEntity::getIsCurrent, 1)
                    .orderByDesc(PromptTemplateVersionEntity::getVersionNo)
            ).stream()
            .collect(Collectors.toMap(
                PromptTemplateVersionEntity::getTemplateId,
                this::toPromptTemplateVersionVo,
                (left, right) -> left.getVersionNo() >= right.getVersionNo() ? left : right
            ));
        return templates.stream()
            .map(entity -> toPromptTemplateVo(entity, currentVersionByTemplateId.get(entity.getId())))
            .toList();
    }

    /**
     * 查询提示词模板详情。
     *
     * @param templateId 模板主键
     * @return 提示词模板详情；不存在时返回空
     */
    public PromptTemplateVo getPromptTemplateDetail(Long templateId) {
        PromptTemplateEntity templateEntity = promptTemplateMapper.selectById(templateId);
        if (templateEntity == null) {
            throw new BizException("提示词模板不存在");
        }
        PromptTemplateVersionEntity versionEntity = promptTemplateVersionMapper.selectOne(
            Wrappers.lambdaQuery(PromptTemplateVersionEntity.class)
                .eq(PromptTemplateVersionEntity::getTemplateId, templateId)
                .eq(PromptTemplateVersionEntity::getIsCurrent, 1)
                .orderByDesc(PromptTemplateVersionEntity::getVersionNo)
                .last("limit 1")
        );
        return toPromptTemplateVo(templateEntity, versionEntity == null ? null : toPromptTemplateVersionVo(versionEntity));
    }

    /**
     * 获取枚举组实体，若不存在则抛出业务异常。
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
     * 获取 AI 服务商实体，若不存在则抛出业务异常。
     *
     * @param providerId AI 服务商主键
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
     * 获取 AI 模型实体，若不存在则抛出业务异常。
     *
     * @param modelId AI 模型主键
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
     * 获取 AI 动作定义实体，若不存在则抛出业务异常。
     *
     * @param actionId AI 动作定义主键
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
     * 获取系统参数实体，若不存在则抛出业务异常。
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
     * 获取字段定义分组实体，若不存在则抛出业务异常。
     *
     * @param groupId 字段定义分组主键
     * @return 字段定义分组实体
     */
    private FieldDefinitionGroupEntity getFieldDefinitionGroupOrThrow(Long groupId) {
        FieldDefinitionGroupEntity entity = fieldDefinitionGroupMapper.selectById(groupId);
        if (entity == null) {
            throw new BizException("字段分组不存在");
        }
        return entity;
    }

    /**
     * 获取字段定义实体，若不存在则抛出业务异常。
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
     * 获取字段标准选项实体，若不存在则抛出业务异常。
     *
     * @param optionId 字段标准选项主键
     * @return 字段标准选项实体
     */
    private FieldOptionEntity getFieldOptionOrThrow(Long optionId) {
        FieldOptionEntity entity = fieldOptionMapper.selectById(optionId);
        if (entity == null) {
            throw new BizException("字段标准选项不存在");
        }
        return entity;
    }

    /**
     * 获取图片方案实体，若不存在则抛出业务异常。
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
     * 获取图片图位定义实体，若不存在则抛出业务异常。
     *
     * @param slotId 图片图位定义主键
     * @return 图片图位定义实体
     */
    private ImageSlotDefinitionEntity getImageSlotDefinitionOrThrow(Long slotId) {
        ImageSlotDefinitionEntity entity = imageSlotDefinitionMapper.selectById(slotId);
        if (entity == null) {
            throw new BizException("图位定义不存在");
        }
        return entity;
    }

    /**
     * 将枚举组实体转换为视图对象。
     *
     * @param entity 枚举组实体
     * @param items 枚举项列表
     * @return 枚举组视图对象
     */
    private EnumGroupVo toEnumGroupVo(EnumGroupEntity entity, List<EnumItemVo> items) {
        EnumGroupVo vo = new EnumGroupVo();
        vo.setId(entity.getId());
        vo.setGroupCode(entity.getEnumGroupCode());
        vo.setGroupName(entity.getEnumGroupName());
        vo.setDescription(entity.getDescription());
        vo.setSortOrder(entity.getSortOrder());
        vo.setIsEnabled(entity.getIsEnabled());
        vo.setItems(items == null ? List.of() : items);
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
     * 将字段定义分组实体转换为视图对象。
     *
     * @param entity 字段定义分组实体
     * @param fields 字段定义列表
     * @return 字段定义分组视图对象
     */
    private FieldDefinitionGroupSimpleVo toFieldDefinitionGroupSimpleVo(
        FieldDefinitionGroupEntity entity,
        List<FieldDefinitionSimpleVo> fields
    ) {
        FieldDefinitionGroupSimpleVo vo = new FieldDefinitionGroupSimpleVo();
        vo.setId(entity.getId());
        vo.setGroupCode(entity.getGroupCode());
        vo.setGroupName(entity.getGroupName());
        vo.setSortOrder(entity.getSortOrder());
        vo.setIsEnabled(entity.getIsEnabled());
        vo.setRemark(entity.getRemark());
        vo.setFields(fields);
        return vo;
    }

    /**
     * 将字段定义实体转换为视图对象。
     *
     * @param entity 字段定义实体
     * @param options 字段标准选项列表
     * @return 字段定义视图对象
     */
    private FieldDefinitionSimpleVo toFieldDefinitionSimpleVo(
        FieldDefinitionEntity entity,
        List<FieldOptionSimpleVo> options
    ) {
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
        vo.setOptions(options == null ? List.of() : options);
        return vo;
    }

    /**
     * 将字段标准选项实体转换为视图对象。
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
     * 将图片方案实体转换为视图对象。
     *
     * @param entity 图片方案实体
     * @param slots 图片槽位定义列表
     * @return 图片方案视图对象
     */
    private ImageSchemeVo toImageSchemeVo(ImageSchemeEntity entity, List<ImageSlotDefinitionVo> slots) {
        ImageSchemeVo vo = new ImageSchemeVo();
        vo.setId(entity.getId());
        vo.setSchemeCode(entity.getSchemeCode());
        vo.setSchemeName(entity.getSchemeName());
        vo.setPlatformCode(entity.getPlatformCode());
        vo.setDescription(entity.getDescription());
        vo.setIsDefault(entity.getIsDefault());
        vo.setIsEnabled(entity.getIsEnabled());
        vo.setSortOrder(entity.getSortOrder());
        vo.setSlots(slots);
        return vo;
    }

    /**
     * 将图片槽位定义实体转换为视图对象。
     *
     * @param entity 图片槽位定义实体
     * @return 图片槽位定义视图对象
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
     * 将提示词模板实体转换为视图对象。
     *
     * @param entity 提示词模板实体
     * @param currentVersion 当前版本视图对象
     * @return 提示词模板视图对象
     */
    private PromptTemplateVo toPromptTemplateVo(PromptTemplateEntity entity, PromptTemplateVersionVo currentVersion) {
        PromptTemplateVo vo = new PromptTemplateVo();
        vo.setId(entity.getId());
        vo.setTemplateCode(entity.getTemplateCode());
        vo.setTemplateName(entity.getTemplateName());
        vo.setTemplateType(entity.getTemplateType());
        vo.setTargetObjectType(entity.getTargetObjectType());
        vo.setDescription(entity.getDescription());
        vo.setIsEnabled(entity.getIsEnabled());
        vo.setCurrentVersion(currentVersion);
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
}
