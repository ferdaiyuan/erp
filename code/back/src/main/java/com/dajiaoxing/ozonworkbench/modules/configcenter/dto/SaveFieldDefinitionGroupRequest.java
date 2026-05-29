package com.dajiaoxing.ozonworkbench.modules.configcenter.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 保存字段分组请求对象。
 */
@Data
public class SaveFieldDefinitionGroupRequest {

    /**
     * 分组编码。
     */
    @NotBlank(message = "分组编码不能为空")
    private String groupCode;

    /**
     * 分组名称。
     */
    @NotBlank(message = "分组名称不能为空")
    private String groupName;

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
