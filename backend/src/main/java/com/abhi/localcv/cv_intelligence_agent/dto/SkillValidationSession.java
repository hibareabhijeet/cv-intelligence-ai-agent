package com.abhi.localcv.cv_intelligence_agent.dto;

import java.time.Instant;
import java.util.List;

public record SkillValidationSession(
        String jdId,
        List<SkillGapQuestion> questions,
        List<SkillValidationAnswer> answers,
        Instant updatedAt
) {}
