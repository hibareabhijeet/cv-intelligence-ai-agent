package com.abhi.localcv.cv_intelligence_agent.controller;

import com.abhi.localcv.cv_intelligence_agent.dto.JobDescriptionRequest;
import com.abhi.localcv.cv_intelligence_agent.model.JobDescription;
import com.abhi.localcv.cv_intelligence_agent.service.JobDescriptionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/job-descriptions")
public class JobDescriptionController {

    private final JobDescriptionService service;

    public JobDescriptionController(JobDescriptionService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<JobDescription> create(
            @Valid @RequestBody JobDescriptionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(request));
    }

    @GetMapping
    public List<JobDescription> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public JobDescription findById(@PathVariable String id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    public JobDescription update(
            @PathVariable String id,
            @Valid @RequestBody JobDescriptionRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
