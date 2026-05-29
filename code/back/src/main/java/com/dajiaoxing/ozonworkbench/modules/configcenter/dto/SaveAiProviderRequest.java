package com.dajiaoxing.ozonworkbench.modules.configcenter.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 保存 AI 服务商请求对象。
 */
@Data
public class SaveAiProviderRequest {

    /**
     * 服务商编码。
     */
    @NotBlank(message = "服务商编码不能为空")
    private String providerCode;

    /**
     * 服务商名称。
     */
    @NotBlank(message = "服务商名称不能为空")
    private String providerName;

    /**
     * 接口地址。
     */
    @NotBlank(message = "接口地址不能为空")
    private String baseUrl;

    /**
     * 接口密钥。
     */
    private String apiKey;

    /**
     * 服务商类型。
     */
    private String providerType;

    /**
     * 超时时间（秒）。
     */
    private Integer timeoutSeconds;

    /**
     * 是否启用。
     */
    private Integer isEnabled;

    /**
     * 备注。
     */
    private String remark;
}
