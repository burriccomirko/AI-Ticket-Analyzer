package com.burriccomirko.aiticketanalyzer.dto;

public record TicketAnalysisResponse(
        String category,
        String priority,
        String summary,
        String suggestedAction,
        boolean humanReviewRequired
) {
}