package com.abhi.localcv.cv_intelligence_agent.service;

import com.abhi.localcv.cv_intelligence_agent.dto.JobDescriptionRequest;
import com.abhi.localcv.cv_intelligence_agent.model.JobDescription;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class JobDescriptionService {

    private final JobDescriptionStorageService storage;

    public JobDescriptionService(JobDescriptionStorageService storage) {
        this.storage = storage;
    }

    public JobDescription create(JobDescriptionRequest request) {
        Instant now = Instant.now();

        JobDescription jd = new JobDescription(
                UUID.randomUUID().toString(),
                request.roleTitle().trim(),
                request.companyName().trim(),
                request.description().trim(),
                now,
                now
        );

        List<JobDescription> descriptions = storage.findAll();
        descriptions.add(jd);
        storage.saveAll(descriptions);

        return jd;
    }

    public List<JobDescription> findAll() {
        return storage.findAll();
    }

    public JobDescription findById(String id) {
        return storage.findAll().stream()
                .filter(jd -> jd.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        NOT_FOUND, "Job description not found"
                ));
    }

    public JobDescription update(String id, JobDescriptionRequest request) {
        List<JobDescription> descriptions = storage.findAll();

        for (int i = 0; i < descriptions.size(); i++) {
            JobDescription existing = descriptions.get(i);

            if (existing.id().equals(id)) {
                JobDescription updated = new JobDescription(
                        existing.id(),
                        request.roleTitle().trim(),
                        request.companyName().trim(),
                        request.description().trim(),
                        existing.createdAt(),
                        Instant.now()
                );

                descriptions.set(i, updated);
                storage.saveAll(descriptions);

                return updated;
            }
        }

        throw new ResponseStatusException(NOT_FOUND, "Job description not found");
    }

    public void delete(String id) {
        List<JobDescription> descriptions = storage.findAll();

        boolean removed = descriptions.removeIf(jd -> jd.id().equals(id));

        if (!removed) {
            throw new ResponseStatusException(NOT_FOUND, "Job description not found");
        }

        storage.saveAll(descriptions);
    }
}
