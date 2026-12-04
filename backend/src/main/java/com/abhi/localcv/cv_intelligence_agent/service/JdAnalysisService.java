package com.abhi.localcv.cv_intelligence_agent.service;

import com.abhi.localcv.cv_intelligence_agent.dto.JdAnalysisResponse;
import com.abhi.localcv.cv_intelligence_agent.model.JobDescription;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class JdAnalysisService {

    private final ChatClient chatClient;
    private final JobDescriptionService jobDescriptionService;

    public JdAnalysisService(
            ChatClient.Builder chatClientBuilder,
            JobDescriptionService jobDescriptionService) {

        this.chatClient = chatClientBuilder.build();
        this.jobDescriptionService = jobDescriptionService;
    }

    public JdAnalysisResponse analyze(String id) {

        JobDescription jd = jobDescriptionService.findById(id);

        String systemPrompt = """
                You are an expert technical recruitment analyst.

                Analyze the supplied job description and extract its requirements.

                Rules:
                1. Use only information explicitly stated or clearly implied
                   by the job description.
                2. Never invent technologies, skills, qualifications or experience.
                3. Separate required skills from preferred skills.
                4. Keep each list concise and avoid duplicates.
                5. Do not infer candidate skills or suitability.
                6. If a category has no information, return an empty list.
                7. Return structured data matching the requested response schema.
                """;

        String userPrompt = """
                Analyze this job description.

                Role: %s
                Company: %s

                JOB DESCRIPTION:
                %s
                """.formatted(
                jd.roleTitle(),
                jd.companyName(),
                jd.description()
        );

        return chatClient.prompt()
                .system(systemPrompt)
                .user(userPrompt)
                .call()
                .entity(JdAnalysisResponse.class);
    }
}
