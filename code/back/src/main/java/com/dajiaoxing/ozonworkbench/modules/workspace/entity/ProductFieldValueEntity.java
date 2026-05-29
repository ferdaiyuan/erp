package com.dajiaoxing.ozonworkbench.modules.workspace.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dajiaoxing.ozonworkbench.common.entity.BaseLogicEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 商品事实字段值实体。
 */
@Data
@Accessors(chain = true)
@TableName("product_field_values")
@EqualsAndHashCode(callSuper = true)
public class ProductFieldValueEntity extends BaseLogicEntity {

    /**
     * 商品主键
     */
    private Long productId;

    /**
     * 工作台主键
     */
    private Long workspaceId;

    /**
     * 字段定义主键
     */
    private Long fieldDefinitionId;

    /**
     * 字段值类型
     */
    private String valueType;

    /**
     * 原始文本值
     */
    private String rawTextValue;

    /**
     * 标准化文本值
     */
    private String normalizedTextValue;

    /**
     * 数值型字段值
     */
    private BigDecimal numberValue;

    /**
     * 布尔型字段值
     */
    private Integer booleanValue;

    /**
     * JSON 类型字段值
     */
    private String jsonValue;

    /**
     * 选中的标准选项主键 JSON
     */
    private String selectedOptionIdsJson;

    /**
     * 来源类型
     */
    private String sourceType;

    /**
     * 确认状态
     */
    private String confirmStatus;

    /**
     * 确认人
     */
    private String confirmedBy;

    /**
     * 确认时间
     */
    private LocalDateTime confirmedAt;
}
