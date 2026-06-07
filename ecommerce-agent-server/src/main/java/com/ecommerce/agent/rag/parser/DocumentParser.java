package com.ecommerce.agent.rag.parser;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;

@Slf4j
@Component
public class DocumentParser {

    @Data
    public static class ParsedDocument {
        private String title;
        private String plainText;
        private String fileType;
        private long fileSize;
    }

    public ParsedDocument parse(String filename, byte[] content) {
        String ext = getExtension(filename).toLowerCase();
        ParsedDocument doc = new ParsedDocument();
        doc.setTitle(filename);
        doc.setFileType(ext);
        doc.setFileSize(content.length);

        switch (ext) {
            case "txt":
            case "md":
            case "markdown":
                doc.setPlainText(new String(content, StandardCharsets.UTF_8));
                break;
            case "pdf":
                doc.setPlainText("[PDF parsing not implemented in v1. Please upload TXT or Markdown files.]");
                log.warn("PDF parsing not supported in v1: {}", filename);
                break;
            case "docx":
            case "doc":
                doc.setPlainText("[DOCX parsing not implemented in v1. Please upload TXT or Markdown files.]");
                log.warn("DOCX parsing not supported in v1: {}", filename);
                break;
            default:
                doc.setPlainText(new String(content, StandardCharsets.UTF_8));
                log.warn("Unknown file type, treating as text: {}", filename);
        }

        return doc;
    }

    private String getExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        return lastDot > 0 ? filename.substring(lastDot + 1) : "";
    }
}
