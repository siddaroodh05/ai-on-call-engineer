package com.siddu.agent.Dto.Responsedto;

import java.util.UUID;

public record SelectRepositoryResponse(
        String message,
        UUID applicationId,
        Long repositoryId,
        String repositoryFullName,
        String defaultBranch
) {}