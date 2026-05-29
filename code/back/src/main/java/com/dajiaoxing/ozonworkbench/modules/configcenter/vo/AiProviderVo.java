package com.dajiaoxing.ozonworkbench.modules.configcenter.vo;

import lombok.Data;

/**
 * AI 服务商视图对象。
 */
@Data
public class AiProviderVo {

    /**
     * 主键
     */
    private Long id;

    /**
     * 服务商编码
     */
    private String providerCode;

    /**
     * 服务商名称
     */
    private String providerName;

    /**
     * 接口地址
     */
    private String baseUrl;

    /**
     * 接口密钥
     */
    private String apiKey;

    /**
     * 服务商类型
     */
    private String providerType;

    /**
     * 超时时间（秒）
     */
    private Integer timeoutSeconds;

    /**
     * 是否启用
     */
    private Integer isEnabled;

    /**
     * 备注
     */
    private String remark;
}
