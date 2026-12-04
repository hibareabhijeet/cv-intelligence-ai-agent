package com.abhi.localcv.cv_intelligence_agent.model;

import java.time.Instant;

public record JobDescription(
        String id,
        String roleTitle,
        String companyName,
        String description,
        Instant createdAt,
        Instant updatedAt
) {}