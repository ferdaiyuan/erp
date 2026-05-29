package com.dajiaoxing.ozonworkbench.modules.workspace.dto;

import java.math.BigDecimal;
import lombok.Data;

/**
 * 单个商品事实字段保存项。
 */
@Data
public class ProductFieldValueSaveItem {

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
}
