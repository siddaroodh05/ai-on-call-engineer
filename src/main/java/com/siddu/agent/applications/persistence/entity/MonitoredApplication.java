package com.siddu.agent.applications.persistence.entity;


import com.siddu.agent.applications.persistence.entity.Environment;
import com.siddu.agent.auth.persistence.entity.Developer;
import com.siddu.agent.github.persistence.entity.GitHubInstallation;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "applications")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitoredApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "developer_id", nullable = false)
    private Developer developer;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "repository_url", length = 500)
    private String repositoryUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Environment environment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "github_installation_id")
    private GitHubInstallation githubInstallation;

    @Column(name = "github_repository_id")
    private Long githubRepositoryId;

    @Column(name = "repository_full_name", length = 300)
    private String repositoryFullName;

    @Column(name = "default_branch", length = 150)
    private String defaultBranch;

    @Column(name = "local_repository_path", length = 1000)
    private String localRepositoryPath;

    @Column(name = "latest_commit_sha", length = 64)
    private String latestCommitSha;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}