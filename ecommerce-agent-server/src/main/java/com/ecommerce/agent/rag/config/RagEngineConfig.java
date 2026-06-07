package com.ecommerce.agent.rag.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * RAG Engine configuration.
 * Parameters can be overridden via application.yml:
 * rag.engine.chunk-size=500
 * rag.engine.chunk-overlap=50
 * rag.engine.max-results=5
 * rag.engine.similarity-threshold=0.7
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "rag.engine")
public class RagEngineConfig {

    /** Maximum number of characters per text chunk. */
    private int chunkSize = 500;

    /** Number of overlapping characters between consecutive chunks. */
    private int chunkOverlap = 50;

    /** Default maximum number of search results to return. */
    private int maxResults = 5;

    /** Minimum cosine similarity score for a result to be included. */
    private double similarityThreshold = 0.7;
}
