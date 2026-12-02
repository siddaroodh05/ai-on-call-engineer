package com.siddu.agent.github.persistence.repository;

import com.siddu.agent.github.persistence.entity.GitHubInstallation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface GitHubInstallationRepository extends JpaRepository<GitHubInstallation, UUID> {
    Optional<GitHubInstallation> findByInstallationId(Long installationId);
}
