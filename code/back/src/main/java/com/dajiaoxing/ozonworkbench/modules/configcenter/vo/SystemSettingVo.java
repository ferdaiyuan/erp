package com.dajiaoxing.ozonworkbench.modules.configcenter.vo;

import lombok.Data;

/**
 * 系统参数视图对象。
 */
@Data
public class SystemSettingVo {

    /**
     * 主键 ID。
     */
    private Long id;

    /**
     * 参数分组。
     */
    private String settingGroup;

    /**
     * 参数键。
     */
    private String settingKey;

    /**
     * 参数中文名称。
     */
    private String settingName;

    /**
     * 参数值。
     */
    private String settingValue;

    /**
     * 参数值类型。
     */
    private String valueType;

    /**
     * 是否启用。
     */
    private Integer isEnabled;

    /**
     * 备注说明。
     */
    private String remark;
}
