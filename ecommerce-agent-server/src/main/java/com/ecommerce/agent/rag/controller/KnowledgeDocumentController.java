package com.ecommerce.agent.rag.controller;

import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.rag.dto.DocumentResponse;
import com.ecommerce.agent.rag.dto.RagSearchRequest;
import com.ecommerce.agent.rag.dto.RagSearchResult;
import com.ecommerce.agent.rag.service.KnowledgeDocumentService;
import com.ecommerce.agent.rag.service.RagSearchService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/knowledge/documents")
@RequiredArgsConstructor
public class KnowledgeDocumentController {

    private final KnowledgeDocumentService documentService;
    private final RagSearchService ragSearchService;

    @PostMapping("/upload")
    public Result<Long> upload(@RequestParam("kbId") Long kbId, @RequestParam("file") MultipartFile file) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        Long userId = TenantContextHolder.getUserId();
        if (tenantId == null || shopId == null) {
            return Result.fail("租户信息未设置");
        }
        if (kbId == null) {
            return Result.fail("知识库ID不能为空");
        }
        if (file == null || file.isEmpty()) {
            return Result.fail("文件不能为空");
        }

        try {
            String filename = file.getOriginalFilename();
            byte[] content = file.getBytes();
            Long docId = documentService.uploadDocument(tenantId, shopId, userId, kbId, filename, content);
            return Result.success(docId);
        } catch (IOException e) {
            return Result.error("文件读取失败: " + e.getMessage());
        }
    }

    @GetMapping
    public Result<List<DocumentResponse>> list(@RequestParam(required = false) Long kbId) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId == null || shopId == null) {
            return Result.fail("租户信息未设置");
        }
        return Result.success(documentService.listDocuments(tenantId, shopId, kbId));
    }

    @DeleteMapping("/{docId}")
    public Result<Void> delete(@PathVariable Long docId) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId == null || shopId == null) {
            return Result.fail("租户信息未设置");
        }
        documentService.deleteDocument(tenantId, shopId, docId);
        return Result.success();
    }

    @PostMapping("/{docId}/reindex")
    public Result<Void> reindex(@PathVariable Long docId) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId == null || shopId == null) {
            return Result.fail("租户信息未设置");
        }
        documentService.reindexDocument(tenantId, shopId, docId);
        return Result.success();
    }

    @PostMapping("/search")
    public Result<List<RagSearchResult>> search(@RequestBody RagSearchRequest request) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId == null || shopId == null) {
            return Result.fail("租户信息未设置");
        }
        if (request == null || request.getQuery() == null || request.getQuery().trim().isEmpty()) {
            return Result.fail("搜索关键词不能为空");
        }
        int topK = request.getTopK() != null && request.getTopK() > 0 ? request.getTopK() : 5;
        return Result.success(ragSearchService.search(tenantId, shopId, request.getKbId(), request.getQuery(), topK));
    }
}
