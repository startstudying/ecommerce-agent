package com.ecommerce.agent.security;

import cn.dev33.satoken.stp.StpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;

/**
 * Sa-Token拦截器
 * 登录校验并将用户信息写入UserContextHolder
 */
@Slf4j
@Component
public class SaTokenInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 检查是否已登录
        if (StpUtil.isLogin()) {
            // 获取用户ID
            Long userId = StpUtil.getLoginIdAsLong();

            // 构建用户上下文
            UserContext userContext = new UserContext();
            userContext.setUserId(userId);

            // 从Sa-Token获取用户名
            String username = (String) StpUtil.getSession().get("username");
            userContext.setUsername(username);

            // 从Sa-Token获取角色
            String role = (String) StpUtil.getSession().get("role");
            userContext.setRole(role);

            // 从Sa-Token获取权限列表
            Object permissionsObj = StpUtil.getSession().get("permissions");
            if (permissionsObj instanceof List) {
                userContext.setPermissions((List<String>) permissionsObj);
            }

            // 从Sa-Token获取区域ID
            Object regionIdObj = StpUtil.getSession().get("regionId");
            if (regionIdObj != null) {
                userContext.setRegionId(Long.valueOf(regionIdObj.toString()));
            }

            // 将用户上下文设置到ThreadLocal
            UserContextHolder.set(userContext);

            log.debug("用户上下文设置成功: userId={}, username={}", userId, username);
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 请求结束后清除用户上下文，防止内存泄漏
        UserContextHolder.clear();
        log.debug("用户上下文已清除");
    }
}
