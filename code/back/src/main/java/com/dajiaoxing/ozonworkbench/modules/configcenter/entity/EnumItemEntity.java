package com.dajiaoxing.ozonworkbench.modules.configcenter.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dajiaoxing.ozonworkbench.common.entity.BaseLogicEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 通用枚举项实体。
 */
@Data
@Accessors(chain = true)
@TableName("enum_items")
@EqualsAndHashCode(callSuper = true)
public class EnumItemEntity extends BaseLogicEntity {

    /**
     * 枚举组主键。
     */
    private Long enumGroupId;

    /**
     * 枚举项编码。
     */
    private String itemCode;

    /**
     * 枚举项名称。
     */
    private String itemName;

    /**
     * 枚举项值。
     */
    private String itemValue;

    /**
     * 排序值。
     */
    private Integer sortOrder;

    /**
     * 是否启用。
     */
    private Integer isEnabled;

    /**
     * 备注。
     */
    private String remark;
}
