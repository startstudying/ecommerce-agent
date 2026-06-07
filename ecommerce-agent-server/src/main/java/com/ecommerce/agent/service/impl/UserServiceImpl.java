package com.ecommerce.agent.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.dto.request.UserLoginRequest;
import com.ecommerce.agent.dto.request.UserRegisterRequest;
import com.ecommerce.agent.dto.response.UserInfoResponse;
import com.ecommerce.agent.entity.Role;
import com.ecommerce.agent.entity.User;
import com.ecommerce.agent.entity.UserRole;
import com.ecommerce.agent.mapper.RoleMapper;
import com.ecommerce.agent.mapper.UserMapper;
import com.ecommerce.agent.mapper.UserRoleMapper;
import com.ecommerce.agent.security.SensitiveMaskUtil;
import com.ecommerce.agent.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final RoleMapper roleMapper;
    private final UserRoleMapper userRoleMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserInfoResponse register(UserRegisterRequest request) {
        // 检查用户名是否已存在
        User existUser = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername()));
        if (existUser != null) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "用户名已存在");
        }

        // 检查手机号是否已存在
        if (request.getPhone() != null) {
            existUser = userMapper.selectOne(new LambdaQueryWrapper<User>()
                    .eq(User::getPhone, request.getPhone()));
            if (existUser != null) {
                throw new BusinessException(ErrorCode.BUSINESS_ERROR, "手机号已注册");
            }
        }

        // 创建用户
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setNickname(request.getUsername());
        user.setStatus(1);
        user.setUserType(1);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.insert(user);

        // 分配默认BUYER角色
        Role buyerRole = roleMapper.selectOne(new LambdaQueryWrapper<Role>()
                .eq(Role::getRoleCode, "BUYER"));
        if (buyerRole != null) {
            UserRole userRole = new UserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(buyerRole.getId());
            userRole.setCreatedAt(LocalDateTime.now());
            userRoleMapper.insert(userRole);
        }

        return convertToResponse(user);
    }

    @Override
    public String login(UserLoginRequest request) {
        // 根据手机号查询用户
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getPhone, request.getPhone()));
        if (user == null) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "用户不存在");
        }

        // 校验密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "密码错误");
        }

        // 检查用户状态
        if (user.getStatus() != 1) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "账号已被禁用");
        }

        // 更新登录时间
        user.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(user);

        // 生成Sa-Token
        StpUtil.login(user.getId());
        return StpUtil.getTokenValue();
    }

    @Override
    public String loginByPhoneOrUsername(String username, String password) {
        // 先尝试手机号登录
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getPhone, username));

        // 再尝试用户名登录
        if (user == null) {
            user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                    .eq(User::getUsername, username));
        }

        if (user == null) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "用户不存在");
        }

        // 校验密码
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "密码错误");
        }

        // 检查用户状态
        if (user.getStatus() != 1) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "账号已被禁用");
        }

        // 更新登录时间
        user.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(user);

        // 生成Sa-Token
        StpUtil.login(user.getId());
        return StpUtil.getTokenValue();
    }

    @Override
    public UserInfoResponse getCurrentUserInfo() {
        Long userId = StpUtil.getLoginIdAsLong();
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        return convertToResponse(user);
    }

    @Override
    public User getById(Long userId) {
        return userMapper.selectById(userId);
    }

    @Override
    public boolean hasRole(Long userId, String roleCode) {
        List<String> roleCodes = getUserRoleCodes(userId);
        return roleCodes.contains(roleCode);
    }

    @Override
    public List<String> getUserRoleCodes(Long userId) {
        return roleMapper.selectRoleCodesByUserId(userId);
    }

    /**
     * 转换为响应对象（脱敏）
     */
    private UserInfoResponse convertToResponse(User user) {
        UserInfoResponse response = new UserInfoResponse();
        BeanUtils.copyProperties(user, response);
        // 脱敏处理
        if (user.getPhone() != null) {
            response.setPhone(SensitiveMaskUtil.maskPhone(user.getPhone()));
        }
        if (user.getEmail() != null) {
            response.setEmail(SensitiveMaskUtil.maskEmail(user.getEmail()));
        }
        return response;
    }
}
