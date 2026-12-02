package com.siddu.agent.github.api.dto;

import tools.jackson.databind.JsonNode;

public record GithubConnectResponse(
        String email,
        String GithubAccount,
        String AccountType,
        JsonNode repositories,
        String message
) {
}
