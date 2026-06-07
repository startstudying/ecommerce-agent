package com.ecommerce.agent.controller;

import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.dto.response.UserInfoResponse;
import com.ecommerce.agent.service.UserService;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器 - 匹配前端 /api/auth/* 接口
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @Data
    static class LoginRequest {
        @NotBlank
        private String username;
        @NotBlank
        private String password;
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest request) {
        log.info("Auth login: {}", request.getUsername());

        // username 可能是手机号或用户名，尝试用手机号登录
        String token = userService.loginByPhoneOrUsername(request.getUsername(), request.getPassword());

        UserInfoResponse userInfo = userService.getCurrentUserInfo();

        return Result.ok(Map.of(
                "token", token,
                "userInfo", userInfo != null ? userInfo : Map.of()
        ));
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        cn.dev33.satoken.stp.StpUtil.logout();
        return Result.ok();
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody LoginRequest request) {
        // Placeholder
        return Result.ok();
    }
}
