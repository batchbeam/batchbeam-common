package com.batchbeam.common.outbox;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface OutboxEntryRepository extends JpaRepository<OutboxEntry, UUID> {

    List<OutboxEntry> findByStatusAndLastAttemptedAtBefore(OutboxStatus status, OffsetDateTime cutoff);

    @Query(value = """
        SELECT o.* FROM outbox o
        JOIN campaign_recipients cr ON cr.id = o.campaign_recipient_id
        JOIN campaigns c ON c.id = cr.campaign_id
        WHERE o.status = 'pending'
        AND o.next_attempt_at <= now()
        AND (c.scheduled_at IS NULL OR c.scheduled_at <= now())
        AND c.status = 'sending'
        ORDER BY o.next_attempt_at
        LIMIT :limit
        FOR UPDATE SKIP LOCKED
        """, nativeQuery = true)
    List<OutboxEntry> pollPending(@Param("limit") int limit);

    @Transactional
    @Modifying
    @Query(value = "UPDATE outbox SET status = 'pending', next_attempt_at = now() WHERE status = 'processing' AND last_attempted_at < :cutoff", nativeQuery = true)
    void resetStuckRows(@Param("cutoff") OffsetDateTime cutoff);

    @Transactional
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = """
            UPDATE outbox SET status = 'failed'
            WHERE status IN ('pending', 'processing')
              AND campaign_recipient_id IN (
                  SELECT id FROM campaign_recipients WHERE campaign_id = :campaignId AND status = 'queued')
            """, nativeQuery = true)
    void failUnsentByCampaignId(@Param("campaignId") UUID campaignId);
}