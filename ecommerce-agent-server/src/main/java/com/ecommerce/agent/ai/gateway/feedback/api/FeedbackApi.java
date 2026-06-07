package com.ecommerce.agent.ai.gateway.feedback.api;

import java.time.LocalDateTime;

/**
 * Feedback API - cross-module contract for feedback read and write operations.
 * Extends FeedbackQueryApi with write operations.
 */
public interface FeedbackApi extends FeedbackQueryApi {

    /**
     * Submit feedback for a trace.
     *
     * @param traceId      trace database ID
    * @param rating       rating 1-5
    * @param feedbackType LIKE, DISLIKE, REPORT
    * @param feedbackText optional text feedback
     */
    void submitFeedback(Long traceId, Integer rating, String feedbackType, String feedbackText);

    /**
     * Get satisfaction rate within a date range.
     *
     * @param tenantId tenant ID
    * @param shopId   shop ID
    * @param from     start time
    * @param to       end time
     * @return satisfaction rate percentage
     */
    double getSatisfactionRate(Long tenantId, Long shopId, LocalDateTime from, LocalDateTime to);
}
