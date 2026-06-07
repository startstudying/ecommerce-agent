package com.ecommerce.agent.billing.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.billing.entity.PackagePlan;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 套餐 Mapper
 */
@Mapper
public interface PackagePlanMapper extends BaseMapper<PackagePlan> {

    /**
     * 根据编码查询套餐
     */
    @Select("SELECT * FROM package_plan WHERE plan_code = #{code}")
    PackagePlan selectByCode(@Param("code") String code);

    /**
     * 查询所有公开套餐
     */
    @Select("SELECT * FROM package_plan WHERE is_public = 1 AND status = 1 ORDER BY sort_order ASC")
    List<PackagePlan> selectPublicPlans();
}
