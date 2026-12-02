package com.siddu.agent.Dto.Responsedto;

public record TokenResponse(
        String accessToken,
        String refreshToken
) {
}
