package com.abhi.localcv.cv_intelligence_agent.model;

import java.time.Instant;

public record MasterCv(
        String id,
        String fileName,
        String contentType,
        String extractedText,
        int characterCount,
        int version,
        Instant approvedAt,
        Instant updatedAt
) {
}
