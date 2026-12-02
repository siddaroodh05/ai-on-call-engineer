package com.siddu.agent.logs.service;

import com.siddu.agent.investigation.service.AIInvestigationService;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;

import java.util.UUID;

@Service
public class LogProcessingService {

    private final AIInvestigationService AIInvestigationService;

    public LogProcessingService(AIInvestigationService AIInvestigationService) {
        this.AIInvestigationService = AIInvestigationService;
    }



    private boolean shouldInvestigate(JsonNode log) {

        String level = log.path("level").asText("");

        return level.equalsIgnoreCase("ERROR")
                || level.equalsIgnoreCase("FATAL");
    }


    public void processLog(JsonNode log) {

        if (!shouldInvestigate(log)) {
            return;
        }

        AIInvestigationService.investigate(UUID.fromString(log.path("applicationId").asString()),log);

        System.out.println("Investigation triggered!");
        System.out.println("Level: " + log.path("level").asText());
        System.out.println("Message: " + log.path("message").asText());
    }



}
