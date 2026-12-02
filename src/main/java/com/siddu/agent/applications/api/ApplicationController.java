package com.siddu.agent.applications.api;
import com.siddu.agent.applications.service.ApplicationService;
import com.siddu.agent.applications.api.dto.CreateApplicationRequest;
import com.siddu.agent.applications.api.dto.SelectRepositoryRequest;
import com.siddu.agent.applications.api.dto.CreateApplicationResponse;
import com.siddu.agent.applications.api.dto.RepositorySyncResponse;
import com.siddu.agent.source.api.dto.ScannedFileResponse;
import com.siddu.agent.applications.api.dto.SelectRepositoryResponse;
import com.siddu.agent.applications.persistence.entity.MonitoredApplication;
import jakarta.validation.Valid;
import org.jspecify.annotations.NonNull;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/ai-moniter/applications")
public class ApplicationController {

    private final ApplicationService applicationService;


    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
   }

    @PostMapping("/{applicationId}/github/repository")
    public ResponseEntity<SelectRepositoryResponse> selectRepository(
            @PathVariable UUID applicationId,
            @Valid @RequestBody @NonNull SelectRepositoryRequest request,
            Authentication authentication
    ) throws Exception {

        UUID developerId = UUID.fromString(authentication.getName());

        MonitoredApplication application =
                applicationService.selectRepository(
                        developerId,
                        applicationId,
                        request.installationId(),
                        request.githubRepositoryId(),
                        request.repositoryFullName(),
                        request.defaultBranch()
                );

        return ResponseEntity.ok(
                new SelectRepositoryResponse(
                        "GitHub repository linked successfully",
                        application.getId(),
                        application.getGithubRepositoryId(),
                        application.getRepositoryFullName(),
                        application.getDefaultBranch()
                )
        );
    }

    @PostMapping()
    public ResponseEntity<CreateApplicationResponse> createApplication(
            @RequestBody CreateApplicationRequest request,
            Authentication authentication
    ) {

        UUID developerId = UUID.fromString(authentication.getName());

        MonitoredApplication application =
                applicationService.createApplication(
                        developerId,
                        request.name(),
                        request.description(),
                        request.environment()
                );

        return ResponseEntity.ok(
                new CreateApplicationResponse(
                        application.getId(),
                        application.getName(),
                        application.getDescription(),
                        application.getEnvironment()
                )
        );
    }

    @PostMapping("/{applicationId}/sync")
    public ResponseEntity<RepositorySyncResponse> syncRepository(
            @PathVariable UUID applicationId,
            Authentication authentication
    ) throws Exception {

        UUID developerId = UUID.fromString(authentication.getName());

        String latestCommitSha = applicationService.syncApplicationRepository(
                developerId,
                applicationId
        );

        return ResponseEntity.ok(new RepositorySyncResponse(
                latestCommitSha,
                applicationId,
                "Repository synchronized successfully"
        ));

    }


    @PostMapping("/{applicationId}/scan")
    public List<ScannedFileResponse> scanApplicationFiles(
            @PathVariable UUID applicationId,
            Authentication authentication
    ) throws IOException {

        UUID developerId = UUID.fromString(authentication.getName());

        return applicationService.scanApplicationFiles(
                developerId,
                applicationId
        );
    }



}