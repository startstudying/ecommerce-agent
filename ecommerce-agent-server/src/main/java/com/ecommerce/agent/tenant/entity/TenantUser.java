package com.ecommerce.agent.tenant.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 租户员工表实体类
 */
@Data
@TableName("tenant_user")
public class TenantUser {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 租户ID
     */
    @TableField("tenant_id")
    private Long tenantId;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 租户内昵称
     */
    @TableField("nickname_in_tenant")
    private String nicknameInTenant;

    /**
     * 角色：OWNER-所有者，ADMIN-管理员，STAFF-员工
     */
    @TableField("role")
    private String role;

    /**
     * 权限列表
     */
    @TableField("permissions")
    private String permissions;

    /**
     * 店铺ID
     */
    @TableField("shop_id")
    private Long shopId;

    /**
     * 是否默认店铺员工：0-否，1-是
     */
    @TableField("is_default_shop")
    private Integer isDefaultShop;

    /**
     * 状态：0-禁用，1-启用
     */
    @TableField("status")
    private Integer status;

    /**
     * 加入时间
     */
    @TableField("joined_at")
    private LocalDateTime joinedAt;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField("updated_at")
    private LocalDateTime updatedAt;
}
