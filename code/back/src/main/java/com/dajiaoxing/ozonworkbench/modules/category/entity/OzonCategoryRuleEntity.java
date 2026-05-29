package com.dajiaoxing.ozonworkbench.modules.category.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dajiaoxing.ozonworkbench.common.entity.BaseLogicEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * Ozon 类目规则实体。
 */
@Data
@Accessors(chain = true)
@TableName("ozon_category_rules")
@EqualsAndHashCode(callSuper = true)
public class OzonCategoryRuleEntity extends BaseLogicEntity {

    /**
     * 类目主键
     */
    private Long categoryId;

    /**
     * 规则类型
     */
    private String ruleType;

    /**
     * 规则标题
     */
    private String ruleTitle;

    /**
     * 规则内容
     */
    private String ruleContent;

    /**
     * 排序值
     */
    private Integer sortOrder;

    /**
     * 是否启用
     */
    private Integer isEnabled;
}
