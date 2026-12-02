package com.siddu.agent.repository;

import com.siddu.agent.entity.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;
@Repository
public interface DeveloperRepository extends JpaRepository<Developer, UUID> {

    Optional<Developer> findByEmail(String email);

    boolean existsByEmail(String email);
}
