package com.siddu.agent.auth.api.dto;

public record TokenResponse(
        String accessToken,
        String refreshToken
) {
}
