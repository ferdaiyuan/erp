package com.dajiaoxing.ozonworkbench.modules.configcenter.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dajiaoxing.ozonworkbench.common.entity.BaseLogicEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * AI 服务商实体。
 */
@Data
@Accessors(chain = true)
@TableName("ai_providers")
@EqualsAndHashCode(callSuper = true)
public class AiProviderEntity extends BaseLogicEntity {

    /**
     * 服务商编码。
     */
    private String providerCode;

    /**
     * 服务商名称。
     */
    private String providerName;

    /**
     * 接口地址。
     */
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
