package com.ecommerce.agent.service;

import com.ecommerce.agent.dto.request.UserLoginRequest;
import com.ecommerce.agent.dto.request.UserRegisterRequest;
import com.ecommerce.agent.dto.response.UserInfoResponse;
import com.ecommerce.agent.entity.User;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 用户注册
     */
    UserInfoResponse register(UserRegisterRequest request);

    /**
     * 用户登录，返回Token
     */
    String login(UserLoginRequest request);

    /**
     * 通过手机号或用户名登录
     */
    String loginByPhoneOrUsername(String username, String password);

    /**
     * 获取当前用户信息
     */
    UserInfoResponse getCurrentUserInfo();

    /**
     * 根据ID获取用户
     */
    User getById(Long userId);

    /**
     * 判断用户是否有指定角色
     */
    boolean hasRole(Long userId, String roleCode);

    /**
     * 获取用户角色编码列表
     */
    java.util.List<String> getUserRoleCodes(Long userId);
}
