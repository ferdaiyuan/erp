package com.dajiaoxing.ozonworkbench.modules.image.dto;

import lombok.Data;

/**
 * 更新图位信息请求对象。
 */
@Data
public class UpdateImageSlotRequest {

    /**
     * 自定义提示词。
     */
    private String customPromptText;
}
