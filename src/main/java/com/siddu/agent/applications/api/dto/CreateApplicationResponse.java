package com.siddu.agent.applications.api.dto;

import com.siddu.agent.applications.persistence.entity.Environment;

import java.util.UUID;

public record CreateApplicationResponse(
        UUID applicationId,
        String name,
        String description,
        Environment environment
) {}