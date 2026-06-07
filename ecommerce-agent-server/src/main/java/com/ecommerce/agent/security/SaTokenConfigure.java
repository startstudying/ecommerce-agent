package com.ecommerce.agent.security;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token配置类
 */
@Slf4j
@Configuration
public class SaTokenConfigure implements WebMvcConfigurer {

    /**
     * 注册Sa-Token拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册Sa-Token拦截器，校验规则为StpUtil.checkLogin()登录校验
        registry.addInterceptor(new SaInterceptor(handle -> {
                    // 指定某些接口需要登录
                    SaRouter.match(
                                    "/api/**"
                            )
                            .notMatch(
                                    "/api/user/login",
                                    "/api/user/register",
                                    "/api/auth/login",
                                    "/api/auth/logout",
                                    "/api/auth/captcha",
                                    "/api/public/**",
                                    "/swagger-ui/**",
                                    "/v3/api-docs/**",
                                    "/doc.html",
                                    "/webjars/**"
                            )
                            .check(r -> StpUtil.checkLogin());
                }))
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/api/user/login",
                        "/api/user/register",
                        "/api/auth/login",
                        "/api/auth/logout",
                        "/api/auth/captcha",
                        "/api/public/**",
                        "/api/health",
                        "/swagger-ui/**",
                        "/v3/api-docs/**",
                        "/doc.html",
                        "/webjars/**",
                        "/error",
                        "/.well-known/**",
                        "/a2a"
                );

        // 注册自定义拦截器，将用户信息写入UserContextHolder
        registry.addInterceptor(new SaTokenInterceptor())
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/user/login",
                        "/api/user/register",
                        "/api/auth/login",
                        "/api/auth/logout",
                        "/api/auth/captcha",
                        "/api/public/**"
                );
    }
}
