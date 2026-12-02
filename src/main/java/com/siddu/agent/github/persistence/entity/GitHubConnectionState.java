package com.siddu.agent.github.persistence.entity;


import com.siddu.agent.auth.persistence.entity.Developer;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "github_connection_states",
        indexes = {
                @Index(
                        name = "idx_github_state_hash",
                        columnList = "state_hash",
                        unique = true
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GitHubConnectionState {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "state_hash", nullable = false, unique = true, length = 44)
    private String stateHash;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "developer_id",
            nullable = false
    )
    private Developer developer;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "consumed_at")
    private LocalDateTime consumedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
