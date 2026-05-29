package com.dajiaoxing.ozonworkbench.modules.workspace.dto;

import lombok.Data;

/**
 * 工作台当前选中项更新请求对象。
 */
@Data
public class WorkspaceSelectionUpdateRequest {

    /**
     * 当前选中的 SKU 主键
     */
    private Long selectedSkuId;

    /**
     * 当前选中的 Ozon 类目主键
     */
    private Long selectedOzonCategoryId;

    /**
     * 当前图片方案主键
     */
    private Long currentSchemeId;
}
