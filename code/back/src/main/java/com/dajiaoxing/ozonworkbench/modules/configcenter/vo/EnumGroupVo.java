package com.dajiaoxing.ozonworkbench.modules.configcenter.vo;

import java.util.List;
import lombok.Data;

/**
 * 枚举分组视图对象。
 */
@Data
public class EnumGroupVo {

    /**
     * 主键。
     */
    private Long id;

    /**
     * 分组编码。
     */
    private String groupCode;

    /**
     * 分组名称。
     */
    private String groupName;

    /**
     * 描述说明。
     */
    private String description;

    /**
     * 排序值。
     */
    private Integer sortOrder;

    /**
     * 是否启用。
     */
    private Integer isEnabled;

    /**
     * 当前枚举组下的枚举项列表。
     */
    private List<EnumItemVo> items;
}
