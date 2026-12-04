package com.abhi.localcv.cv_intelligence_agent.service;

import com.abhi.localcv.cv_intelligence_agent.model.JobDescription;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Service
public class JobDescriptionStorageService {

    private final ObjectMapper objectMapper;
    private final Path storageFile;

    public JobDescriptionStorageService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;

        Path directory = Path.of(
                System.getProperty("user.home"),
                "Library",
                "Application Support",
                "LocalCvIntelligenceAgent",
                "job-descriptions"
        );

        this.storageFile = directory.resolve("job-descriptions.json");
    }

    public List<JobDescription> findAll() {
        if (!Files.exists(storageFile)) {
            return new ArrayList<>();
        }

        try {
            return objectMapper.readValue(
                    storageFile.toFile(),
                    new TypeReference<List<JobDescription>>() {}
            );
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read job descriptions", e);
        }
    }

    public void saveAll(List<JobDescription> descriptions) {
        try {
            Files.createDirectories(storageFile.getParent());

            Path tempFile = storageFile.resolveSibling("job-descriptions.tmp");

            objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(tempFile.toFile(), descriptions);

            try {
                Files.move(
                        tempFile,
                        storageFile,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                        java.nio.file.StandardCopyOption.ATOMIC_MOVE
                );
            } catch (java.nio.file.AtomicMoveNotSupportedException e) {
                Files.move(
                        tempFile,
                        storageFile,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING
                );
            }

        } catch (IOException e) {
            throw new IllegalStateException("Unable to save job descriptions", e);
        }
    }
}
