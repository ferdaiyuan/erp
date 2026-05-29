package com.dajiaoxing.ozonworkbench.modules.configcenter.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 保存枚举项请求对象。
 */
@Data
public class SaveEnumItemRequest {

    /**
     * 枚举组主键。
     */
    @NotNull(message = "枚举组主键不能为空")
    private Long enumGroupId;

    /**
     * 枚举项编码。
     */
    @NotBlank(message = "枚举项编码不能为空")
    private String itemCode;

    /**
     * 枚举项名称。
     */
    @NotBlank(message = "枚举项名称不能为空")
    private String itemName;

    /**
     * 枚举项值。
     */
    @NotBlank(message = "枚举项值不能为空")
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
