package com.ecommerce.agent.dto.response;

import lombok.Data;

/**
 * 用户信息响应DTO（脱敏）
 */
@Data
public class UserInfoResponse {

    private Long id;

    private String username;

    private String phone;

    private String email;

    private String memberLevel;

    private String avatar;
}
