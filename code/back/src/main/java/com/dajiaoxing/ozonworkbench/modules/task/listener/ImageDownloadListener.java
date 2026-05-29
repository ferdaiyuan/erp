package com.dajiaoxing.ozonworkbench.modules.task.listener;

import com.dajiaoxing.ozonworkbench.modules.file.dto.ImageDownloadMessage;
import com.dajiaoxing.ozonworkbench.modules.file.service.FileService;
import com.dajiaoxing.ozonworkbench.modules.product.entity.ProductImageEntity;
import com.dajiaoxing.ozonworkbench.modules.product.mapper.ProductImageMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.dajiaoxing.ozonworkbench.config.RabbitMQConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ImageDownloadListener {

    private final FileService fileService;
    private final ProductImageMapper productImageMapper;
//    private final ObjectMapper objectMapper;

    @RabbitListener(queues = "q.image.download")
    public void onImageDownloadTask(ImageDownloadMessage message) {
        try {
            Long productImageId = message.getProductImageId();
            String sourceUrl = message.getSourceUrl();
            Long productId = message.getProductId();

            log.info("Received image download task for productImageId: {}", productImageId);

            ProductImageEntity imageEntity = productImageMapper.selectById(productImageId);
            if (imageEntity == null) {
                log.warn("Image entity not found for id: {}, skipping task.", productImageId);
                return;
            }

            // 构建对象键，例如: products/{productId}/images/{imageId}.jpg
            String objectKeyPrefix = String.format("products/%d/images", productId);
            String objectKey = fileService.downloadAndUpload(sourceUrl, objectKeyPrefix);

            // 更新数据库
            imageEntity.setStorageUrl(objectKey);
            productImageMapper.updateById(imageEntity);

            log.info("Successfully processed image download task for productImageId: {}. Storage URL: {}", productImageId, objectKey);

        } catch (Exception e) {
            log.error("Failed to process image download task. Message: {}. Error: {}", message, e.getMessage());
            // 在实际项目中，这里应该有更复杂的错误处理和重试逻辑，例如将消息发送到死信队列。
        }
    }
}
