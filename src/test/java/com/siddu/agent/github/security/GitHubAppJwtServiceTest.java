package com.siddu.agent.github.security;


import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Base64;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class GitHubAppJwtServiceTest {

    @Autowired
    private GitHubAppJwtService githubAppJwtService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldGenerateGitHubAppJwt() throws Exception {

        String token = githubAppJwtService.generateAppJwt();

        assertNotNull(token);

        String[] parts = token.split("\\.");

        assertEquals(3, parts.length);

        String payload = new String(
                Base64.getUrlDecoder().decode(parts[1])
        );

        Map<String, Object> claims =
                objectMapper.readValue(payload, Map.class);

        assertNotNull(claims.get("iss"));
        assertNotNull(claims.get("iat"));
        assertNotNull(claims.get("exp"));
    }
}