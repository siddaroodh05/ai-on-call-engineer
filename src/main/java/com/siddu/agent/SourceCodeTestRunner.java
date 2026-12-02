//package com.siddu.agent.AgentService;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//
//@Component
//public class GitHubApiTestRunner implements CommandLineRunner {
//
//    private final GitHubApiService githubApiService;
//
//    public GitHubApiTestRunner(GitHubApiService githubApiService) {
//        this.githubApiService = githubApiService;
//    }
//
//    @Override
//    public void run(String... args) {
//        System.out.println(githubApiService.getAppDetails());
//    }
//}



//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//
//@Component
//public class GitHubApiTestRunner implements CommandLineRunner {
//
//    private final GitHubApiService githubApiService;
//
//    public GitHubApiTestRunner(GitHubApiService githubApiService) {
//        this.githubApiService = githubApiService;
//    }
//
//    @Override
//    public void run(String... args) {
//
//        Long installationId = 185707432L; // Replace with your DB installation ID
//
//        try {
//            JsonNode response =
//                    githubApiService.generateInstallationAccessToken(installationId);
//
//            boolean tokenGenerated = response.hasNonNull("token");
//
//            System.out.println("========== GitHub Token Test ==========");
//            System.out.println("Token generated: " + tokenGenerated);
//            System.out.println("Expires at: " + response.path("expires_at").asText());
//            System.out.println("Permissions: " + response.path("permissions"));
//            System.out.println("Repository selection: " +
//                    response.path("repository_selection").asText());
//            System.out.println("=======================================");
//
//        } catch (Exception exception) {
//            System.err.println("GitHub token generation failed: "
//                    + exception.getMessage());
//        }
//    }
//}
//
//package com.siddu.agent;
//
//import com.fasterxml.jackson.databind.JsonNode;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//
//@Component
//public class GitHubRepositoryTester implements CommandLineRunner {
//
//    private final GitHubApiService githubApiService;
//
//    public GitHubRepositoryTester(GitHubApiService githubApiService) {
//        this.githubApiService = githubApiService;
//    }
//
//    @Override
//    public void run(String... args) {
//
//        Long installationId = 185707432L; // Replace with your DB value
//
//        try {
//            JsonNode response =
//                    githubApiService.getInstallationRepositories(installationId);
//
//            System.out.println("========== GitHub Repositories ==========");
//
//            System.out.println("Total repositories: "
//                    + response.path("total_count").asInt());
//
//            JsonNode repositories = response.path("repositories");
//
//            for (JsonNode repository : repositories) {
//
//                System.out.println("-----------------------------------------");
//                System.out.println("Repository ID: "
//                        + repository.path("id").asLong());
//
//                System.out.println("Name: "
//                        + repository.path("name").asText());
//
//                System.out.println("Full Name: "
//                        + repository.path("full_name").asText());
//
//                System.out.println("Private: "
//                        + repository.path("private").asBoolean());
//
//                System.out.println("Default Branch: "
//                        + repository.path("default_branch").asText());
//            }
//
//            System.out.println("=========================================");
//
//        } catch (Exception exception) {
//            System.err.println("Failed to fetch repositories: "
//                    + exception.getMessage());
//        }
//    }
//}

//import lombok.RequiredArgsConstructor;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//
//import java.util.UUID;
//
//@Component
//@RequiredArgsConstructor
//public class SourceCodeTestRunner implements CommandLineRunner {
//
//    private final SourceCodeService sourceCodeService;
//
//    @Override
//    public void run(String... args) throws Exception {
//
//        UUID applicationId = UUID.fromString(
//                "bcf9a8bf-d1f2-4516-af7b-fa2ae9db413b"
//        );
//
//        String filePath = "test.java";
//
//        String sourceCode = sourceCodeService.readSourceFile(
//                applicationId,
//                filePath
//        );
//
//        System.out.println("===== RETRIEVED SOURCE CODE =====");
//        System.out.println(sourceCode);
//    }
//}
