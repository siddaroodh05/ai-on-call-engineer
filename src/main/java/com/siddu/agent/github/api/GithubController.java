package com.siddu.agent.github.api;

import com.siddu.agent.github.service.GitHubApiService;
import com.siddu.agent.github.service.GitHubInstallationService;
import com.siddu.agent.github.service.GitHubStateService;
import com.siddu.agent.config.GitHubProperties;
import com.siddu.agent.github.api.dto.GithubConnectResponse;
import com.siddu.agent.auth.persistence.entity.Developer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/ai-moniter/github")
public class GithubController {

    private final GitHubStateService stateService;
    private final GitHubProperties githubProperties;
    private final GitHubApiService gitHubApiService;
    private final GitHubInstallationService  gitHubInstallationService;
    @Autowired
    public GithubController(GitHubStateService stateService, GitHubProperties githubProperties,
                            GitHubApiService gitHubApiService, GitHubInstallationService gitHubInstallationService) {
        this.stateService = stateService;
        this.githubProperties = githubProperties;
        this.gitHubApiService = gitHubApiService;
        this.gitHubInstallationService = gitHubInstallationService;
    }


    @GetMapping("/connect")
    public ResponseEntity<Void> connectGitHub(
            Authentication authentication
    ) {

        // Extract authenticated developer ID
        UUID developerId = UUID.fromString(
                authentication.getName()
        );

        // Generate secure GitHub state
        String state = stateService.generateState(developerId);

        // Construct GitHub App installation URL
        String installationUrl =
                "https://github.com/apps/"
                        + githubProperties.slug()
                        + "/installations/new?state="
                        + state;

        // Redirect browser to GitHub
        return ResponseEntity
                .status(HttpStatus.FOUND)
                .location(URI.create(installationUrl))
                .build();
    }



    @GetMapping("/callback")
    public ResponseEntity<GithubConnectResponse> githubCallback(
            @RequestParam("installation_id") Long installationId,
            @RequestParam("setup_action") String setupAction,
            @RequestParam("state") String state
    ) {

        // 1. Validate state and identify developer
        Developer developer = stateService.validateAndConsumeState(state);

        // 2. Verify installation with GitHub
        JsonNode installation =
                gitHubApiService.getInstallationDetails(installationId);

        // 3. Extract GitHub account information
        String accountLogin = installation
                .path("account")
                .path("login")
                .asText();

        String accountType = installation
                .path("account")
                .path("type")
                .asText();

        gitHubInstallationService.saveInstallation(
                developer,
                installationId,
                accountLogin,
                accountType
        );
        JsonNode repositoryResponse =
                gitHubApiService.getInstallationRepositories(installationId);

        JsonNode repositories = repositoryResponse.path("repositories");

        return ResponseEntity.ok(new GithubConnectResponse(developer.getEmail()
        ,accountLogin,accountType,repositories,"GitHub installation verified successfully."));

    }

    @GetMapping("/installations/{installationId}/repositories")
    public ResponseEntity<JsonNode> getInstallationRepositories(
            @PathVariable Long installationId,
            Authentication authentication

    ) {

        JsonNode repositories =
                gitHubApiService.getInstallationRepositories(
                        installationId
                );

        return ResponseEntity.ok(repositories);
    }

}
