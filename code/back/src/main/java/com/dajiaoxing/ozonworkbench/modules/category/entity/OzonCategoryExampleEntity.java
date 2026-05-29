package com.dajiaoxing.ozonworkbench.modules.category.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dajiaoxing.ozonworkbench.common.entity.BaseCreateLogicEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * Ozon 类目示例实体。
 */
@Data
@Accessors(chain = true)
@TableName("ozon_category_examples")
@EqualsAndHashCode(callSuper = true)
public class OzonCategoryExampleEntity extends BaseCreateLogicEntity {

    /**
     * 类目主键
     */
    private Long categoryId;

    /**
     * 示例类型
     */
    private String exampleType;

    /**
     * 示例内容
     */
    private String contentText;

    /**
     * 排序值
     */
    private Integer sortOrder;

    /**
     * 是否启用
     */
    private Integer isEnabled;
}
