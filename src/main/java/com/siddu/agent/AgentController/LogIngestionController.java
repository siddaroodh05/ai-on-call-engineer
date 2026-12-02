package com.siddu.agent.AgentController;



import com.siddu.agent.AgentService.LogProcessingService;
import com.siddu.agent.AgentService.LogStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

@RestController
@RequestMapping("/ai-moniter")
@RequiredArgsConstructor
public class LogIngestionController {

    private final LogStorageService logStorageService;
    private final ObjectMapper objectMapper;
    private final LogProcessingService logProcessingService;

    @PostMapping("/logs")
    public ResponseEntity<String> receiveLog(@RequestBody JsonNode log)
            throws IOException {

        String jsonLog = objectMapper.writeValueAsString(log);
        logProcessingService.processLog(log);
        logStorageService.storeLog(jsonLog);

        return ResponseEntity.ok("Log received and stored successfully");
    }
}