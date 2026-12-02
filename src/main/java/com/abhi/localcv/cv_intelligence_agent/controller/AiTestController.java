package com.abhi.localcv.cv_intelligence_agent.controller;

import com.abhi.localcv.cv_intelligence_agent.dto.AiTestRequest;
import com.abhi.localcv.cv_intelligence_agent.dto.AiTestResponse;
import com.abhi.localcv.cv_intelligence_agent.service.LocalAiService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiTestController {

    private final LocalAiService localAiService;

    public AiTestController(LocalAiService localAiService) {
        this.localAiService = localAiService;
    }

    @PostMapping("/test")
    public AiTestResponse testAi(
            @Valid @RequestBody AiTestRequest request) {

        String result =
                localAiService.generateResponse(request.prompt());

        return new AiTestResponse(result, "qwen3:8b");
    }
}

