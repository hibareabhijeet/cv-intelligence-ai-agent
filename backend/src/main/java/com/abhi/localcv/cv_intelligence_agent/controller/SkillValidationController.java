package com.abhi.localcv.cv_intelligence_agent.controller;

import com.abhi.localcv.cv_intelligence_agent.dto.SkillValidationAnswer;
import com.abhi.localcv.cv_intelligence_agent.dto.SkillValidationSession;
import com.abhi.localcv.cv_intelligence_agent.service.SkillValidationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/job-descriptions/{jdId}/skill-validation")
public class SkillValidationController {

    private final SkillValidationService service;

    public SkillValidationController(SkillValidationService service) {
        this.service = service;
    }

    @PostMapping("/generate")
    public SkillValidationSession generate(@PathVariable String jdId) {
        return service.generateQuestions(jdId);
    }

    @GetMapping
    public SkillValidationSession get(@PathVariable String jdId) {
        return service.getSession(jdId);
    }

    @PutMapping("/answers")
    public SkillValidationSession saveAnswers(
            @PathVariable String jdId,
            @Valid @RequestBody List<@Valid SkillValidationAnswer> answers) {
        return service.saveAnswers(jdId, answers);
    }
}
