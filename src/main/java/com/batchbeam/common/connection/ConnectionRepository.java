package com.batchbeam.common.connection;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ConnectionRepository extends JpaRepository<Connection, UUID> {
    Optional<Connection> findByAccountId(UUID accountId);
    Optional<Connection> findByProjectRef(String projectRef);
    boolean existsByAccountIdAndProjectRef(UUID accountId, String projectRef);
}