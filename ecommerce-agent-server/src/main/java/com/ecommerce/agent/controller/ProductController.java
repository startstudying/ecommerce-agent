package com.ecommerce.agent.controller;

import com.ecommerce.agent.common.PageResult;
import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.dto.request.ProductSearchRequest;
import com.ecommerce.agent.dto.response.ProductResponse;
import com.ecommerce.agent.dto.response.ProductSkuResponse;
import com.ecommerce.agent.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * 商品搜索
     */
    @GetMapping("/search")
    public Result<PageResult<ProductResponse>> searchProducts(ProductSearchRequest request) {
        log.info("Search products: {}", request.getKeyword());
        PageResult<ProductResponse> result = productService.searchProducts(request);
        return Result.ok(result);
    }

    /**
     * 商品详情
     */
    @GetMapping("/{productId}")
    public Result<ProductResponse> getProductDetail(@PathVariable Long productId) {
        ProductResponse response = productService.getProductDetail(productId);
        return Result.ok(response);
    }

    /**
     * 获取SKU列表
     */
    @GetMapping("/{productId}/skus")
    public Result<List<ProductSkuResponse>> getProductSkus(@PathVariable Long productId) {
        List<ProductSkuResponse> skus = productService.getProductSkus(productId);
        return Result.ok(skus);
    }

    /**
     * SKU详情
     */
    @GetMapping("/sku/{skuId}")
    public Result<ProductSkuResponse> getSkuDetail(@PathVariable Long skuId) {
        ProductSkuResponse response = productService.getSkuDetail(skuId);
        return Result.ok(response);
    }

    /**
     * 商品对比
     */
    @PostMapping("/compare")
    public Result<List<ProductResponse>> compareProducts(@RequestBody List<Long> productIds) {
        List<ProductResponse> products = productService.compareProducts(productIds);
        return Result.ok(products);
    }

    /**
     * 商品推荐
     */
    @GetMapping("/recommend")
    public Result<List<ProductResponse>> recommendProducts(
            @RequestParam(defaultValue = "10") int limit) {
        // TODO: 从UserContext获取userId
        List<ProductResponse> products = productService.recommendProducts(null, limit);
        return Result.ok(products);
    }
}
