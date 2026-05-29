package com.dajiaoxing.ozonworkbench.config;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 配置类。
 */
@Configuration
@MapperScan("com.dajiaoxing.ozonworkbench.modules")
public class MybatisPlusConfig {

    /**
     * 注册 MyBatis-Plus 拦截器。
     * 当前先保留基础拦截器注册，避免本地 IDEA 依赖索引异常时直接阻塞编译。
     * 后续在依赖环境稳定后，再补充分页拦截器。
     *
     * @return MyBatis-Plus 拦截器实例
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        return new MybatisPlusInterceptor();
    }
}
