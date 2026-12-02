package com.siddu.agent.github.service;


import com.siddu.agent.config.GitHubProperties;
import com.siddu.agent.github.security.GitHubAppJwtService;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

@Service
public class GitHubApiService {

    private final RestClient restClient;
    private final GitHubAppJwtService jwtService;
    private final GitHubProperties githubProperties;


    public GitHubApiService(
            GitHubAppJwtService jwtService,
            GitHubProperties githubProperties
    ) {
        this.jwtService = jwtService;
        this.githubProperties = githubProperties;

        this.restClient = RestClient.builder()
                .baseUrl("https://api.github.com")
                .defaultHeader(
                        HttpHeaders.ACCEPT,
                        "application/vnd.github+json"
                )
                .defaultHeader(
                        "X-GitHub-Api-Version",
                        "2022-11-28"
                )
                .build();
    }

    public String getAppDetails() {

        String jwt = jwtService.generateAppJwt();

        return restClient.get()
                .uri("/app")
                .header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + jwt
                )
                .retrieve()
                .body(String.class);
    }


    public JsonNode getInstallationDetails(Long installationId) {

        String jwt = jwtService.generateAppJwt();

        JsonNode installation = restClient.get()
                .uri("/app/installations/{installationId}", installationId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
                .retrieve()
                .body(JsonNode.class);

        if (installation == null) {
            throw new IllegalStateException(
                    "Unable to retrieve GitHub installation"
            );
        }

        // Verify installation ID
        if (installation.path("id").asLong(-1) != installationId) {
            throw new IllegalStateException("Installation ID mismatch");
        }

        // Verify that this installation belongs to our GitHub App
        if (!installation.path("app_id").asText()
                .equals(githubProperties.id())) {
            throw new IllegalStateException(
                    "Installation does not belong to our GitHub App"
            );
        }

        return installation;
    }

    public JsonNode generateInstallationAccessToken(Long installationId) {

        String jwt = jwtService.generateAppJwt();

        return restClient.post()
                .uri("/app/installations/{installationId}/access_tokens",
                        installationId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwt)
                .retrieve()
                .body(JsonNode.class);
    }


    public JsonNode getInstallationRepositories(Long installationId) {

        JsonNode tokenResponse =
                generateInstallationAccessToken(installationId);

        String accessToken = tokenResponse.path("token").asText();

        if (accessToken.isBlank()) {
            throw new IllegalStateException(
                    "Failed to generate GitHub installation access token"
            );
        }

        return restClient.get()
                .uri("/installation/repositories")
                .header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + accessToken
                )
                .retrieve()
                .body(JsonNode.class);
    }

    public JsonNode getRepositoryDetails(
            Long installationId,
            String owner,
            String repositoryName
    ) {

        // Generate installation access token
        JsonNode tokenResponse =
                generateInstallationAccessToken(installationId);

        String accessToken = tokenResponse.path("token").asText();

        if (accessToken.isBlank()) {
            throw new IllegalStateException(
                    "Failed to generate GitHub installation access token"
            );
        }

        // Fetch repository details from GitHub
        return restClient.get()
                .uri("/repos/{owner}/{repo}", owner, repositoryName)
                .header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + accessToken
                )
                .retrieve()
                .body(JsonNode.class);
    }

    public String getInstallationAccessToken(Long installationId) {

        JsonNode response = generateInstallationAccessToken(installationId);

        return response.get("token").asText();
    }

}