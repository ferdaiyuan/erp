package com.dajiaoxing.ozonworkbench.modules.configcenter.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dajiaoxing.ozonworkbench.common.entity.BaseLogicEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * AI 模型实体。
 */
@Data
@Accessors(chain = true)
@TableName("ai_models")
@EqualsAndHashCode(callSuper = true)
public class AiModelEntity extends BaseLogicEntity {

    /**
     * AI 服务商主键。
     */
    private Long providerId;

    /**
     * 模型编码。
     */
    private String modelCode;

    /**
     * 模型名称。
     */
    private String modelName;

    /**
     * 能力类型。
     */
    private String capabilityType;

    /**
     * 输入模式。
     */
    private String inputMode;

    /**
     * 输出模式。
     */
    private String outputMode;

    /**
     * 是否启用。
     */
    private Integer isEnabled;

    /**
     * 排序值。
     */
    private Integer sortOrder;

    /**
     * 备注。
     */
    private String remark;
}
