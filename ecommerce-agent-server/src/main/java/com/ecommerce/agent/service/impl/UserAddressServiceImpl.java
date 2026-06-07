package com.ecommerce.agent.service.impl;

import com.ecommerce.agent.entity.UserAddress;
import com.ecommerce.agent.mapper.UserAddressMapper;
import com.ecommerce.agent.service.UserAddressService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户地址服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserAddressServiceImpl implements UserAddressService {

    private final UserAddressMapper userAddressMapper;

    @Override
    public List<UserAddress> getUserAddressList(Long userId) {
        return userAddressMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserAddress>()
                        .eq(UserAddress::getUserId, userId)
                        .eq(UserAddress::getDeleted, 0)
                        .orderByDesc(UserAddress::getIsDefault)
        );
    }

    @Override
    public UserAddress getDefaultAddress(Long userId) {
        return userAddressMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UserAddress>()
                        .eq(UserAddress::getUserId, userId)
                        .eq(UserAddress::getIsDefault, 1)
                        .eq(UserAddress::getDeleted, 0)
        );
    }

    @Override
    public UserAddress getById(Long addressId) {
        return userAddressMapper.selectById(addressId);
    }

    @Override
    public boolean checkAddressOwner(Long addressId, Long userId) {
        UserAddress address = getById(addressId);
        return address != null && address.getUserId().equals(userId);
    }

    @Override
    public Long addAddress(Long userId, UserAddress address) {
        address.setUserId(userId);
        address.setCreatedAt(LocalDateTime.now());
        address.setUpdatedAt(LocalDateTime.now());
        userAddressMapper.insert(address);
        return address.getId();
    }

    @Override
    public boolean updateAddress(Long userId, UserAddress address) {
        address.setUpdatedAt(LocalDateTime.now());
        userAddressMapper.updateById(address);
        return true;
    }

    @Override
    public boolean deleteAddress(Long userId, Long addressId) {
        UserAddress address = new UserAddress();
        address.setId(addressId);
        address.setDeleted(1);
        address.setUpdatedAt(LocalDateTime.now());
        userAddressMapper.updateById(address);
        return true;
    }

    @Override
    public boolean setDefaultAddress(Long userId, Long addressId) {
        // 取消其他默认地址
        userAddressMapper.update(null,
                new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<UserAddress>()
                        .eq(UserAddress::getUserId, userId)
                        .set(UserAddress::getIsDefault, 0));

        // 设置新的默认地址
        UserAddress address = new UserAddress();
        address.setId(addressId);
        address.setIsDefault(1);
        address.setUpdatedAt(LocalDateTime.now());
        userAddressMapper.updateById(address);
        return true;
    }
}
