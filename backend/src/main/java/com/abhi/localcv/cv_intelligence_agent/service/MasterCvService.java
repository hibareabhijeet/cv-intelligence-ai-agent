package com.abhi.localcv.cv_intelligence_agent.service;

import com.abhi.localcv.cv_intelligence_agent.dto.MasterCvApprovalRequest;
import com.abhi.localcv.cv_intelligence_agent.model.MasterCv;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.Set;

@Service
public class MasterCvService {

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "application/pdf",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );

    private final LocalFileStorageService storageService;

    public MasterCvService(LocalFileStorageService storageService) {
        this.storageService = storageService;
    }

    public MasterCv approve(MasterCvApprovalRequest request) {

        validate(request);

        Optional<MasterCv> existing =
                storageService.readMasterCv();

        Instant now = Instant.now();

        MasterCv masterCv = new MasterCv(
                existing.map(MasterCv::id)
                        .orElseGet(() -> UUID.randomUUID().toString()),
                request.fileName(),
                request.contentType(),
                request.extractedText(),
                request.extractedText().length(),
                existing.map(cv -> cv.version() + 1).orElse(1),
                existing.map(MasterCv::approvedAt).orElse(now),
                now
        );

        storageService.saveMasterCv(masterCv);

        return masterCv;
    }

    public MasterCv getMasterCv() {
        return storageService.readMasterCv()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No approved master CV found."
                ));
    }

    public MasterCv update(MasterCvApprovalRequest request) {
        if (storageService.readMasterCv().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No master CV exists to update."
            );
        }

        return approve(request);
    }

    public void delete() {
        if (storageService.readMasterCv().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "No master CV exists to delete."
            );
        }

        storageService.deleteMasterCv();
    }

    private void validate(MasterCvApprovalRequest request) {

        if (!ALLOWED_TYPES.contains(request.contentType())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only PDF and DOCX master CVs are supported."
            );
        }

        if (request.extractedText().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Master CV content cannot be empty."
            );
        }
    }
}

