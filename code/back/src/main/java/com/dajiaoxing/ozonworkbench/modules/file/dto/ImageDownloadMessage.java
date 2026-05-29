package com.dajiaoxing.ozonworkbench.modules.file.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ImageDownloadMessage {
    private Long productImageId;
    private Long productId;
    private String sourceUrl;
}
