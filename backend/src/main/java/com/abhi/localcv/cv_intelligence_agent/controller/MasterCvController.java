package com.abhi.localcv.cv_intelligence_agent.controller;

import com.abhi.localcv.cv_intelligence_agent.dto.MasterCvApprovalRequest;
import com.abhi.localcv.cv_intelligence_agent.model.MasterCv;
import com.abhi.localcv.cv_intelligence_agent.service.MasterCvService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/cv/master")
public class MasterCvController {

    private final MasterCvService masterCvService;

    public MasterCvController(MasterCvService masterCvService) {
        this.masterCvService = masterCvService;
    }

    @PostMapping("/approve")
    @ResponseStatus(HttpStatus.CREATED)
    public MasterCv approve(
            @Valid @RequestBody MasterCvApprovalRequest request) {

        return masterCvService.approve(request);
    }

    @GetMapping
    public MasterCv getMasterCv() {
        return masterCvService.getMasterCv();
    }

    @PutMapping
    public MasterCv update(
            @Valid @RequestBody MasterCvApprovalRequest request) {

        return masterCvService.update(request);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete() {
        masterCvService.delete();
    }
}
