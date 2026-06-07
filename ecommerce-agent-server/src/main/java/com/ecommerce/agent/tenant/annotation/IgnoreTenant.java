package com.ecommerce.agent.tenant.annotation;

import java.lang.annotation.*;

/**
 * 忽略租户过滤注解
 * 标注此注解的方法将不会被 TenantLineInterceptor 添加租户过滤条件
 * 用于平台级查询或特殊情况
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface IgnoreTenant {
    /**
     * 忽略的原因说明
     */
    String value() default "";
}
