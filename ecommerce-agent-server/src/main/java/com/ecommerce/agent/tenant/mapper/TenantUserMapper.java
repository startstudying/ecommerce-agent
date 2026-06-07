package com.ecommerce.agent.tenant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.tenant.entity.TenantUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 租户用户关系 Mapper
 */
@Mapper
public interface TenantUserMapper extends BaseMapper<TenantUser> {

    /**
     * 查询用户的默认租户关系
     */
    @Select("SELECT * FROM tenant_user WHERE user_id = #{userId} AND status = 1 ORDER BY is_default_shop DESC LIMIT 1")
    TenantUser selectDefaultByUserId(@Param("userId") Long userId);

    /**
     * 查询租户的所有员工
     */
    @Select("SELECT * FROM tenant_user WHERE tenant_id = #{tenantId} AND status = 1")
    List<TenantUser> selectByTenantId(@Param("tenantId") Long tenantId);

    /**
     * 查询用户在指定租户的角色
     */
    @Select("SELECT * FROM tenant_user WHERE user_id = #{userId} AND tenant_id = #{tenantId} AND status = 1")
    TenantUser selectByUserAndTenant(@Param("userId") Long userId, @Param("tenantId") Long tenantId);

    /**
     * 统计租户的员工数
     */
    @Select("SELECT COUNT(*) FROM tenant_user WHERE tenant_id = #{tenantId} AND status = 1")
    int countByTenantId(@Param("tenantId") Long tenantId);

    /**
     * 查询用户在指定租户和店铺的关系
     */
    @Select("SELECT * FROM tenant_user WHERE user_id = #{userId} AND tenant_id = #{tenantId} AND shop_id = #{shopId} AND status = 1")
    TenantUser selectByUserAndTenantAndShop(@Param("userId") Long userId, @Param("tenantId") Long tenantId, @Param("shopId") Long shopId);
}
