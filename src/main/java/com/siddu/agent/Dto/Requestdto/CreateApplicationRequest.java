package com.siddu.agent.Dto.Requestdto;

import com.siddu.agent.enums.Environment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateApplicationRequest(

        @NotBlank
        String name,

        String description,

        @NotNull
        Environment environment

) {}