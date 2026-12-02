package com.siddu.agent.Dto.Responsedto;

import java.util.UUID;

public record RepositorySyncResponse(
        String latestCommitSha,
        UUID applicationId,
        String message
) {
}
