package com.dajiaoxing.ozonworkbench.modules.configcenter.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 保存枚举组请求对象。
 */
@Data
public class SaveEnumGroupRequest {

    /**
     * 枚举组编码。
     */
    @NotBlank(message = "枚举组编码不能为空")
    private String enumGroupCode;

    /**
     * 枚举组名称。
     */
    @NotBlank(message = "枚举组名称不能为空")
    private String enumGroupName;

    /**
     * 描述。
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
