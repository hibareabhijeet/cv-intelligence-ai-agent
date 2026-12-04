package com.abhi.localcv.cv_intelligence_agent.service;


import com.abhi.localcv.cv_intelligence_agent.dto.CvUploadResponse;
import com.abhi.localcv.cv_intelligence_agent.ingestion.DocumentExtractionService;
import org.apache.tika.Tika;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Locale;
import java.util.Set;

@Service
public class CvUploadService {

    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "application/pdf",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
    );

    private final DocumentExtractionService extractionService;

    public CvUploadService(
            DocumentExtractionService extractionService) {
        this.extractionService = extractionService;
    }

    public CvUploadResponse upload(MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Please select a CV file."
            );
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Maximum file size is 5 MB."
            );
        }

        String fileName = file.getOriginalFilename();

        if (fileName == null || fileName.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid file name."
            );
        }

        String lowerName = fileName.toLowerCase(Locale.ROOT);

        boolean validExtension =
                lowerName.endsWith(".pdf") ||
                        lowerName.endsWith(".docx");

        if (!validExtension) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only PDF and DOCX files are supported."
            );
        }

        try {
            byte[] content = file.getBytes();

            String detectedType = new Tika().detect(content);

            if (!ALLOWED_TYPES.contains(detectedType)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "The file content does not match a supported PDF or DOCX document."
                );
            }

            String extractedText =
                    extractionService.extractText(content);

            return new CvUploadResponse(
                    fileName,
                    detectedType,
                    extractedText,
                    extractedText.length()
            );

        } catch (IOException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unable to read the uploaded file.",
                    exception
            );
        }
    }
}

