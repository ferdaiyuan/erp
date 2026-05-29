package com.dajiaoxing.ozonworkbench.modules.image.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Data;

/**
 * 保存图位参考图请求对象。
 */
@Data
public class SaveImageSlotReferencesRequest {

    /**
     * 图位参考图列表。
     */
    @Valid
    @NotNull(message = "参考图列表不能为空")
    private List<ReferenceItem> references;

    /**
     * 图位参考图条目。
     */
    @Data
    public static class ReferenceItem {

        /**
         * 商品图片主键。
         */
        @NotNull(message = "商品图片主键不能为空")
        private Long productImageId;

        /**
         * 参考图类型。
         */
        private String referenceType;

        /**
         * 排序值。
         */
        private Integer sortOrder;
    }
}
