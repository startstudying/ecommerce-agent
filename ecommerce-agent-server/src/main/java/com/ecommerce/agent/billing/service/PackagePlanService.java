package com.ecommerce.agent.billing.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ecommerce.agent.billing.dto.PackagePlanDTO;
import com.ecommerce.agent.billing.entity.PackagePlan;

import java.util.List;

/**
 * 套餐服务接口
 */
public interface PackagePlanService extends IService<PackagePlan> {

    /**
     * 获取所有公开的套餐
     */
    List<PackagePlanDTO> getPublicPlans();

    /**
     * 根据编码获取套餐
     */
    PackagePlan getByCode(String planCode);

    /**
     * 创建默认套餐套餐（初始化时使用）
     */
    void initDefaultPlans();
}
