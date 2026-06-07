package com.ecommerce.agent.commerce.facade;

import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.common.context.RequestContextHolder;
import com.ecommerce.agent.dto.response.ProductResponse;
import com.ecommerce.agent.entity.Product;
import com.ecommerce.agent.mapper.ProductMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品应用服务 — AI Tool / Controller 统一入口
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductApplicationService {

    private final ProductMapper productMapper;

    /**
     * 按关键词搜索商品（租户隔离）
     */
    public List<ProductResponse> searchProducts(String keyword, int limit) {
        Long tenantId = RequestContextHolder.getTenantId();
        Long shopId = RequestContextHolder.getShopId();
        if (tenantId == null || shopId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "缺少租户上下文");
        }

        return productMapper.selectList(
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getTenantId, tenantId)
                        .eq(Product::getShopId, shopId)
                        .like(keyword != null && !keyword.isBlank(), Product::getProductName, keyword)
                        .last("LIMIT " + limit)
        ).stream().map(this::toResponse).collect(Collectors.toList());
    }

    /**
     * 按 ID 查询单个商品
     */
    public ProductResponse getProduct(Long productId) {
        Long tenantId = RequestContextHolder.getTenantId();
        Long shopId = RequestContextHolder.getShopId();
        if (tenantId == null || shopId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "缺少租户上下文");
        }

        Product p = productMapper.selectById(productId);
        if (p == null || !tenantId.equals(p.getTenantId()) || !shopId.equals(p.getShopId())) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }
        return toResponse(p);
    }

    private ProductResponse toResponse(Product p) {
        ProductResponse r = new ProductResponse();
        org.springframework.beans.BeanUtils.copyProperties(p, r);
        return r;
    }
}
