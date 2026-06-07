package com.ecommerce.agent.config;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

/**
 * SSE配置类
 */
@Slf4j
@Data
@Configuration
@ConfigurationProperties(prefix = "sse")
public class SseConfig {

    /**
     * 连接超时时间（毫秒）
     */
    private Long connectionTimeout = 60000L;

    /**
     * 读取超时时间（毫秒）
     */
    private Long readTimeout = 300000L;

    /**
     * 写入超时时间（毫秒）
     */
    private Long writeTimeout = 300000L;

    /**
     * 心跳间隔（毫秒）
     */
    private Long heartbeatInterval = 30000L;

    /**
     * 最大连接数
     */
    private Integer maxConnections = 1000;

    /**
     * 单个用户最大连接数
     */
    private Integer maxConnectionsPerUser = 5;

    @PostConstruct
    public void init() {
        log.info("SSE配置加载完成: connectionTimeout={}, readTimeout={}, heartbeatInterval={}",
                connectionTimeout, readTimeout, heartbeatInterval);
    }
}
