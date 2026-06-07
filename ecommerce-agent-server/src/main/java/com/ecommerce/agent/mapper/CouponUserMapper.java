package com.ecommerce.agent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.entity.CouponUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户优惠券关联Mapper接口
 */
@Mapper
public interface CouponUserMapper extends BaseMapper<CouponUser> {
}
