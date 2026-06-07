package com.ecommerce.agent.agent.tools;

import com.ecommerce.agent.common.PageResult;
import com.ecommerce.agent.dto.request.CreateOrderDraftRequest;
import com.ecommerce.agent.dto.request.OrderDraftItemRequest;
import com.ecommerce.agent.dto.response.OrderDraftResponse;
import com.ecommerce.agent.dto.response.ProductResponse;
import com.ecommerce.agent.dto.response.SalesOrderResponse;
import com.ecommerce.agent.security.UserContext;
import com.ecommerce.agent.service.InventoryService;
import com.ecommerce.agent.service.OrderDraftService;
import com.ecommerce.agent.service.OrderService;
import com.ecommerce.agent.service.ProductService;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 商品工具 - 供Agent调用
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProductTool {

    private final ProductService productService;
    private final InventoryService inventoryService;

    /**
     * 搜索商品
     */
    @Tool("根据关键词搜索商品，参数：keyword-搜索关键词，page-页码(默认1)，size-每页数量(默认10)")
    public String searchProducts(String keyword, Integer page, Integer size) {
        try {
            if (page == null) page = 1;
            if (size == null) size = 10;

            PageResult<ProductResponse> result = productService.searchProducts(keyword, page, size);
            if (result == null || result.getList() == null || result.getList().isEmpty()) {
                return "未找到相关商品，请试试其他关键词";
            }

            StringBuilder sb = new StringBuilder();
            sb.append("找到 ").append(result.getTotal()).append(" 个相关商品:\n\n");
            for (int i = 0; i < result.getList().size(); i++) {
                ProductResponse p = result.getList().get(i);
                sb.append(i + 1).append(". ").append(p.getProductName())
                  .append(" | 品牌:").append(p.getBrand())
                  .append(" | 价格:¥").append(p.getPriceMin())
                  .append("~¥").append(p.getPriceMax())
                  .append(" | 销量:").append(p.getSalesCount())
                  .append("\n");
            }
            return sb.toString();
        } catch (Exception e) {
            log.error("Search products failed: keyword={}", keyword, e);
            return "搜索商品失败: " + e.getMessage();
        }
    }

    /**
     * 获取商品详情
     */
    @Tool("获取商品详细信息，参数：productId-商品ID")
    public String getProductDetail(Long productId) {
        try {
            ProductResponse product = productService.getProductDetail(productId);
            if (product == null) {
                return "商品不存在或已下架";
            }

            StringBuilder sb = new StringBuilder();
            sb.append("商品详情:\n");
            sb.append("名称: ").append(product.getProductName()).append("\n");
            sb.append("品牌: ").append(product.getBrand()).append("\n");
            sb.append("价格: ¥").append(product.getPriceMin()).append("~¥").append(product.getPriceMax()).append("\n");
            sb.append("销量: ").append(product.getSalesCount()).append("\n");
            sb.append("描述: ").append(product.getSubtitle()).append("\n");

            if (product.getSkus() != null && !product.getSkus().isEmpty()) {
                sb.append("\n可选规格:\n");
                product.getSkus().forEach(sku -> {
                    sb.append("- ").append(sku.getSkuName())
                      .append(" 价格:¥").append(sku.getPrice())
                      .append(" 库存:").append(sku.getStockQuantity())
                      .append("\n");
                });
            }
            return sb.toString();
        } catch (Exception e) {
            log.error("Get product detail failed: productId={}", productId, e);
            return "获取商品详情失败: " + e.getMessage();
        }
    }

    /**
     * 获取商品SKU列表
     */
    @Tool("获取商品的SKU列表，参数：productId-商品ID")
    public String getProductSkus(Long productId) {
        try {
            ProductResponse product = productService.getProductDetail(productId);
            if (product == null || product.getSkus() == null || product.getSkus().isEmpty()) {
                return "该商品暂无规格可选";
            }

            StringBuilder sb = new StringBuilder();
            sb.append("商品规格选项:\n");
            product.getSkus().forEach(sku -> {
                sb.append("SKU ID: ").append(sku.getId())
                  .append(" | ").append(sku.getSkuName())
                  .append(" | 价格:¥").append(sku.getPrice())
                  .append(" | 库存:").append(sku.getStockQuantity())
                  .append("\n");
            });
            return sb.toString();
        } catch (Exception e) {
            log.error("Get product SKUs failed: productId={}", productId, e);
            return "获取规格失败: " + e.getMessage();
        }
    }

    /**
     * 检查库存
     */
    @Tool("检查商品库存是否充足，参数：skuId-SKU ID，quantity-需要数量")
    public String checkStock(Long skuId, Integer quantity) {
        try {
            boolean available = inventoryService.checkStock(skuId, quantity);
            int availableStock = inventoryService.getAvailableStock(skuId);

            if (available) {
                return "库存充足，当前可用库存: " + availableStock + " 件";
            } else {
                return "库存不足，当前可用库存: " + availableStock + " 件，您需要: " + quantity + " 件";
            }
        } catch (Exception e) {
            log.error("Check stock failed: skuId={}, quantity={}", skuId, quantity, e);
            return "查询库存失败: " + e.getMessage();
        }
    }

    /**
     * 对比多个商品
     */
    public String compareProducts(List<Long> productIds) {
        try {
            if (productIds == null || productIds.size() < 2) {
                return "请至少选择2个商品进行对比";
            }
            if (productIds.size() > 4) {
                return "最多只能对比4个商品";
            }

            List<ProductResponse> products = new ArrayList<>();
            for (Long id : productIds) {
                ProductResponse p = productService.getProductDetail(id);
                if (p != null) products.add(p);
            }

            StringBuilder sb = new StringBuilder();
            sb.append("商品对比:\n\n");
            sb.append("名称 | ");
            products.forEach(p -> sb.append(p.getProductName()).append(" | "));
            sb.append("\n价格 | ");
            products.forEach(p -> sb.append("¥").append(p.getPriceMin()).append("~¥").append(p.getPriceMax()).append(" | "));
            sb.append("\n销量 | ");
            products.forEach(p -> sb.append(p.getSalesCount()).append(" | "));

            return sb.toString();
        } catch (Exception e) {
            log.error("Compare products failed", e);
            return "对比失败: " + e.getMessage();
        }
    }
}
