package com.dajiaoxing.ozonworkbench.modules.configcenter.vo;

import java.util.List;
import lombok.Data;

/**
 * 字段分组简要视图对象。
 */
@Data
public class FieldDefinitionGroupSimpleVo {

    /**
     * 主键
     */
    private Long id;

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

    /**
     * 当前分组下的字段定义列表。
     */
    private List<FieldDefinitionSimpleVo> fields;
}
