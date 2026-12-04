package com.abhi.localcv.cv_intelligence_agent.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MasterCvApprovalRequest(

        @NotBlank
        @Size(max = 255)
        String fileName,

        @NotBlank
        String contentType,

        @NotBlank
        @Size(max = 1_000_000)
        String extractedText

) {
}