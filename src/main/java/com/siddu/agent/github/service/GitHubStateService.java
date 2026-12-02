package com.siddu.agent.github.service;


import com.siddu.agent.auth.persistence.entity.Developer;
import com.siddu.agent.github.persistence.entity.GitHubConnectionState;
import com.siddu.agent.common.exception.InstallationFoundExeption;
import com.siddu.agent.auth.persistence.repository.DeveloperRepository;
import com.siddu.agent.github.persistence.repository.GitHubConnectionStateRepository;
import com.siddu.agent.auth.security.TokenHashService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;

@Service
public class GitHubStateService {

    private final GitHubConnectionStateRepository stateRepository;
    private final DeveloperRepository developerRepository;
    private final TokenHashService tokenHashService;

    private final SecureRandom secureRandom = new SecureRandom();

    public GitHubStateService(
            GitHubConnectionStateRepository stateRepository,
            DeveloperRepository developerRepository,
            TokenHashService tokenHashService
    ) {
        this.stateRepository = stateRepository;
        this.developerRepository = developerRepository;
        this.tokenHashService = tokenHashService;
    }

    @Transactional
    public String generateState(UUID developerId) {

        // Generate 32 cryptographically secure random bytes
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        // Convert random bytes into URL-safe string
        String rawState = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        // Hash the raw state before storing it
        String stateHash = tokenHashService.hashToken(rawState);

        // Find the developer initiating GitHub connection
        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Developer not found")
                );

        // Create state record
        GitHubConnectionState connectionState =
                GitHubConnectionState.builder()
                        .stateHash(stateHash)
                        .developer(developer)
                        .expiresAt(LocalDateTime.now().plusMinutes(10))
                        .build();

        stateRepository.save(connectionState);

        // Return raw state for GitHub redirect
        return rawState;
    }


    @Transactional
    public Developer validateAndConsumeState(String rawState) {

        // 1. Hash the state received from GitHub
        String stateHash = tokenHashService.hashToken(rawState);

        // 2. Find the matching state record
        GitHubConnectionState connectionState =
                stateRepository.findByStateHash(stateHash)
                        .orElseThrow(() ->
                                new IllegalArgumentException("Invalid GitHub state"));

        // 3. Check whether state was already consumed
        if (connectionState.getConsumedAt() != null) {
            throw new InstallationFoundExeption("GitHub state already used");
        }

        // 4. Check expiration
        if (!connectionState.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("GitHub state expired");
        }

        // 5. Mark state as consumed
        connectionState.setConsumedAt(LocalDateTime.now());

        // 6. Return the developer who initiated the connection
        return connectionState.getDeveloper();
    }

}