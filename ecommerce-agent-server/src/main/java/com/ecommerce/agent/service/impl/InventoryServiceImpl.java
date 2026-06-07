package com.ecommerce.agent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.common.RedisKeyConstants;
import com.ecommerce.agent.entity.Inventory;
import com.ecommerce.agent.mapper.InventoryMapper;
import com.ecommerce.agent.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

/**
 * 库存服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final InventoryMapper inventoryMapper;
    private final StringRedisTemplate redisTemplate;

    @Override
    public int getAvailableStock(Long skuId) {
        Inventory inventory = inventoryMapper.selectOne(
                new LambdaQueryWrapper<Inventory>()
                        .eq(Inventory::getSkuId, skuId)
        );
        if (inventory == null) {
            return 0;
        }
        return inventory.getStockQuantity() - inventory.getLockedQuantity();
    }

    @Override
    public boolean checkStock(Long skuId, int quantity) {
        if (quantity <= 0) {
            return false;
        }
        int availableStock = getAvailableStock(skuId);
        return availableStock >= quantity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean lockStock(Long skuId, int quantity, String orderNo) {
        if (quantity <= 0) {
            return false;
        }

        // 使用Redis分布式锁防止并发问题
        String lockKey = RedisKeyConstants.format(RedisKeyConstants.LOCK_INVENTORY, skuId);
        Boolean locked = redisTemplate.opsForValue()
                .setIfAbsent(lockKey, orderNo, 10, TimeUnit.SECONDS);

        if (!Boolean.TRUE.equals(locked)) {
            log.warn("Failed to acquire inventory lock for skuId: {}", skuId);
            return false;
        }

        try {
            // 再次检查库存
            if (!checkStock(skuId, quantity)) {
                log.warn("Insufficient stock for skuId: {}, required: {}", skuId, quantity);
                return false;
            }

            // 使用乐观锁更新库存
            // 条件：stock_quantity - locked_quantity >= quantity（可用库存充足）
            int affected = inventoryMapper.update(null,
                    new LambdaUpdateWrapper<Inventory>()
                            .eq(Inventory::getSkuId, skuId)
                            .apply("stock_quantity - locked_quantity >= {0}", quantity)
                            .setSql("locked_quantity = locked_quantity + " + quantity)
            );

            if (affected <= 0) {
                log.warn("Failed to lock stock for skuId: {}, quantity: {}", skuId, quantity);
                return false;
            }

            // 记录锁定关系到Redis，用于后续释放
            String inventoryLockKey = RedisKeyConstants.format(
                    RedisKeyConstants.INVENTORY_LOCK, skuId, orderNo);
            redisTemplate.opsForValue().set(inventoryLockKey, String.valueOf(quantity), 30, TimeUnit.MINUTES);

            log.info("Locked stock for skuId: {}, quantity: {}, orderNo: {}", skuId, quantity, orderNo);
            return true;

        } finally {
            // 释放分布式锁
            redisTemplate.delete(lockKey);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean releaseStock(Long skuId, int quantity, String orderNo) {
        if (quantity <= 0) {
            return false;
        }

        // 检查是否已锁定
        String inventoryLockKey = RedisKeyConstants.format(
                RedisKeyConstants.INVENTORY_LOCK, skuId, orderNo);
        String lockedQuantity = redisTemplate.opsForValue().get(inventoryLockKey);

        if (lockedQuantity == null) {
            log.warn("No stock lock found for skuId: {}, orderNo: {}", skuId, orderNo);
            return false;
        }

        // 使用分布式锁
        String lockKey = RedisKeyConstants.format(RedisKeyConstants.LOCK_INVENTORY, skuId);
        Boolean locked = redisTemplate.opsForValue()
                .setIfAbsent(lockKey, orderNo, 10, TimeUnit.SECONDS);

        if (!Boolean.TRUE.equals(locked)) {
            log.warn("Failed to acquire inventory lock for releasing stock, skuId: {}", skuId);
            return false;
        }

        try {
            // 释放锁定库存
            int affected = inventoryMapper.update(null,
                    new LambdaUpdateWrapper<Inventory>()
                            .eq(Inventory::getSkuId, skuId)
                            .ge(Inventory::getLockedQuantity, quantity)
                            .setSql("locked_quantity = locked_quantity - " + quantity)
            );

            if (affected <= 0) {
                log.warn("Failed to release stock for skuId: {}, quantity: {}", skuId, quantity);
                return false;
            }

            // 删除Redis中的锁定记录
            redisTemplate.delete(inventoryLockKey);

            log.info("Released stock for skuId: {}, quantity: {}, orderNo: {}", skuId, quantity, orderNo);
            return true;

        } finally {
            redisTemplate.delete(lockKey);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deductStock(Long skuId, int quantity) {
        if (quantity <= 0) {
            return false;
        }

        // 使用分布式锁
        String lockKey = RedisKeyConstants.format(RedisKeyConstants.LOCK_INVENTORY, skuId);
        Boolean locked = redisTemplate.opsForValue()
                .setIfAbsent(lockKey, "deduct", 10, TimeUnit.SECONDS);

        if (!Boolean.TRUE.equals(locked)) {
            log.warn("Failed to acquire inventory lock for deducting stock, skuId: {}", skuId);
            return false;
        }

        try {
            // 扣减库存（从锁定中扣减）
            int affected = inventoryMapper.update(null,
                    new LambdaUpdateWrapper<Inventory>()
                            .eq(Inventory::getSkuId, skuId)
                            .ge(Inventory::getLockedQuantity, quantity)
                            .setSql("stock_quantity = stock_quantity - " + quantity)
                            .setSql("locked_quantity = locked_quantity - " + quantity)
            );

            if (affected <= 0) {
                log.warn("Failed to deduct stock for skuId: {}, quantity: {}", skuId, quantity);
                throw new BusinessException(ErrorCode.STOCK_NOT_ENOUGH, "库存不足或锁定已过期");
            }

            log.info("Deducted stock for skuId: {}, quantity: {}", skuId, quantity);
            return true;

        } finally {
            redisTemplate.delete(lockKey);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean increaseStock(Long skuId, int quantity) {
        if (quantity <= 0) {
            return false;
        }

        // 使用分布式锁
        String lockKey = RedisKeyConstants.format(RedisKeyConstants.LOCK_INVENTORY, skuId);
        Boolean locked = redisTemplate.opsForValue()
                .setIfAbsent(lockKey, "increase", 10, TimeUnit.SECONDS);

        if (!Boolean.TRUE.equals(locked)) {
            log.warn("Failed to acquire inventory lock for increasing stock, skuId: {}", skuId);
            return false;
        }

        try {
            // 增加库存
            int affected = inventoryMapper.update(null,
                    new LambdaUpdateWrapper<Inventory>()
                            .eq(Inventory::getSkuId, skuId)
                            .setSql("stock_quantity = stock_quantity + " + quantity)
            );

            if (affected <= 0) {
                log.warn("Failed to increase stock for skuId: {}, quantity: {}", skuId, quantity);
                return false;
            }

            log.info("Increased stock for skuId: {}, quantity: {}", skuId, quantity);
            return true;

        } finally {
            redisTemplate.delete(lockKey);
        }
    }
}
