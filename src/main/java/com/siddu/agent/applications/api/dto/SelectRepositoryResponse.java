package com.siddu.agent.applications.api.dto;

import java.util.UUID;

public record SelectRepositoryResponse(
        String message,
        UUID applicationId,
        Long repositoryId,
        String repositoryFullName,
        String defaultBranch
) {}