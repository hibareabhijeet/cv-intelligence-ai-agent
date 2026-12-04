package com.abhi.localcv.cv_intelligence_agent.service;

import com.abhi.localcv.cv_intelligence_agent.dto.SkillValidationSession;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

@Service
public class SkillValidationStorageService {

    private final ObjectMapper mapper;
    private final Path file;

    public SkillValidationStorageService(ObjectMapper mapper) {
        this.mapper = mapper;
        Path directory = Path.of(
                System.getProperty("user.home"),
                "Library", "Application Support",
                "LocalCvIntelligenceAgent", "skill-validation"
        );
        this.file = directory.resolve("sessions.json");
    }

    public Map<String, SkillValidationSession> findAll() {
        if (!Files.exists(file)) return new HashMap<>();

        try {
            return mapper.readValue(
                    file.toFile(),
                    new TypeReference<Map<String, SkillValidationSession>>() {}
            );
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read validation sessions", e);
        }
    }

    public void saveAll(Map<String, SkillValidationSession> sessions) {
        try {
            Files.createDirectories(file.getParent());
            Path temp = file.resolveSibling("sessions.tmp");

            mapper.writerWithDefaultPrettyPrinter()
                    .writeValue(temp.toFile(), sessions);

            try {
                Files.move(temp, file,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                        java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException e) {
                Files.move(temp, file,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Unable to save validation sessions", e);
        }
    }
}
