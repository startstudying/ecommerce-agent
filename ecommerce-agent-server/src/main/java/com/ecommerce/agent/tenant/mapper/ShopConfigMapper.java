package com.ecommerce.agent.tenant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.tenant.entity.ShopConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 店铺配置 Mapper
 */
@Mapper
public interface ShopConfigMapper extends BaseMapper<ShopConfig> {

    /**
     * 根据店铺ID查询配置
     */
    @Select("SELECT * FROM shop_config WHERE shop_id = #{shopId}")
    ShopConfig selectByShopId(@Param("shopId") Long shopId);

    /**
     * 查询店铺的Agent配置
     */
    @Select("SELECT agent_enabled, agent_welcome_message, agent_style, auto_create_draft, " +
            "auto_recommend_product, enable_after_sale FROM shop_config WHERE shop_id = #{shopId}")
    ShopConfig selectAgentConfig(@Param("shopId") Long shopId);
}
