package com.siddu.agent.Dto.Requestdto;

import tools.jackson.databind.JsonNode;

public record LogIngestionRequest(
        JsonNode log
) {}