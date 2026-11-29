package com.batchbeam.common.session;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

public interface SessionRepository extends JpaRepository<Session, UUID> {

    Optional<Session> findByTokenHashAndExpiresAtAfter(String tokenHash, OffsetDateTime now);

    @Transactional
    @Modifying
    void deleteByTokenHash(String tokenHash);
}
