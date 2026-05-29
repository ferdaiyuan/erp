package com.dajiaoxing.ozonworkbench.modules.category.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dajiaoxing.ozonworkbench.common.entity.BaseLogicEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * Ozon 类目主表实体。
 */
@Data
@Accessors(chain = true)
@TableName("ozon_categories")
@EqualsAndHashCode(callSuper = true)
public class OzonCategoryEntity extends BaseLogicEntity {

    /**
     * 类目编码
     */
    private String categoryCode;

    /**
     * 类目名称
     */
    private String categoryName;

    /**
     * 类目完整路径名称
     */
    private String fullPathName;

    /**
     * 平台编码
     */
    private String platformCode;

    /**
     * 是否启用
     */
    private Integer isEnabled;

    /**
     * 排序值
     */
    private Integer sortOrder;
}
