package com.siddu.agent.Dto.Responsedto;


public record AuthResponse (
    DeveloperResponse developerResponse,
    String accesstoken,
    String refreshtoken
)
{ }
