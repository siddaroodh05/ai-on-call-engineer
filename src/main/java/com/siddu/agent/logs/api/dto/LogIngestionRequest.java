package com.siddu.agent.logs.api.dto;

import tools.jackson.databind.JsonNode;

public record LogIngestionRequest(
        JsonNode log
) {}