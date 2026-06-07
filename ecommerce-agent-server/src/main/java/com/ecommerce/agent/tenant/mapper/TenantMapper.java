package com.ecommerce.agent.tenant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.tenant.entity.Tenant;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 租户 Mapper
 */
@Mapper
public interface TenantMapper extends BaseMapper<Tenant> {

    /**
     * 根据编码查询租户
     */
    @Select("SELECT * FROM tenant WHERE tenant_code = #{code} AND deleted = 0")
    Tenant selectByCode(@Param("code") String code);

    /**
     * 根据域名查询租户
     */
    @Select("SELECT * FROM tenant WHERE domain = #{domain} AND deleted = 0")
    Tenant selectByDomain(@Param("domain") String domain);

    /**
     * 根据API Key查询租户
     */
    @Select("SELECT * FROM tenant WHERE api_key = #{apiKey} AND deleted = 0")
    Tenant selectByApiKey(@Param("apiKey") String apiKey);
}
