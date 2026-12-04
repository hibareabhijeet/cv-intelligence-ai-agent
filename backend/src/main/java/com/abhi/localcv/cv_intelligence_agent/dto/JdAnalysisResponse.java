package com.abhi.localcv.cv_intelligence_agent.dto;

import java.util.List;

public record JdAnalysisResponse(
        String roleSummary,
        List<String> requiredTechnicalSkills,
        List<String> preferredTechnicalSkills,
        List<String> responsibilities,
        List<String> experienceRequirements,
        List<String> cloudAndArchitectureExpectations,
        List<String> qualifications,
        List<String> keywords
) {}
