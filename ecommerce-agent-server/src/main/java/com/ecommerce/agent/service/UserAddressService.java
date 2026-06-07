package com.ecommerce.agent.service;

import com.ecommerce.agent.entity.UserAddress;

import java.util.List;

/**
 * 用户地址服务接口
 */
public interface UserAddressService {

    /**
     * 获取用户地址列表
     */
    List<UserAddress> getUserAddressList(Long userId);

    /**
     * 获取默认地址
     */
    UserAddress getDefaultAddress(Long userId);

    /**
     * 根据ID获取地址
     */
    UserAddress getById(Long addressId);

    /**
     * 检查地址归属
     */
    boolean checkAddressOwner(Long addressId, Long userId);

    /**
     * 添加地址
     */
    Long addAddress(Long userId, UserAddress address);

    /**
     * 更新地址
     */
    boolean updateAddress(Long userId, UserAddress address);

    /**
     * 删除地址
     */
    boolean deleteAddress(Long userId, Long addressId);

    /**
     * 设置默认地址
     */
    boolean setDefaultAddress(Long userId, Long addressId);

    /**
     * 根据用户ID获取地址列表（别名方法）
     */
    default List<UserAddress> getAddressesByUserId(Long userId) {
        return getUserAddressList(userId);
    }
}
