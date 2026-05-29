package com.dajiaoxing.ozonworkbench.modules.workspace.vo;

import java.util.List;
import lombok.Data;

/**
 * 商品事实字段分组视图对象。
 */
@Data
public class FieldDefinitionGroupVo {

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
     * 当前分组下的字段定义列表。
     */
    private List<FieldDefinitionVo> fields;
}
