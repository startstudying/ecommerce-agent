package com.ecommerce.agent.rag.chunk;

import lombok.Data;
import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class TextChunker {
    private static final int CHUNK_SIZE = 500;
    private static final int OVERLAP = 100;

    @Data
    public static class Chunk {
        private int index;
        private String content;
        private int tokenCount;
    }

    public List<Chunk> chunk(String text) {
        List<Chunk> chunks = new ArrayList<>();
        if (text == null || text.trim().isEmpty()) {
            return chunks;
        }

        // Split by paragraphs first
        String[] paragraphs = text.split("\\n\\s*\\n");
        StringBuilder currentChunk = new StringBuilder();
        int chunkIndex = 0;

        for (String paragraph : paragraphs) {
            paragraph = paragraph.trim();
            if (paragraph.isEmpty()) continue;

            if (currentChunk.length() + paragraph.length() > CHUNK_SIZE && currentChunk.length() > 0) {
                chunks.add(createChunk(chunkIndex++, currentChunk.toString()));
                // Keep overlap
                String prev = currentChunk.toString();
                int overlapStart = Math.max(0, prev.length() - OVERLAP);
                currentChunk = new StringBuilder(prev.substring(overlapStart));
            }

            if (currentChunk.length() > 0) {
                currentChunk.append("\n\n");
            }
            currentChunk.append(paragraph);
        }

        if (currentChunk.length() > 0) {
            chunks.add(createChunk(chunkIndex, currentChunk.toString()));
        }

        return chunks;
    }

    private Chunk createChunk(int index, String content) {
        Chunk chunk = new Chunk();
        chunk.setIndex(index);
        chunk.setContent(content.trim());
        chunk.setTokenCount(content.length() / 2); // rough estimate
        return chunk;
    }
}
