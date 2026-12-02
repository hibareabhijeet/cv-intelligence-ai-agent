package com.abhi.localcv.cv_intelligence_agent.dto;

import jakarta.validation.constraints.NotBlank;

public record AiTestRequest(

        @NotBlank(message = "Prompt cannot be empty")
        String prompt

) {
}
