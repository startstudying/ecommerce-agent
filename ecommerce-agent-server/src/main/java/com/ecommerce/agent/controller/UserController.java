package com.ecommerce.agent.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.dto.request.UserLoginRequest;
import com.ecommerce.agent.dto.request.UserRegisterRequest;
import com.ecommerce.agent.dto.response.UserInfoResponse;
import com.ecommerce.agent.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<UserInfoResponse> register(@RequestBody @Valid UserRegisterRequest request) {
        log.info("User register: {}", request.getUsername());
        UserInfoResponse response = userService.register(request);
        return Result.ok(response);
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<Map<String, String>> login(@RequestBody @Valid UserLoginRequest request) {
        log.info("User login: {}", request.getPhone());
        String token = userService.login(request);
        return Result.ok(Map.of("token", token));
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        StpUtil.logout();
        return Result.ok();
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    public Result<UserInfoResponse> getCurrentUserInfo() {
        UserInfoResponse response = userService.getCurrentUserInfo();
        return Result.ok(response);
    }

    /**
     * 检查登录状态
     */
    @GetMapping("/check")
    public Result<Boolean> checkLogin() {
        return Result.ok(StpUtil.isLogin());
    }
}
