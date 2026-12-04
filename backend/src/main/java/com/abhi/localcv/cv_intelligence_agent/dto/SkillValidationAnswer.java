package com.abhi.localcv.cv_intelligence_agent.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SkillValidationAnswer(
        @NotBlank String requirement,
        @NotBlank String experienceStatus,
        @Size(max = 3000) String experienceDetails
) {}
