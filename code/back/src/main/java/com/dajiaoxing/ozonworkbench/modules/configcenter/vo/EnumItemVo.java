package com.dajiaoxing.ozonworkbench.modules.configcenter.vo;

import lombok.Data;

/**
 * 枚举项视图对象。
 */
@Data
public class EnumItemVo {

    /**
     * 主键。
     */
    private Long id;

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
