package com.siddu.agent.auth.api.dto;


public record AuthResponse (
    DeveloperResponse developerResponse,
    String accesstoken,
    String refreshtoken
)
{ }
