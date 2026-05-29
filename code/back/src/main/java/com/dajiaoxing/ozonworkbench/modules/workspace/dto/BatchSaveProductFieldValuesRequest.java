package com.dajiaoxing.ozonworkbench.modules.workspace.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.Data;

/**
 * 批量保存商品事实字段值请求对象。
 */
@Data
public class BatchSaveProductFieldValuesRequest {

    /**
     * 待保存的字段值列表。
     */
    @Valid
    @NotEmpty
    private List<ProductFieldValueSaveItem> items;
}
