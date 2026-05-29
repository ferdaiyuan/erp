package com.dajiaoxing.ozonworkbench.modules.configcenter.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dajiaoxing.ozonworkbench.common.entity.BaseLogicEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 通用枚举组实体。
 */
@Data
@Accessors(chain = true)
@TableName("enum_groups")
@EqualsAndHashCode(callSuper = true)
public class EnumGroupEntity extends BaseLogicEntity {

    /**
     * 枚举组编码。
     */
    private String enumGroupCode;

    /**
     * 枚举组名称。
     */
    private String enumGroupName;

    /**
     * 描述说明。
     */
    private String description;

    /**
     * 是否启用。
     */
    private Integer isEnabled;

    /**
     * 排序值。
     */
    private Integer sortOrder;
}
