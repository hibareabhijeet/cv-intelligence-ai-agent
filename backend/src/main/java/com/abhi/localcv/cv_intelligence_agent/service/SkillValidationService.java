package com.abhi.localcv.cv_intelligence_agent.service;

import com.abhi.localcv.cv_intelligence_agent.dto.SkillGapAiResponse;
import com.abhi.localcv.cv_intelligence_agent.dto.SkillGapQuestion;
import com.abhi.localcv.cv_intelligence_agent.dto.SkillValidationAnswer;
import com.abhi.localcv.cv_intelligence_agent.dto.SkillValidationSession;
import com.abhi.localcv.cv_intelligence_agent.model.JobDescription;
import com.abhi.localcv.cv_intelligence_agent.model.MasterCv;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.*;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
public class SkillValidationService {

    private final ChatClient chatClient;
    private final JobDescriptionService jdService;
    private final MasterCvService cvService;
    private final SkillValidationStorageService storage;

    public SkillValidationService(
            ChatClient.Builder builder,
            JobDescriptionService jdService,
            MasterCvService cvService,
            SkillValidationStorageService storage) {
        this.chatClient = builder.build();
        this.jdService = jdService;
        this.cvService = cvService;
        this.storage = storage;
    }

    public SkillValidationSession generateQuestions(String jdId) {
        JobDescription jd = jdService.findById(jdId);
        MasterCv cv = cvService.getMasterCv();

        if (cv == null || cv.extractedText() == null
                || cv.extractedText().isBlank()) {
            throw new ResponseStatusException(
                    NOT_FOUND, "Approve a Master CV before validation."
            );
        }

        if (cv.extractedText().length() + jd.description().length() > 24000) {
            throw new IllegalArgumentException(
                    "CV and JD are too long for this analysis."
            );
        }

        String systemPrompt = """
                You are an evidence-based technical recruitment analyst.

                Compare the job description requirements with the candidate's CV.

                Return questions ONLY for technical skills, tools, technologies,
                experience or qualifications that are missing or unclear in the CV.

                For every question:
                - requirement: a specific JD requirement.
                - category: TECHNICAL_SKILL, EXPERIENCE, RESPONSIBILITY,
                  CLOUD_ARCHITECTURE or QUALIFICATION.
                - cvStatus: PARTIAL or MISSING.
                - cvEvidence: exact quotation from the CV if relevant,
                  otherwise an empty string.
                - question: ask the candidate whether they have this experience.

                Rules:
                1. Never assume the candidate has a skill.
                2. Do not ask about requirements clearly supported by the CV.
                3. Do not duplicate questions.
                4. Ask concise, specific questions.
                5. Return an empty questions list if there are no gaps.
                6. Do not invent CV evidence.
                """;

        String userPrompt = """
                JOB DESCRIPTION:
                %s

                MASTER CV:
                %s
                """.formatted(jd.description(), cv.extractedText());

        SkillGapAiResponse response = chatClient.prompt()
                .system(systemPrompt)
                .user(userPrompt)
                .call()
                .entity(SkillGapAiResponse.class);

        if (response == null || response.questions() == null) {
            throw new IllegalStateException("AI returned an invalid response.");
        }

        List<SkillGapQuestion> questions = response.questions().stream()
                .filter(q -> q.requirement() != null && !q.requirement().isBlank())
                .filter(q -> q.question() != null && !q.question().isBlank())
                .filter(q -> Set.of("PARTIAL", "MISSING").contains(
                        q.cvStatus() == null ? "" : q.cvStatus().toUpperCase()))
                .map(q -> {
                    String evidence = q.cvEvidence() == null ? "" : q.cvEvidence();
                    if (!evidence.isBlank() && !cv.extractedText().contains(evidence)) {
                        evidence = "";
                    }
                    return new SkillGapQuestion(
                            q.requirement().trim(),
                            q.category() == null ? "OTHER" : q.category(),
                            q.cvStatus().toUpperCase(),
                            evidence,
                            q.question().trim()
                    );
                })
                .toList();

        SkillValidationSession session = new SkillValidationSession(
                jdId, questions, List.of(), Instant.now()
        );

        Map<String, SkillValidationSession> sessions = storage.findAll();
        sessions.put(jdId, session);
        storage.saveAll(sessions);

        return session;
    }

    public SkillValidationSession getSession(String jdId) {
        SkillValidationSession session = storage.findAll().get(jdId);

        if (session == null) {
            throw new ResponseStatusException(NOT_FOUND, "Validation session not found.");
        }

        return session;
    }

    public SkillValidationSession saveAnswers(
            String jdId, List<SkillValidationAnswer> answers) {

        SkillValidationSession existing = getSession(jdId);

        Set<String> allowedRequirements = new HashSet<>();
        existing.questions().forEach(q -> allowedRequirements.add(q.requirement()));

        Set<String> answeredRequirements = new HashSet<>();

        for (SkillValidationAnswer answer : answers) {
            if (!allowedRequirements.contains(answer.requirement())) {
                throw new IllegalArgumentException(
                        "Answer contains an unknown requirement: " + answer.requirement()
                );
            }

            if (!answeredRequirements.add(answer.requirement())) {
                throw new IllegalArgumentException(
                        "Duplicate answer for: " + answer.requirement()
                );
            }

            if (!Set.of("HAVE_EXPERIENCE", "LIMITED_EXPERIENCE", "NO_EXPERIENCE")
                    .contains(answer.experienceStatus())) {
                throw new IllegalArgumentException("Invalid experience status.");
            }

            if (answer.experienceStatus().equals("NO_EXPERIENCE")
                    && answer.experienceDetails() != null
                    && !answer.experienceDetails().isBlank()) {
                throw new IllegalArgumentException(
                        "Do not provide experience details for a skill you do not have."
                );
            }
        }

        SkillValidationSession updated = new SkillValidationSession(
                jdId, existing.questions(), List.copyOf(answers), Instant.now()
        );

        Map<String, SkillValidationSession> sessions = storage.findAll();
        sessions.put(jdId, updated);
        storage.saveAll(sessions);

        return updated;
    }
}
