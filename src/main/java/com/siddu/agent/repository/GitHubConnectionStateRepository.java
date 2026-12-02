package com.siddu.agent.repository;

import com.siddu.agent.entity.GitHubConnectionState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface GitHubConnectionStateRepository
        extends JpaRepository<GitHubConnectionState, UUID> {

    Optional<GitHubConnectionState> findByStateHash(String stateHash);
}