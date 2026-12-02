package com.siddu.agent.github.persistence.repository;

import com.siddu.agent.github.persistence.entity.GitHubConnectionState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface GitHubConnectionStateRepository
        extends JpaRepository<GitHubConnectionState, UUID> {

    Optional<GitHubConnectionState> findByStateHash(String stateHash);
}