package com.siddu.agent.Dto.Responsedto;

import tools.jackson.databind.JsonNode;

public record GithubConnectResponse(
        String email,
        String GithubAccount,
        String AccountType,
        JsonNode repositories,
        String message
) {
}
