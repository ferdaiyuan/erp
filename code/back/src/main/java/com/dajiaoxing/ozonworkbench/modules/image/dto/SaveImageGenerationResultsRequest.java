package com.dajiaoxing.ozonworkbench.modules.image.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Data;

/**
 * 保存图片生成结果请求对象。
 */
@Data
public class SaveImageGenerationResultsRequest {

    /**
     * 生成结果列表。
     */
    @Valid
    @NotNull(message = "生成结果列表不能为空")
    @NotEmpty(message = "生成结果列表不能为空")
    private List<ResultItem> results;

    /**
     * 单张结果图条目。
     */
    @Data
    public static class ResultItem {

        /**
         * 原始结果图地址。
         */
        @NotBlank(message = "结果图地址不能为空")
        private String resultImageUrl;

        /**
         * 存储后的结果图地址。
         */
        private String resultStorageUrl;

        /**
         * 加水印后的图片地址。
         */
        private String watermarkedImageUrl;

        /**
         * 上游服务回传的修订提示词。
         */
        private String revisedPrompt;

        /**
         * 图片宽度。
         */
        private Integer width;

        /**
         * 图片高度。
         */
        private Integer height;

        /**
         * 文件大小，单位字节。
         */
        private Long fileSize;

        /**
         * 是否将当前结果作为图位最终采用图。
         */
        private Integer isSelected;
    }
}
