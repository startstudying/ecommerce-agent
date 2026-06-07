package com.ecommerce.agent.dto.request;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 商品搜索请求DTO
 */
@Data
public class ProductSearchRequest {

    private String keyword;

    private Long categoryId;

    private BigDecimal minPrice;

    private BigDecimal maxPrice;

    private String sortField;

    private String sortOrder;

    private Integer page = 1;

    private Integer size = 10;
}
