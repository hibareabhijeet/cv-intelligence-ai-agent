package com.abhi.localcv.cv_intelligence_agent.service;

import com.abhi.localcv.cv_intelligence_agent.model.MasterCv;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;

@Service
public class LocalFileStorageService {

    private final ObjectMapper objectMapper;

    private final Path storageDirectory = Path.of(
            System.getProperty("user.home"),
            "Library",
            "Application Support",
            "LocalCvIntelligenceAgent",
            "master-cv"
    );

    private final Path masterCvFile =
            storageDirectory.resolve("master-cv.json");

    public LocalFileStorageService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public Optional<MasterCv> readMasterCv() {
        try {
            if (!Files.exists(masterCvFile)) {
                return Optional.empty();
            }

            return Optional.of(
                    objectMapper.readValue(
                            masterCvFile.toFile(),
                            MasterCv.class
                    )
            );

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Unable to read the saved master CV.", exception
            );
        }
    }

    public void saveMasterCv(MasterCv masterCv) {
        Path temporaryFile = null;

        try {
            Files.createDirectories(storageDirectory);

            temporaryFile = Files.createTempFile(
                    storageDirectory,
                    "master-cv-",
                    ".tmp"
            );

            objectMapper.writeValue(
                    temporaryFile.toFile(),
                    masterCv
            );

            try {
                Files.move(
                        temporaryFile,
                        masterCvFile,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(
                        temporaryFile,
                        masterCvFile,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Unable to save the master CV.", exception
            );
        } finally {
            if (temporaryFile != null) {
                try {
                    Files.deleteIfExists(temporaryFile);
                } catch (IOException ignored) {
                    // Temporary file cleanup is best effort.
                }
            }
        }
    }

    public void deleteMasterCv() {
        try {
            Files.deleteIfExists(masterCvFile);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Unable to delete the master CV.", exception
            );
        }
    }
}
