package com.ecommerce.agent.config;

import com.ecommerce.agent.tenant.interceptor.TenantContextInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 租户拦截器配置
 */
@Configuration
@RequiredArgsConstructor
public class TenantWebMvcConfig implements WebMvcConfigurer {

    private final TenantContextInterceptor tenantContextInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(tenantContextInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                    "/auth/**",           // 认证相关
                    "/public/**",         // 公开接口
                    "/error",             // 错误页面
                    "/actuator/**",       // 健康检查
                    "/swagger-ui/**",     // Swagger
                    "/v3/api-docs/**",    // API 文档
                    "/.well-known/**",    // A2A Agent Card
                    "/a2a"               // A2A JSON-RPC 入口
                );
    }
}
