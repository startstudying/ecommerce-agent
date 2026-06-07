package com.ecommerce.agent.rag.embedding;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.*;

@Slf4j
@Service
public class EmbeddingService {
    private static final int DIMENSION = 384;

    public float[] embed(String text) {
        // Mock: use hash-based deterministic vector
        float[] vector = new float[DIMENSION];
        int seed = text.hashCode();
        Random random = new Random(seed);
        for (int i = 0; i < DIMENSION; i++) {
            vector[i] = (float) (random.nextGaussian() * 0.1);
        }
        // Normalize
        float norm = 0;
        for (float v : vector) norm += v * v;
        norm = (float) Math.sqrt(norm);
        if (norm > 0) {
            for (int i = 0; i < DIMENSION; i++) vector[i] /= norm;
        }
        log.debug("Mock embedding generated for text length: {}", text.length());
        return vector;
    }

    public List<float[]> embed(List<String> texts) {
        List<float[]> results = new ArrayList<>();
        for (String text : texts) {
            results.add(embed(text));
        }
        return results;
    }

    public int getDimension() {
        return DIMENSION;
    }
}
