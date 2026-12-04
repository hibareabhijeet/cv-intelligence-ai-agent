package com.abhi.localcv.cv_intelligence_agent.dto;

public record CvUploadResponse(
        String fileName,
        String contentType,
        String extractedText,
        int characterCount
) {
}
