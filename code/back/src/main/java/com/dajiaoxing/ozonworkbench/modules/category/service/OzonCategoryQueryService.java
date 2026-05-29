package com.dajiaoxing.ozonworkbench.modules.category.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.dajiaoxing.ozonworkbench.common.exception.BizException;
import com.dajiaoxing.ozonworkbench.modules.category.dto.CategoryQuery;
import com.dajiaoxing.ozonworkbench.modules.category.entity.OzonCategoryEntity;
import com.dajiaoxing.ozonworkbench.modules.category.entity.OzonCategoryExampleEntity;
import com.dajiaoxing.ozonworkbench.modules.category.entity.OzonCategoryRuleEntity;
import com.dajiaoxing.ozonworkbench.modules.category.mapper.OzonCategoryExampleMapper;
import com.dajiaoxing.ozonworkbench.modules.category.mapper.OzonCategoryMapper;
import com.dajiaoxing.ozonworkbench.modules.category.mapper.OzonCategoryRuleMapper;
import com.dajiaoxing.ozonworkbench.modules.category.vo.CategoryExampleVo;
import com.dajiaoxing.ozonworkbench.modules.category.vo.CategoryRuleVo;
import com.dajiaoxing.ozonworkbench.modules.category.vo.OzonCategoryDetailVo;
import com.dajiaoxing.ozonworkbench.modules.category.vo.OzonCategoryListItemVo;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * Ozon 类目查询服务。
 */
@Service
@RequiredArgsConstructor
public class OzonCategoryQueryService {

    /**
     * Ozon 类目 Mapper。
     */
    private final OzonCategoryMapper ozonCategoryMapper;
    /**
     * Ozon 类目规则 Mapper。
     */
    private final OzonCategoryRuleMapper ozonCategoryRuleMapper;
    /**
     * Ozon 类目示例 Mapper。
     */
    private final OzonCategoryExampleMapper ozonCategoryExampleMapper;

    /**
     * 按条件查询 Ozon 类目列表。
     *
     * @param query 类目查询条件
     * @return 类目列表
     */
    public List<OzonCategoryListItemVo> listCategories(CategoryQuery query) {
        return ozonCategoryMapper.selectList(
                Wrappers.lambdaQuery(OzonCategoryEntity.class)
                    .like(StringUtils.isNotBlank(query.getKeyword()), OzonCategoryEntity::getFullPathName, query.getKeyword())
                    .or(StringUtils.isNotBlank(query.getKeyword()))
                    .like(StringUtils.isNotBlank(query.getKeyword()), OzonCategoryEntity::getCategoryName, query.getKeyword())
                    .eq(StringUtils.isNotBlank(query.getPlatformCode()), OzonCategoryEntity::getPlatformCode, query.getPlatformCode())
                    .eq(query.getEnabledOnly() != null && query.getEnabledOnly() == 1, OzonCategoryEntity::getIsEnabled, 1)
                    .orderByAsc(OzonCategoryEntity::getSortOrder)
                    .orderByAsc(OzonCategoryEntity::getId)
            ).stream()
            .map(this::toListItemVo)
            .toList();
    }

    /**
     * 查询 Ozon 类目详情。
     *
     * @param categoryId 类目主键
     * @return 类目详情
     */
    public OzonCategoryDetailVo getCategoryDetail(Long categoryId) {
        OzonCategoryEntity entity = ozonCategoryMapper.selectById(categoryId);
        if (entity == null) {
            throw new BizException("Ozon 类目不存在");
        }

        OzonCategoryDetailVo vo = new OzonCategoryDetailVo();
        vo.setId(entity.getId());
        vo.setCategoryCode(entity.getCategoryCode());
        vo.setCategoryName(entity.getCategoryName());
        vo.setFullPathName(entity.getFullPathName());
        vo.setPlatformCode(entity.getPlatformCode());
        vo.setIsEnabled(entity.getIsEnabled());
        vo.setSortOrder(entity.getSortOrder());
        vo.setRules(ozonCategoryRuleMapper.selectList(
                Wrappers.lambdaQuery(OzonCategoryRuleEntity.class)
                    .eq(OzonCategoryRuleEntity::getCategoryId, categoryId)
                    .orderByAsc(OzonCategoryRuleEntity::getSortOrder)
                    .orderByAsc(OzonCategoryRuleEntity::getId)
            ).stream().map(this::toRuleVo).toList());
        vo.setExamples(ozonCategoryExampleMapper.selectList(
                Wrappers.lambdaQuery(OzonCategoryExampleEntity.class)
                    .eq(OzonCategoryExampleEntity::getCategoryId, categoryId)
                    .orderByAsc(OzonCategoryExampleEntity::getSortOrder)
                    .orderByAsc(OzonCategoryExampleEntity::getId)
            ).stream().map(this::toExampleVo).toList());
        return vo;
    }

    /**
     * 将类目实体转换为列表视图对象。
     *
     * @param entity 类目实体
     * @return 类目列表项视图对象
     */
    private OzonCategoryListItemVo toListItemVo(OzonCategoryEntity entity) {
        OzonCategoryListItemVo vo = new OzonCategoryListItemVo();
        vo.setId(entity.getId());
        vo.setCategoryCode(entity.getCategoryCode());
        vo.setCategoryName(entity.getCategoryName());
        vo.setFullPathName(entity.getFullPathName());
        vo.setPlatformCode(entity.getPlatformCode());
        vo.setIsEnabled(entity.getIsEnabled());
        vo.setSortOrder(entity.getSortOrder());
        return vo;
    }

    /**
     * 将类目规则实体转换为视图对象。
     *
     * @param entity 类目规则实体
     * @return 类目规则视图对象
     */
    private CategoryRuleVo toRuleVo(OzonCategoryRuleEntity entity) {
        CategoryRuleVo vo = new CategoryRuleVo();
        vo.setId(entity.getId());
        vo.setRuleType(entity.getRuleType());
        vo.setRuleTitle(entity.getRuleTitle());
        vo.setRuleContent(entity.getRuleContent());
        vo.setSortOrder(entity.getSortOrder());
        vo.setIsEnabled(entity.getIsEnabled());
        return vo;
    }

    /**
     * 将类目示例实体转换为视图对象。
     *
     * @param entity 类目示例实体
     * @return 类目示例视图对象
     */
    private CategoryExampleVo toExampleVo(OzonCategoryExampleEntity entity) {
        CategoryExampleVo vo = new CategoryExampleVo();
        vo.setId(entity.getId());
        vo.setExampleType(entity.getExampleType());
        vo.setContentText(entity.getContentText());
        vo.setSortOrder(entity.getSortOrder());
        vo.setIsEnabled(entity.getIsEnabled());
        return vo;
    }
}
