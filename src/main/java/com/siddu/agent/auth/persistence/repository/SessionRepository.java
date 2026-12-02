package com.siddu.agent.auth.persistence.repository;

import com.siddu.agent.auth.persistence.entity.Session;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SessionRepository extends JpaRepository<Session, UUID> {

    Optional<Session> findByRefreshTokenHash(String refreshTokenHash);

    List<Session> findAllByDeveloperId(UUID developerId);

    List<Session> findAllByTokenFamilyId(UUID tokenFamilyId);

    @Query(
            value = "SELECT * FROM sessions WHERE refresh_token_hash = :refreshTokenHash FOR UPDATE",
            nativeQuery = true
    )
    Optional<Session> findByRefreshTokenHashForUpdate(
            @Param("refreshTokenHash") String refreshTokenHash
    );

}
