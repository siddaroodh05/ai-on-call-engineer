package com.siddu.agent.Config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.file.Path;

@ConfigurationProperties(prefix = "github.app")
public record GitHubProperties(
        String id,
        String slug,
        Path privateKeyPath
) {
}