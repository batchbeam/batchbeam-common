package com.batchbeam.common.account;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

public interface AccountRepository extends JpaRepository<Account, UUID> {
    boolean existsByEmail(String email);
    Optional<Account> findByEmail(String email);
    Optional<Account> findByStripeCustomerId(String stripeCustomerId);
    @Transactional
    @Modifying
    @Query(value = "UPDATE accounts SET unique_recipients_this_period = 0, period_reset_at = now() + interval '30 days' WHERE period_reset_at <= now()", nativeQuery = true)
    void resetExpiredPeriods();

    @Transactional
    @Modifying
    @Query(value = "UPDATE accounts SET email = :email WHERE id = :id", nativeQuery = true)
    void updateEmail(@org.springframework.data.repository.query.Param("id") UUID id,
                     @org.springframework.data.repository.query.Param("email") String email);
}
