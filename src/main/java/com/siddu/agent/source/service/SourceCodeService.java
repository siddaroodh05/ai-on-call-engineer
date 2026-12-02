package com.siddu.agent.source.service;

import com.siddu.agent.applications.persistence.entity.MonitoredApplication;
import com.siddu.agent.source.persistence.entity.SourceFile;
import com.siddu.agent.applications.persistence.repository.ApplicationRepository;
import com.siddu.agent.source.persistence.repository.SourceFileRepository;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class SourceCodeService {

    private final ApplicationRepository applicationRepository;
    private final SourceFileRepository sourceFileRepository;

    public SourceCodeService(ApplicationRepository applicationRepository, SourceFileRepository sourceFileRepository) {
        this.applicationRepository = applicationRepository;
        this.sourceFileRepository = sourceFileRepository;
    }


    public MonitoredApplication getMonitoredApplication(UUID applicationId) {

        return applicationRepository.findById(applicationId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Monitored application not found"
                        )
                );
    }


    public SourceFile getIndexedSourceFile(UUID applicationId, String filePath) {

        return sourceFileRepository
                .findByApplicationIdAndFilePath(applicationId, filePath)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Source file is not indexed for this application"
                        )
                );
    }



    private static final long MAX_FILE_SIZE = 1024 * 1024; // 1 MB

    public String readSourceFile(UUID applicationId, String filePath)
            throws IOException {

        MonitoredApplication application =
                getMonitoredApplication(applicationId);

        getIndexedSourceFile(applicationId, filePath);

        Path repositoryPath =
                Path.of(application.getLocalRepositoryPath()).toRealPath();

        Path sourcePath =
                repositoryPath.resolve(filePath).normalize();

        if (!sourcePath.startsWith(repositoryPath)) {
            throw new SecurityException("Invalid source file path");
        }

        sourcePath = sourcePath.toRealPath();

        if (!sourcePath.startsWith(repositoryPath)) {
            throw new SecurityException("Source file is outside repository");
        }

        if (!Files.isRegularFile(sourcePath)) {
            throw new IllegalArgumentException("Source file not found");
        }

        if (Files.size(sourcePath) > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Source file exceeds 1 MB limit");
        }

        return Files.readString(sourcePath);
    }


}
