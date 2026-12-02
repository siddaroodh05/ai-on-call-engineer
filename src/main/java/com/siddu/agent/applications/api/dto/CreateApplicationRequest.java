package com.siddu.agent.applications.api.dto;

import com.siddu.agent.applications.persistence.entity.Environment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateApplicationRequest(

        @NotBlank
        String name,

        String description,

        @NotNull
        Environment environment

) {}