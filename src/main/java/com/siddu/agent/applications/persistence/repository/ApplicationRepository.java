package com.siddu.agent.applications.persistence.repository;

import com.siddu.agent.applications.persistence.entity.MonitoredApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ApplicationRepository extends JpaRepository<MonitoredApplication, UUID> {

    List<MonitoredApplication> findAllByDeveloperId(UUID developerId);
    Optional<MonitoredApplication> findByIdAndDeveloperId(
            UUID applicationId,
            UUID developerId
    );
}
