package com.ecommerce.agent.rag.storage;

import org.springframework.stereotype.Service;
import java.io.*;
import java.nio.file.*;

@Service
public class FileStorageService {
    private final String basePath;

    public FileStorageService() {
        this.basePath = System.getProperty("user.dir") + File.separator + "uploads";
        try {
            Files.createDirectories(Paths.get(basePath));
        } catch (IOException e) {
            throw new RuntimeException("Failed to create upload directory", e);
        }
    }

    public String upload(Long tenantId, Long shopId, Long docId, String filename, byte[] content) {
        String path = String.format("%d/%d/%d/%s", tenantId, shopId, docId, filename);
        File file = new File(basePath, path);
        file.getParentFile().mkdirs();
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(content);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save file", e);
        }
        return path;
    }

    public byte[] download(String path) {
        File file = new File(basePath, path);
        if (!file.exists()) {
            throw new RuntimeException("File not found: " + path);
        }
        try {
            return Files.readAllBytes(file.toPath());
        } catch (IOException e) {
            throw new RuntimeException("Failed to read file", e);
        }
    }

    public void delete(String path) {
        File file = new File(basePath, path);
        if (file.exists()) {
            file.delete();
        }
    }

    public String getFileUrl(String path) {
        return "/api/knowledge/documents/file/" + path;
    }
}
