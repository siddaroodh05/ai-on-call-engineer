package com.siddu.agent.applications.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record SelectRepositoryRequest(

        @NotNull
        @Positive
        Long installationId,

        @NotNull
        @Positive
        Long githubRepositoryId,

        @NotBlank
        String repositoryFullName,

        @NotBlank
        String defaultBranch

) {}