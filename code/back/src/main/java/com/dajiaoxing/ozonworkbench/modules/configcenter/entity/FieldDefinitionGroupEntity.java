package com.dajiaoxing.ozonworkbench.modules.configcenter.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dajiaoxing.ozonworkbench.common.entity.BaseLogicEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 字段定义分组实体。
 */
@Data
@Accessors(chain = true)
@TableName("field_definition_groups")
@EqualsAndHashCode(callSuper = true)
public class FieldDefinitionGroupEntity extends BaseLogicEntity {

    /**
     * 分组编码
     */
    private String groupCode;

    /**
     * 分组名称
     */
    private String groupName;

    /**
     * 排序值
     */
    private Integer sortOrder;

    /**
     * 是否启用
     */
    private Integer isEnabled;

    /**
     * 备注
     */
    private String remark;
}
