package com.abhi.localcv.cv_intelligence_agent.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JobDescriptionRequest(

        @NotBlank
        @Size(max = 255)
        String roleTitle,

        @NotBlank
        @Size(max = 255)
        String companyName,

        @NotBlank
        @Size(max = 100000)
        String description
) {}