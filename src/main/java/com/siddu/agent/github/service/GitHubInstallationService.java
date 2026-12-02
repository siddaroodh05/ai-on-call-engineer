package com.siddu.agent.github.service;


import com.siddu.agent.auth.persistence.entity.Developer;
import com.siddu.agent.github.persistence.entity.GitHubInstallation;
import com.siddu.agent.common.exception.InstallationFoundExeption;
import com.siddu.agent.github.persistence.repository.GitHubInstallationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GitHubInstallationService {

    private final GitHubInstallationRepository installationRepository;

    public GitHubInstallationService(
            GitHubInstallationRepository installationRepository
    ) {
        this.installationRepository = installationRepository;
    }

    @Transactional
    public void saveInstallation(
            Developer developer,
            Long installationId,
            String accountLogin,
            String accountType
    ) {

        installationRepository.findByInstallationId(installationId)
                .map(existing -> {

                    if (!existing.getDeveloper().getId()
                            .equals(developer.getId())) {
                        throw new InstallationFoundExeption(
                                "This GitHub installation is already linked to another developer"
                        );
                    }

                    existing.setAccountLogin(accountLogin);
                    existing.setAccountType(accountType);

                    return existing;
                })
                .orElseGet(() -> {

                    GitHubInstallation installation = GitHubInstallation.builder()
                            .developer(developer)
                            .installationId(installationId)
                            .accountLogin(accountLogin)
                            .accountType(accountType)
                            .build();

                    return installationRepository.save(installation);
                });
    }
}