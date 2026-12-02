package com.siddu.agent.applications.api.dto;

import java.util.UUID;

public record RepositorySyncResponse(
        String latestCommitSha,
        UUID applicationId,
        String message
) {
}
