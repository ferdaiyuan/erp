package com.dajiaoxing.ozonworkbench.modules.configcenter.vo;

import lombok.Data;

/**
 * AI 模型视图对象。
 */
@Data
public class AiModelVo {

    /**
     * 主键
     */
    private Long id;

    /**
     * AI 服务商主键
     */
    private Long providerId;

    /**
     * 模型编码
     */
    private String modelCode;

    /**
     * 模型名称
     */
    private String modelName;

    /**
     * 模型能力类型。
     */
    private String modelType;

    /**
     * 是否启用
     */
    private Integer isEnabled;
}
