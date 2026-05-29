package com.dajiaoxing.ozonworkbench.modules.configcenter.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 保存图片方案请求对象。
 */
@Data
public class SaveImageSchemeRequest {

    /**
     * 方案编码。
     */
    @NotBlank(message = "方案编码不能为空")
    private String schemeCode;

    /**
     * 方案名称。
     */
    @NotBlank(message = "方案名称不能为空")
    private String schemeName;

    /**
     * 平台编码。
     */
    private String platformCode;

    /**
     * 方案说明。
     */
    private String description;

    /**
     * 是否默认方案。
     */
    private Integer isDefault;

    /**
     * 是否启用。
     */
    private Integer isEnabled;

    /**
     * 排序值。
     */
    private Integer sortOrder;
}
