package com.siddu.agent.source.persistence.entity;


import com.siddu.agent.applications.persistence.entity.MonitoredApplication;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "source_files",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_application_file_path",
                        columnNames = {"application_id", "file_path"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_source_file_application",
                        columnList = "application_id"
                )
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SourceFile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private MonitoredApplication application;

    @Column(name = "file_path", nullable = false, length = 1000)
    private String filePath;

    @Column(length = 50)
    private String language;

    @Column(name = "file_extension", length = 30)
    private String fileExtension;

    @Column(name = "file_size_bytes")
    private Long fileSizeBytes;

    @Column(name = "file_hash", length = 64)
    private String fileHash;

    @Column(name = "last_ingested_commit_sha", length = 64)
    private String lastIngestedCommitSha;

    @Column(name = "last_ingested_at")
    private LocalDateTime lastIngestedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
