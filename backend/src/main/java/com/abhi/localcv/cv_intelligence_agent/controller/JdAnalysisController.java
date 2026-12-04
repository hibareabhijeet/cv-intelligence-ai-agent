package com.abhi.localcv.cv_intelligence_agent.controller;

import com.abhi.localcv.cv_intelligence_agent.dto.JdAnalysisResponse;
import com.abhi.localcv.cv_intelligence_agent.service.JdAnalysisService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/job-descriptions")
public class JdAnalysisController {

    private final JdAnalysisService analysisService;

    public JdAnalysisController(JdAnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @PostMapping("/{id}/analyze")
    public JdAnalysisResponse analyze(@PathVariable String id) {
        return analysisService.analyze(id);
    }
}
