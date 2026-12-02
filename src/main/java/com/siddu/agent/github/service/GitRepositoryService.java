package com.siddu.agent.github.service;


import com.siddu.agent.config.StorageProperties;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class GitRepositoryService {

    private final StorageProperties storageProperties;

    public GitRepositoryService(StorageProperties storageProperties) {
        this.storageProperties = storageProperties;
    }

    public String cloneRepository(
            UUID applicationId,
            String repositoryFullName,
            String accessToken
    ) throws Exception {

        Path repositoryPath = storageProperties.repositoriesPath()
                .resolve(applicationId.toString());

        Files.createDirectories(repositoryPath.getParent());

        String repositoryUrl =
                "https://github.com/" + repositoryFullName + ".git";

        Git git = Git.cloneRepository()
                .setURI(repositoryUrl)
                .setDirectory(repositoryPath.toFile())
                .setCredentialsProvider(
                        new UsernamePasswordCredentialsProvider(
                                "x-access-token",
                                accessToken
                        )
                )
                .call();

        try {
            return git.getRepository()
                    .resolve("HEAD")
                    .getName();
        } finally {
            git.close();
        }
    }

    public String syncRepository(
            Path repositoryPath,
            String branch,
            String accessToken
    ) throws Exception {

        try (Git git = Git.open(repositoryPath.toFile())) {

            // Fetch latest changes from GitHub
            git.fetch()
                    .setCredentialsProvider(
                            new UsernamePasswordCredentialsProvider(
                                    "x-access-token",
                                    accessToken
                            )
                    )
                    .call();

            // Checkout the latest remote branch
            git.checkout()
                    .setName(branch)
                    .setCreateBranch(false)
                    .call();

            // Update local branch to match remote
            git.reset()
                    .setMode(org.eclipse.jgit.api.ResetCommand.ResetType.HARD)
                    .setRef("origin/" + branch)
                    .call();

            // Return latest commit SHA
            return git.getRepository()
                    .resolve("HEAD")
                    .getName();
        }
    }


}