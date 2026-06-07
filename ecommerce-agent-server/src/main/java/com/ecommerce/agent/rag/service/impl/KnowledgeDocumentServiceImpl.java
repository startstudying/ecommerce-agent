package com.ecommerce.agent.rag.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.rag.chunk.TextChunker;
import com.ecommerce.agent.rag.dto.DocumentResponse;
import com.ecommerce.agent.rag.embedding.EmbeddingService;
import com.ecommerce.agent.rag.entity.KbDocChunk;
import com.ecommerce.agent.rag.entity.KbDocument;
import com.ecommerce.agent.rag.entity.KbIndexTask;
import com.ecommerce.agent.rag.mapper.KbDocChunkMapper;
import com.ecommerce.agent.rag.mapper.KbDocumentMapper;
import com.ecommerce.agent.rag.mapper.KbIndexTaskMapper;
import com.ecommerce.agent.rag.parser.DocumentParser;
import com.ecommerce.agent.rag.service.KnowledgeDocumentService;
import com.ecommerce.agent.rag.storage.FileStorageService;
import com.ecommerce.agent.rag.vector.VectorStoreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeDocumentServiceImpl implements KnowledgeDocumentService {

    private final FileStorageService fileStorageService;
    private final DocumentParser documentParser;
    private final TextChunker textChunker;
    private final EmbeddingService embeddingService;
    private final VectorStoreService vectorStoreService;
    private final KbDocumentMapper kbDocumentMapper;
    private final KbIndexTaskMapper kbIndexTaskMapper;
    private final KbDocChunkMapper kbDocChunkMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long uploadDocument(Long tenantId, Long shopId, Long userId, Long kbId, String filename, byte[] content) {
        // Save file
        String storagePath = fileStorageService.upload(tenantId, shopId, 0L, filename, content);

        // Insert kb_document
        KbDocument doc = new KbDocument();
        doc.setTenantId(tenantId);
        doc.setShopId(shopId);
        doc.setKbId(kbId);
        doc.setDocName(filename);
        int lastDot = filename.lastIndexOf('.');
        doc.setFileType(lastDot > 0 ? filename.substring(lastDot + 1) : "");
        doc.setFileSize((long) content.length);
        doc.setStoragePath(storagePath);
        doc.setStatus("PENDING");
        doc.setVersion(1);
        doc.setChunkCount(0);
        doc.setUploadedBy(userId);
        doc.setCreatedAt(LocalDateTime.now());
        doc.setUpdatedAt(LocalDateTime.now());
        kbDocumentMapper.insert(doc);

        // Update storage path with real docId
        String finalPath = fileStorageService.upload(tenantId, shopId, doc.getId(), filename, content);
        doc.setStoragePath(finalPath);
        kbDocumentMapper.updateById(doc);

        // Create index task
        KbIndexTask task = new KbIndexTask();
        task.setTenantId(tenantId);
        task.setShopId(shopId);
        task.setDocId(doc.getId());
        task.setTaskType("INDEX");
        task.setStatus("PENDING");
        task.setRetryCount(0);
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        kbIndexTaskMapper.insert(task);

        // Process index task
        processIndexTask(task);

        return doc.getId();
    }

    private void processIndexTask(KbIndexTask task) {
        task.setStatus("PROCESSING");
        task.setStartedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        kbIndexTaskMapper.updateById(task);

        try {
            KbDocument doc = kbDocumentMapper.selectById(task.getDocId());
            if (doc == null) {
                throw new BusinessException(ErrorCode.NOT_FOUND, "文档不存在");
            }

            // Download file
            byte[] content = fileStorageService.download(doc.getStoragePath());

            // Parse document
            DocumentParser.ParsedDocument parsed = documentParser.parse(doc.getDocName(), content);

            // Chunk text
            List<TextChunker.Chunk> chunks = textChunker.chunk(parsed.getPlainText());

            // Save chunks
            List<KbDocChunk> savedChunks = new ArrayList<>();
            for (TextChunker.Chunk chunk : chunks) {
                KbDocChunk kbChunk = new KbDocChunk();
                kbChunk.setTenantId(doc.getTenantId());
                kbChunk.setShopId(doc.getShopId());
                kbChunk.setKbId(doc.getKbId());
                kbChunk.setDocId(doc.getId());
                kbChunk.setChunkIndex(chunk.getIndex());
                kbChunk.setContent(chunk.getContent());
                kbChunk.setContentHash(String.valueOf(chunk.getContent().hashCode()));
                kbChunk.setTokenCount(chunk.getTokenCount());
                kbChunk.setPageNo(0);
                kbChunk.setSectionTitle("");
                kbChunk.setStatus("ACTIVE");
                kbChunk.setCreatedAt(LocalDateTime.now());
                kbChunk.setUpdatedAt(LocalDateTime.now());
                kbDocChunkMapper.insert(kbChunk);
                savedChunks.add(kbChunk);
            }

            // Embed and save vectors
            List<String> chunkTexts = savedChunks.stream()
                .map(KbDocChunk::getContent)
                .collect(Collectors.toList());
            List<float[]> embeddings = embeddingService.embed(chunkTexts);

            for (int i = 0; i < savedChunks.size(); i++) {
                KbDocChunk chunk = savedChunks.get(i);
                String vectorId = doc.getTenantId() + "_" + doc.getShopId() + "_" + chunk.getId();
                vectorStoreService.upsert(vectorId, embeddings.get(i), doc.getTenantId(), doc.getShopId(), doc.getKbId(), doc.getId(), chunk.getId());
                chunk.setVectorId(vectorId);
                kbDocChunkMapper.updateById(chunk);
            }

            // Update document status
            doc.setStatus("ACTIVE");
            doc.setChunkCount(savedChunks.size());
            doc.setUpdatedAt(LocalDateTime.now());
            kbDocumentMapper.updateById(doc);

            // Update task status
            task.setStatus("SUCCESS");
            task.setFinishedAt(LocalDateTime.now());
            task.setUpdatedAt(LocalDateTime.now());
            kbIndexTaskMapper.updateById(task);

            log.info("Document indexed successfully: docId={}, chunks={}", doc.getId(), savedChunks.size());
        } catch (Exception e) {
            log.error("Index task failed: taskId={}, docId={}", task.getId(), task.getDocId(), e);
            task.setStatus("FAILED");
            task.setErrorMessage(e.getMessage());
            task.setFinishedAt(LocalDateTime.now());
            task.setUpdatedAt(LocalDateTime.now());
            kbIndexTaskMapper.updateById(task);

            KbDocument doc = kbDocumentMapper.selectById(task.getDocId());
            if (doc != null) {
                doc.setStatus("FAILED");
                doc.setErrorMessage(e.getMessage());
                doc.setUpdatedAt(LocalDateTime.now());
                kbDocumentMapper.updateById(doc);
            }
        }
    }

    @Override
    public List<DocumentResponse> listDocuments(Long tenantId, Long shopId, Long kbId) {
        LambdaQueryWrapper<KbDocument> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KbDocument::getTenantId, tenantId)
               .eq(KbDocument::getShopId, shopId);
        if (kbId != null) {
            wrapper.eq(KbDocument::getKbId, kbId);
        }
        wrapper.orderByDesc(KbDocument::getCreatedAt);

        List<KbDocument> docs = kbDocumentMapper.selectList(wrapper);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        return docs.stream().map(doc -> {
            DocumentResponse resp = new DocumentResponse();
            resp.setId(doc.getId());
            resp.setDocName(doc.getDocName());
            resp.setFileType(doc.getFileType());
            resp.setFileSize(doc.getFileSize());
            resp.setStatus(doc.getStatus());
            resp.setChunkCount(doc.getChunkCount());
            resp.setCreatedAt(doc.getCreatedAt() != null ? doc.getCreatedAt().format(formatter) : null);
            return resp;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDocument(Long tenantId, Long shopId, Long docId) {
        KbDocument doc = kbDocumentMapper.selectById(docId);
        if (doc == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "文档不存在");
        }
        if (!tenantId.equals(doc.getTenantId()) || !shopId.equals(doc.getShopId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权访问该文档");
        }

        // Update doc status to DELETED
        doc.setStatus("DELETED");
        doc.setUpdatedAt(LocalDateTime.now());
        kbDocumentMapper.updateById(doc);

        // Delete vectors
        vectorStoreService.deleteByDocId(docId);

        // Update chunks to DELETED
        LambdaQueryWrapper<KbDocChunk> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KbDocChunk::getDocId, docId);
        List<KbDocChunk> chunks = kbDocChunkMapper.selectList(wrapper);
        for (KbDocChunk chunk : chunks) {
            chunk.setStatus("DELETED");
            chunk.setUpdatedAt(LocalDateTime.now());
            kbDocChunkMapper.updateById(chunk);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reindexDocument(Long tenantId, Long shopId, Long docId) {
        KbDocument doc = kbDocumentMapper.selectById(docId);
        if (doc == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "文档不存在");
        }
        if (!tenantId.equals(doc.getTenantId()) || !shopId.equals(doc.getShopId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权访问该文档");
        }

        // Delete old vectors and chunks
        vectorStoreService.deleteByDocId(docId);
        LambdaQueryWrapper<KbDocChunk> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(KbDocChunk::getDocId, docId);
        List<KbDocChunk> oldChunks = kbDocChunkMapper.selectList(wrapper);
        for (KbDocChunk chunk : oldChunks) {
            chunk.setStatus("DELETED");
            chunk.setUpdatedAt(LocalDateTime.now());
            kbDocChunkMapper.updateById(chunk);
        }

        // Increment version
        doc.setVersion(doc.getVersion() + 1);
        doc.setStatus("PENDING");
        doc.setChunkCount(0);
        doc.setUpdatedAt(LocalDateTime.now());
        kbDocumentMapper.updateById(doc);

        // Create new REINDEX task
        KbIndexTask task = new KbIndexTask();
        task.setTenantId(tenantId);
        task.setShopId(shopId);
        task.setDocId(docId);
        task.setTaskType("REINDEX");
        task.setStatus("PENDING");
        task.setRetryCount(0);
        task.setCreatedAt(LocalDateTime.now());
        task.setUpdatedAt(LocalDateTime.now());
        kbIndexTaskMapper.insert(task);

        // Process index task
        processIndexTask(task);
    }
}
