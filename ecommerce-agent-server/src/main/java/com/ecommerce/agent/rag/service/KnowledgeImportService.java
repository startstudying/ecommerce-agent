package com.ecommerce.agent.rag.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.rag.dto.KnowledgeImportRow;
import com.ecommerce.agent.rag.dto.KnowledgeImportResult;
import com.ecommerce.agent.rag.entity.KnowledgeItem;
import com.ecommerce.agent.rag.mapper.KnowledgeItemMapper;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 知识库 CSV 导入服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeImportService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
    private static final int MAX_ROWS = 1000;

    private final KnowledgeCategoryService knowledgeCategoryService;
    private final KnowledgeItemService knowledgeItemService;
    private final KnowledgeItemMapper knowledgeItemMapper;

    /**
     * 解析 CSV 并返回预览结果（含校验）
     */
    public KnowledgeImportResult preview(MultipartFile file) {
        validateFile(file);
        List<KnowledgeImportRow> rows = parseCsv(file);
        validateRows(rows);
        return buildResult(rows);
    }

    /**
     * 确认导入：将校验通过的行写入数据库
     */
    @Transactional(rollbackFor = Exception.class)
    public KnowledgeImportResult confirm(List<KnowledgeImportRow> rows) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        Long userId = TenantContextHolder.getUserId();

        // 重新校验
        validateRows(rows);

        int imported = 0;
        for (KnowledgeImportRow row : rows) {
            if (!row.isValid()) {
                continue;
            }
            try {
                importSingleRow(row, tenantId, shopId, userId);
                imported++;
            } catch (Exception e) {
                log.error("导入第{}行失败", row.getRowNumber(), e);
                row.getErrors().add("导入失败: " + e.getMessage());
            }
        }

        KnowledgeImportResult result = buildResult(rows);
        result.setImportedCount(imported);
        return result;
    }

    /**
     * 获取导入历史：最近 7 天按日期聚合的知识条目创建数
     */
    public List<Map<String, Object>> getImportHistory(Long tenantId, Long shopId) {
        LocalDateTime since = LocalDate.now().minusDays(7).atStartOfDay();

        LambdaQueryWrapper<KnowledgeItem> wrapper = new LambdaQueryWrapper<KnowledgeItem>()
                .eq(KnowledgeItem::getTenantId, tenantId)
                .eq(KnowledgeItem::getShopId, shopId)
                .ge(KnowledgeItem::getCreatedAt, since)
                .orderByDesc(KnowledgeItem::getCreatedAt);

        List<KnowledgeItem> items = knowledgeItemMapper.selectList(wrapper);

        // 按日期分组统计
        Map<String, Long> byDate = items.stream()
                .filter(i -> i.getCreatedAt() != null)
                .collect(Collectors.groupingBy(
                        i -> i.getCreatedAt().toLocalDate().toString(),
                        Collectors.counting()
                ));

        List<Map<String, Object>> history = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            String date = LocalDate.now().minusDays(i).toString();
            Map<String, Object> entry = new HashMap<>();
            entry.put("date", date);
            entry.put("count", byDate.getOrDefault(date, 0L));
            history.add(entry);
        }
        return history;
    }

    private void importSingleRow(KnowledgeImportRow row, Long tenantId, Long shopId, Long userId) {
        // 查找或创建分类
        Long categoryId = knowledgeCategoryService.findOrCreate(row.getCategory(), tenantId, shopId);

        // 创建知识条目
        KnowledgeItem item = new KnowledgeItem();
        item.setTenantId(tenantId);
        item.setShopId(shopId);
        item.setCategoryId(categoryId);
        item.setItemType(1); // FAQ
        item.setTitle(truncate(row.getQuestion(), 255));
        item.setQuestion(row.getQuestion());
        item.setAnswer(row.getAnswer());
        item.setHitCount(0);
        item.setPriority(0);
        item.setStatus(1); // 启用
        item.setCreatedBy(userId);
        item.setUpdatedBy(userId);
        item.setCreatedAt(LocalDateTime.now());
        item.setUpdatedAt(LocalDateTime.now());
        item.setDeleted(0);
        knowledgeItemService.save(item);
    }

    /**
     * 解析 CSV 文件为行列表
     */
    private List<KnowledgeImportRow> parseCsv(MultipartFile file) {
        List<KnowledgeImportRow> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            String headerLine = reader.readLine();
            if (headerLine == null) {
                throw new IllegalArgumentException("CSV 文件为空");
            }

            // 解析表头，确定列索引
            String[] headers = parseCsvLine(headerLine);
            int questionIdx = findColumn(headers, "question");
            int answerIdx = findColumn(headers, "answer");
            int categoryIdx = findColumn(headers, "category");

            if (questionIdx < 0) {
                throw new IllegalArgumentException("CSV 必须包含 question 列");
            }
            if (answerIdx < 0) {
                throw new IllegalArgumentException("CSV 必须包含 answer 列");
            }

            String line;
            int rowNum = 1;
            while ((line = reader.readLine()) != null && rowNum <= MAX_ROWS) {
                if (line.isBlank()) {
                    rowNum++;
                    continue;
                }
                String[] fields = parseCsvLine(line);
                KnowledgeImportRow row = new KnowledgeImportRow();
                row.setRowNumber(rowNum);
                row.setQuestion(getField(fields, questionIdx));
                row.setAnswer(getField(fields, answerIdx));
                row.setCategory(getField(fields, categoryIdx));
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

    /**
     * 校验所有行
     */
    private void validateRows(List<KnowledgeImportRow> rows) {
        for (KnowledgeImportRow row : rows) {
            row.setErrors(new ArrayList<>());

            if (row.getQuestion() == null || row.getQuestion().isBlank()) {
                row.getErrors().add("问题不能为空");
            }
            if (row.getAnswer() == null || row.getAnswer().isBlank()) {
                row.getErrors().add("回答不能为空");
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

    private KnowledgeImportResult buildResult(List<KnowledgeImportRow> rows) {
        KnowledgeImportResult result = new KnowledgeImportResult();
        result.setTotalRows(rows.size());
        result.setValidRows((int) rows.stream().filter(KnowledgeImportRow::isValid).count());
        result.setInvalidRows((int) rows.stream().filter(r -> !r.isValid()).count());
        result.setRows(rows);
        return result;
    }

    private String truncate(String value, int maxLength) {
        if (value == null) return null;
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
