package com.ecommerce.agent.merchant.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.entity.Product;
import com.ecommerce.agent.entity.ProductCategory;
import com.ecommerce.agent.entity.ProductSku;
import com.ecommerce.agent.merchant.dto.ProductImportHistory;
import com.ecommerce.agent.merchant.dto.ProductImportRow;
import com.ecommerce.agent.merchant.dto.ProductImportResult;
import com.ecommerce.agent.mapper.ProductCategoryMapper;
import com.ecommerce.agent.mapper.ProductMapper;
import com.ecommerce.agent.mapper.ProductSkuMapper;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 商品 CSV 导入服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductImportService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
    private static final int MAX_ROWS = 1000;

    private final ProductMapper productMapper;
    private final ProductCategoryMapper productCategoryMapper;
    private final ProductSkuMapper productSkuMapper;

    /**
     * 解析 CSV 并返回预览结果（含校验）
     */
    public ProductImportResult preview(MultipartFile file) {
        validateFile(file);
        List<ProductImportRow> rows = parseCsv(file);
        validateRows(rows);
        return buildResult(rows);
    }

    /**
     * 确认导入：将校验通过的行写入数据库
     */
    @Transactional(rollbackFor = Exception.class)
    public ProductImportResult confirm(List<ProductImportRow> rows) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();

        // 重新校验
        validateRows(rows);

        int imported = 0;
        for (ProductImportRow row : rows) {
            if (!row.isValid()) {
                continue;
            }
            try {
                importSingleRow(row, tenantId, shopId);
                imported++;
            } catch (Exception e) {
                log.error("导入第{}行失败", row.getRowNumber(), e);
                row.getErrors().add("导入失败: " + e.getMessage());
            }
        }

        ProductImportResult result = buildResult(rows);
        result.setImportedCount(imported);
        return result;
    }

    private void importSingleRow(ProductImportRow row, Long tenantId, Long shopId) {
        // 查找或创建分类
        Long categoryId = findOrCreateCategory(row.getCategoryName(), tenantId, shopId);

        // 创建商品
        Product product = new Product();
        product.setProductCode(generateProductCode());
        product.setProductName(row.getProductName());
        product.setSubtitle(row.getSellingPoints());
        product.setCategoryId(categoryId);
        product.setMainImage(row.getImageUrl());
        product.setDetail(row.getDescription());
        product.setPrice(row.getPrice());
        product.setOriginPrice(row.getPrice());
        product.setStock(row.getStock());
        product.setStatus(0); // 默认下架
        product.setSalesCount(0);
        product.setTenantId(tenantId);
        product.setShopId(shopId);
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        product.setDeleted(0);
        productMapper.insert(product);

        // 如果有 SKU 名称，创建默认 SKU
        if (row.getSkuName() != null && !row.getSkuName().isBlank()) {
            ProductSku sku = new ProductSku();
            sku.setTenantId(tenantId);
            sku.setShopId(shopId);
            sku.setSkuCode(generateSkuCode());
            sku.setProductId(product.getId());
            sku.setSkuName(row.getSkuName());
            sku.setPrice(row.getPrice());
            sku.setStock(row.getStock());
            sku.setStatus(1);
            sku.setSalesCount(0);
            sku.setCreatedAt(LocalDateTime.now());
            sku.setUpdatedAt(LocalDateTime.now());
            sku.setDeleted(0);
            productSkuMapper.insert(sku);
        }
    }

    private Long findOrCreateCategory(String categoryName, Long tenantId, Long shopId) {
        if (categoryName == null || categoryName.isBlank()) {
            return null;
        }
        String trimmed = categoryName.trim();

        // 查找已有分类
        LambdaQueryWrapper<ProductCategory> qw = new LambdaQueryWrapper<>();
        qw.eq(ProductCategory::getCategoryName, trimmed)
          .eq(ProductCategory::getCategoryLevel, 1)
          .last("LIMIT 1");
        ProductCategory existing = productCategoryMapper.selectOne(qw);
        if (existing != null) {
            return existing.getId();
        }

        // 自动创建一级分类
        ProductCategory category = new ProductCategory();
        category.setParentId(0L);
        category.setCategoryName(trimmed);
        category.setCategoryLevel(1);
        category.setSortOrder(0);
        category.setStatus(1);
        category.setCreatedAt(LocalDateTime.now());
        category.setUpdatedAt(LocalDateTime.now());
        category.setDeleted(0);
        productCategoryMapper.insert(category);
        return category.getId();
    }

    /**
     * 解析 CSV 文件为行列表
     */
    private List<ProductImportRow> parseCsv(MultipartFile file) {
        List<ProductImportRow> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            String headerLine = reader.readLine();
            if (headerLine == null) {
                throw new IllegalArgumentException("CSV 文件为空");
            }

            // 解析表头，确定列索引
            String[] headers = parseCsvLine(headerLine);
            int nameIdx = findColumn(headers, "productName");
            int categoryIdx = findColumn(headers, "categoryName");
            int priceIdx = findColumn(headers, "price");
            int stockIdx = findColumn(headers, "stock");
            int descIdx = findColumn(headers, "description");
            int pointsIdx = findColumn(headers, "sellingPoints");
            int imageIdx = findColumn(headers, "imageUrl");
            int skuIdx = findColumn(headers, "skuName");

            if (nameIdx < 0) {
                throw new IllegalArgumentException("CSV 必须包含 productName 列");
            }
            if (priceIdx < 0) {
                throw new IllegalArgumentException("CSV 必须包含 price 列");
            }
            if (stockIdx < 0) {
                throw new IllegalArgumentException("CSV 必须包含 stock 列");
            }

            String line;
            int rowNum = 1;
            while ((line = reader.readLine()) != null && rowNum <= MAX_ROWS) {
                if (line.isBlank()) {
                    rowNum++;
                    continue;
                }
                String[] fields = parseCsvLine(line);
                ProductImportRow row = new ProductImportRow();
                row.setRowNumber(rowNum);
                row.setProductName(getField(fields, nameIdx));
                row.setCategoryName(getField(fields, categoryIdx));
                row.setPrice(parseBigDecimal(getField(fields, priceIdx)));
                row.setStock(parseInteger(getField(fields, stockIdx)));
                row.setDescription(getField(fields, descIdx));
                row.setSellingPoints(getField(fields, pointsIdx));
                row.setImageUrl(getField(fields, imageIdx));
                row.setSkuName(getField(fields, skuIdx));
                row.setErrors(new ArrayList<>());
                rows.add(row);
                rowNum++;
            }
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("CSV 解析失败: " + e.getMessage(), e);
        }
        return rows;
    }

    /**
     * 简单 CSV 行解析（支持带引号的字段）
     */
    private String[] parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        current.append('"');
                        i++; // skip escaped quote
                    } else {
                        inQuotes = false;
                    }
                } else {
                    current.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    fields.add(current.toString().trim());
                    current.setLength(0);
                } else {
                    current.append(c);
                }
            }
        }
        fields.add(current.toString().trim());
        return fields.toArray(new String[0]);
    }

    private int findColumn(String[] headers, String name) {
        for (int i = 0; i < headers.length; i++) {
            if (name.equalsIgnoreCase(headers[i].trim())) {
                return i;
            }
        }
        return -1;
    }

    private String getField(String[] fields, int idx) {
        if (idx < 0 || idx >= fields.length) {
            return null;
        }
        String val = fields[idx];
        return (val == null || val.isBlank()) ? null : val.trim();
    }

    private BigDecimal parseBigDecimal(String val) {
        if (val == null || val.isBlank()) return null;
        try {
            return new BigDecimal(val.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer parseInteger(String val) {
        if (val == null || val.isBlank()) return null;
        try {
            return Integer.parseInt(val.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 校验所有行
     */
    private void validateRows(List<ProductImportRow> rows) {
        for (ProductImportRow row : rows) {
            row.setErrors(new ArrayList<>());

            if (row.getProductName() == null || row.getProductName().isBlank()) {
                row.getErrors().add("商品名称不能为空");
            }
            if (row.getPrice() == null || row.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
                row.getErrors().add("价格必须大于 0");
            }
            if (row.getStock() == null || row.getStock() < 0) {
                row.getErrors().add("库存不能小于 0");
            }
        }
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("请上传 CSV 文件");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("文件大小不能超过 5MB");
        }
        String filename = file.getOriginalFilename();
        if (filename != null && !filename.toLowerCase().endsWith(".csv")) {
            throw new IllegalArgumentException("仅支持 CSV 文件");
        }
    }

    private ProductImportResult buildResult(List<ProductImportRow> rows) {
        ProductImportResult result = new ProductImportResult();
        result.setTotalRows(rows.size());
        result.setValidRows((int) rows.stream().filter(ProductImportRow::isValid).count());
        result.setInvalidRows((int) rows.stream().filter(r -> !r.isValid()).count());
        result.setRows(rows);
        return result;
    }

    private String generateProductCode() {
        return "P" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }

    private String generateSkuCode() {
        return "SKU" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
    }

    /**
     * 获取导入历史（基于商品表最近创建记录推算）
     */
    public List<ProductImportHistory> getImportHistory(Long tenantId, Long shopId) {
        List<ProductImportHistory> history = new ArrayList<>();

        // 查询最近7天内每天创建的商品数量
        LambdaQueryWrapper<Product> qw = new LambdaQueryWrapper<>();
        qw.eq(Product::getTenantId, tenantId)
          .eq(Product::getShopId, shopId)
          .ge(Product::getCreatedAt, LocalDateTime.now().minusDays(7))
          .orderByDesc(Product::getCreatedAt);

        List<Product> recentProducts = productMapper.selectList(qw);

        // 按日期分组统计
        Map<String, List<Product>> grouped = recentProducts.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        p -> p.getCreatedAt().toLocalDate().toString()));

        for (Map.Entry<String, List<Product>> entry : grouped.entrySet()) {
            ProductImportHistory h = new ProductImportHistory();
            List<Product> products = entry.getValue();
            h.setImportTime(products.get(0).getCreatedAt());
            h.setTotalRows(products.size());
            h.setSuccessCount(products.size());
            h.setFailCount(0);
            h.setOperator("系统");
            history.add(h);
        }

        return history;
    }
}
