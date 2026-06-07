package com.ecommerce.agent.tenant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.tenant.entity.Shop;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 店铺 Mapper
 */
@Mapper
public interface ShopMapper extends BaseMapper<Shop> {

    /**
     * 查询租户下的所有店铺
     */
    @Select("SELECT * FROM shop WHERE tenant_id = #{tenantId} AND deleted = 0 ORDER BY is_main DESC, sort_order ASC")
    List<Shop> selectByTenantId(@Param("tenantId") Long tenantId);

    /**
     * 查询租户的主店铺
     */
    @Select("SELECT * FROM shop WHERE tenant_id = #{tenantId} AND is_main = 1 AND deleted = 0 LIMIT 1")
    Shop selectMainShop(@Param("tenantId") Long tenantId);

    /**
     * 统计租户的店铺数
     */
    @Select("SELECT COUNT(*) FROM shop WHERE tenant_id = #{tenantId} AND deleted = 0")
    int countByTenantId(@Param("tenantId") Long tenantId);
}
