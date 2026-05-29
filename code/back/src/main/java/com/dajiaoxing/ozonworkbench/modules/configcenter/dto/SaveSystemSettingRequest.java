package com.dajiaoxing.ozonworkbench.modules.configcenter.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 保存系统参数请求。
 */
@Data
public class SaveSystemSettingRequest {

    /**
     * 参数分组。
     */
    @NotBlank(message = "参数分组不能为空")
    private String settingGroup;

    /**
     * 参数键。
     */
    @NotBlank(message = "参数键不能为空")
    private String settingKey;

    /**
     * 参数中文名称。
     */
    @NotBlank(message = "参数名称不能为空")
    private String settingName;

    /**
     * 参数值。
     */
    @NotBlank(message = "参数值不能为空")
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
