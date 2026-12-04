package com.abhi.localcv.cv_intelligence_agent.controller;

import com.abhi.localcv.cv_intelligence_agent.dto.CvUploadResponse;
import com.abhi.localcv.cv_intelligence_agent.service.CvUploadService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/cv")
public class CvUploadController {

    private final CvUploadService cvUploadService;

    public CvUploadController(CvUploadService cvUploadService) {
        this.cvUploadService = cvUploadService;
    }

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public CvUploadResponse uploadCv(
            @RequestParam("file") MultipartFile file) {

        return cvUploadService.upload(file);
    }
}
