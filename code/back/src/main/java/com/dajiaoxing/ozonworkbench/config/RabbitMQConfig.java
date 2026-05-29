package com.dajiaoxing.ozonworkbench.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXPORT_OZON_QUEUE = "q.export.ozon.package";
    public static final String IMAGE_DOWNLOAD_QUEUE = "q.image.download";

    @Bean
    public Queue exportOzonQueue() {
        return new Queue(EXPORT_OZON_QUEUE, true, false, false);
    }

    @Bean
    public Queue imageDownloadQueue() {
        return new Queue(IMAGE_DOWNLOAD_QUEUE, true, false, false);
    }
}
