package com.siddu.agent.applications.service;

import com.siddu.agent.config.StorageProperties;
import com.siddu.agent.github.service.GitHubApiService;
import com.siddu.agent.github.service.GitRepositoryService;
import com.siddu.agent.source.api.dto.ScannedFileResponse;
import com.siddu.agent.auth.persistence.entity.Developer;
import com.siddu.agent.github.persistence.entity.GitHubInstallation;
import com.siddu.agent.applications.persistence.entity.MonitoredApplication;
import com.siddu.agent.source.persistence.entity.SourceFile;
import com.siddu.agent.applications.persistence.entity.Environment;
import com.siddu.agent.applications.persistence.repository.ApplicationRepository;
import com.siddu.agent.auth.persistence.repository.DeveloperRepository;
import com.siddu.agent.github.persistence.repository.GitHubInstallationRepository;
import com.siddu.agent.source.persistence.repository.SourceFileRepository;
import com.siddu.agent.source.service.SourceFileScannerService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final DeveloperRepository developerRepository;
    private final GitHubInstallationRepository githubInstallationRepository;
    private final GitHubApiService gitHubApiService;
    private final GitRepositoryService gitRepositoryService;
    private final StorageProperties storageProperties;
    private final SourceFileScannerService sourceFileScannerService;
    private final SourceFileRepository sourceFileRepository;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            DeveloperRepository developerRepository,
            GitHubInstallationRepository githubInstallationRepository,
            GitHubApiService gitHubApiService,
            GitRepositoryService gitRepositoryService,
            StorageProperties storageProperties,
            SourceFileScannerService sourceFileScannerService,
            SourceFileRepository sourceFileRepository
    ) {
        this.applicationRepository = applicationRepository;
        this.developerRepository = developerRepository;
        this.githubInstallationRepository = githubInstallationRepository;
        this.gitHubApiService = gitHubApiService;
        this.gitRepositoryService = gitRepositoryService;
        this.storageProperties = storageProperties;
        this.sourceFileScannerService = sourceFileScannerService;
        this.sourceFileRepository = sourceFileRepository;
    }

    @Transactional
    public MonitoredApplication createApplication(
            UUID developerId,
            String name,
            String description,
            Environment environment
    ) {

        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Developer not found"));

        MonitoredApplication application = MonitoredApplication.builder()
                .developer(developer)
                .name(name)
                .description(description)
                .environment(environment)
                .build();

        return applicationRepository.save(application);
    }

    public List<MonitoredApplication> getDeveloperApplications(UUID developerId) {
        return applicationRepository.findAllByDeveloperId(developerId);
    }


    @Transactional
    public MonitoredApplication selectRepository(
            UUID developerId,
            UUID applicationId,
            Long installationId,
            Long githubRepositoryId,
            String repositoryFullName,
            String defaultBranch
    ) throws Exception {

        MonitoredApplication application = applicationRepository
                .findByIdAndDeveloperId(applicationId, developerId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Application not found"));

        GitHubInstallation installation = githubInstallationRepository
                .findByInstallationId(installationId)
                .orElseThrow(() ->
                        new EntityNotFoundException("GitHub installation not found"));

        if (!installation.getDeveloper().getId().equals(developerId)) {
            throw new IllegalStateException(
                    "GitHub installation does not belong to this developer"
            );
        }

        // Split owner/repository name
        String[] repositoryParts = repositoryFullName.split("/", 2);

        if (repositoryParts.length != 2 ||
                repositoryParts[0].isBlank() ||
                repositoryParts[1].isBlank()) {
            throw new IllegalArgumentException("Invalid repository full name");
        }

        // Verify repository directly with GitHub
        JsonNode repository = gitHubApiService.getRepositoryDetails(
                installationId,
                repositoryParts[0],
                repositoryParts[1]
        );

        if (repository == null ||
                repository.path("id").asLong(-1) != githubRepositoryId ||
                !repository.path("full_name").asText().equalsIgnoreCase(repositoryFullName) ||
                !repository.path("default_branch").asText().equals(defaultBranch)) {

            throw new IllegalArgumentException(
                    "Repository details do not match GitHub"
            );
        }

        // Generate a fresh GitHub installation access token
        String accessToken = gitHubApiService
                .getInstallationAccessToken(installationId);

        // Clone repository into backend storage
        String commitSha = gitRepositoryService.cloneRepository(
                applicationId,
                repositoryFullName,
                accessToken
        );

        // Store GitHub repository information
        application.setGithubInstallation(installation);
        application.setGithubRepositoryId(githubRepositoryId);
        application.setRepositoryFullName(repositoryFullName);
        application.setDefaultBranch(defaultBranch);

        // Store local repository path
        Path repositoryPath = storageProperties.repositoriesPath()
                .resolve(applicationId.toString())
                .toAbsolutePath();

        application.setLocalRepositoryPath(repositoryPath.toString());

        // Store cloned commit SHA
        application.setLatestCommitSha(commitSha);

        return applicationRepository.save(application);
    }


    @Transactional
    public String syncApplicationRepository(
            UUID developerId,
            UUID applicationId
    ) throws Exception {

        MonitoredApplication application = applicationRepository
                .findByIdAndDeveloperId(applicationId, developerId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Application not found"));

        if (application.getGithubInstallation() == null ||
                application.getRepositoryFullName() == null ||
                application.getLocalRepositoryPath() == null) {
            throw new IllegalStateException(
                    "GitHub repository is not configured for this application"
            );
        }

        Long installationId = application.getGithubInstallation()
                .getInstallationId();

        String accessToken = gitHubApiService
                .getInstallationAccessToken(installationId);

        String latestCommitSha = gitRepositoryService.syncRepository(
                Path.of(application.getLocalRepositoryPath()),
                application.getDefaultBranch(),
                accessToken
        );

        application.setLatestCommitSha(latestCommitSha);

        applicationRepository.save(application);

        return latestCommitSha;
    }





    @Transactional
    public List<ScannedFileResponse> scanApplicationFiles(
            UUID developerId,
            UUID applicationId
    ) throws IOException {

        MonitoredApplication application = applicationRepository
                .findByIdAndDeveloperId(applicationId, developerId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Application not found")
                );

        if (application.getLocalRepositoryPath() == null) {
            throw new IllegalStateException(
                    "No GitHub repository is linked to this application"
            );
        }

        Path repositoryPath = Path.of(
                application.getLocalRepositoryPath()
        );

        List<ScannedFileResponse> scannedFiles =
                sourceFileScannerService.scanRepository(repositoryPath);

        List<String> currentFilePaths = scannedFiles.stream()
                .map(ScannedFileResponse::relativePath)
                .toList();

        // Remove records for files that no longer exist.
        if (currentFilePaths.isEmpty()) {
            sourceFileRepository.deleteAllByApplicationId(applicationId);
            return scannedFiles;
        }

        sourceFileRepository.deleteAllByApplicationIdAndFilePathNotIn(
                applicationId,
                currentFilePaths
        );

        // Insert new records or update existing records.
        for (ScannedFileResponse scannedFile : scannedFiles) {

            SourceFile sourceFile = sourceFileRepository
                    .findByApplicationIdAndFilePath(
                            applicationId,
                            scannedFile.relativePath()
                    )
                    .orElseGet(() -> SourceFile.builder()
                            .application(application)
                            .filePath(scannedFile.relativePath())
                            .build()
                    );

            sourceFile.setLanguage(getLanguage(scannedFile.extension()));
            sourceFile.setFileExtension(scannedFile.extension());

            sourceFileRepository.save(sourceFile);
        }

        return scannedFiles;
    }

    private String getLanguage(String extension) {

        return switch (extension.toLowerCase()) {
            case "java" -> "Java";
            case "py" -> "Python";
            case "js", "jsx", "mjs", "cjs" -> "JavaScript";
            case "md" -> "Documentation";
            case "xml", "json", "toml", "txt", "yml", "yaml" ->
                    "Configuration";
            default -> "Other";
        };
    }




}