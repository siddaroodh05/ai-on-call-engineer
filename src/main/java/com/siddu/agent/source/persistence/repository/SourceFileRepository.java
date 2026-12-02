package com.siddu.agent.source.persistence.repository;


import com.siddu.agent.source.persistence.entity.SourceFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SourceFileRepository
        extends JpaRepository<SourceFile, UUID> {

    List<SourceFile> findAllByApplicationId(UUID applicationId);

    Optional<SourceFile> findByApplicationIdAndFilePath(
            UUID applicationId,
            String filePath
    );

    boolean existsByApplicationIdAndFilePath(
            UUID applicationId,
            String filePath
    );


    void deleteAllByApplicationId(UUID applicationId);

    void deleteAllByApplicationIdAndFilePathNotIn(
            UUID applicationId,
            List<String> filePaths
    );
}
