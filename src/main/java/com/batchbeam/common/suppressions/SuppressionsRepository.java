package com.batchbeam.common.suppressions;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface SuppressionsRepository extends JpaRepository<Suppression, UUID> {

    @Transactional
    @Modifying
    @Query(value = """
            INSERT INTO suppressions (account_id, email,reason)
            SELECT c.account_id, lower(cr.email), :reason
            FROM campaign_recipients cr
            JOIN campaigns c ON cr.campaign_id = c.id
            WHERE cr.id = :recipientId
            ON CONFLICT (account_id, email) DO NOTHING
            """, nativeQuery = true)
    void insertFromRecipientWithReason(@Param("recipientId") UUID recipientId,@Param("reason") String reason);

    /** Suppresses by account and email directly, for callers whose recipient row may already be deleted by retention. */
    @Transactional
    @Modifying
    @Query(value = """
            INSERT INTO suppressions (account_id, email, reason)
            VALUES (:accountId, lower(:email), :reason)
            ON CONFLICT (account_id, email) DO NOTHING
            """, nativeQuery = true)
    void insertWithReason(@Param("accountId") UUID accountId, @Param("email") String email, @Param("reason") String reason);

    List<Suppression> findByAccountId(UUID accountId);
    List<Suppression> findByAccountIdAndEmailIn(UUID accountId, List<String> emails);

}
