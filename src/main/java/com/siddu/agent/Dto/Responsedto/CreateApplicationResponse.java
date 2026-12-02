package com.siddu.agent.Dto.Responsedto;

import com.siddu.agent.enums.Environment;

import java.util.UUID;

public record CreateApplicationResponse(
        UUID applicationId,
        String name,
        String description,
        Environment environment
) {}