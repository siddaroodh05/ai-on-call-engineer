package com.siddu.agent.Dto.Requestdto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record Login(
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
    String email,

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    String password)
{}

