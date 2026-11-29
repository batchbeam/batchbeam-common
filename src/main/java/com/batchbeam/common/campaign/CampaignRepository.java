package com.batchbeam.common.campaign;

import com.batchbeam.common.campaign.recipient.RecipientStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CampaignRepository extends JpaRepository<Campaign, UUID> {
    Page<Campaign> findByAccountId(UUID accountId, Pageable pageable);
    Optional<Campaign> findByAccountIdAndId(UUID accountId, UUID campaignId);
    List<Campaign> findByAccountId(UUID accountId);
    long countByIdAndStatus(UUID accountId, RecipientStatus status);
    List<Campaign> findAllByStatus(CampaignStatus status);
    List<Campaign> findByAccountIdAndStatusIn(UUID accountId, List<CampaignStatus> status);
    boolean existsByAccountIdAndFailureReason(UUID accountId, String failureReason);

    /** Sending, not held back by the daily quota, and past baseMinutes plus perRecipientSeconds for each recipient. */
    @Query(value = """
            SELECT id FROM campaigns
            WHERE status = 'sending'
              AND failure_reason IS DISTINCT FROM 'RATE_LIMITED'
              AND GREATEST(updated_at, COALESCE(scheduled_at, updated_at)) < now()
                  - make_interval(mins => :baseMinutes, secs => COALESCE(recipient_count, 0) * :perRecipientSeconds)
            """, nativeQuery = true)
    List<UUID> findTimedOutSendingIds(@Param("baseMinutes") int baseMinutes,
                                      @Param("perRecipientSeconds") double perRecipientSeconds);

    /**
     * Retention: deletes every finished campaign ({@code sent}, {@code partially_failed}, {@code failed}) of the plan's
     * accounts that finished before {@code cutoff}. A campaign that failed before sending has no {@code sent_at}, so its
     * {@code updated_at} is used. Drafts and in-flight campaigns ({@code resolving}, {@code sending}, which includes
     * rate-limited ones) are kept. Recipients go with the campaign ({@code ON DELETE CASCADE}).
     */
    @Transactional
    @Modifying
    @Query(value = """
            DELETE FROM campaigns
             WHERE account_id IN (SELECT id FROM accounts WHERE plan = :plan)
               AND status IN ('sent', 'partially_failed', 'failed')
               AND COALESCE(sent_at, updated_at) < :cutoff
            """, nativeQuery = true)
    int deleteFinishedByPlanBefore(@Param("plan") String plan, @Param("cutoff") OffsetDateTime cutoff);

    @Transactional
    @Modifying
    @Query(value = "UPDATE campaigns SET sent_count = sent_count + 1 WHERE id = :campaignId", nativeQuery = true)
    void incrementSentCount(@Param("campaignId") UUID campaignId);

    @Transactional
    @Modifying
    @Query(value = "UPDATE campaigns SET delivered_count = delivered_count + 1 WHERE id = :id", nativeQuery = true)
    void incrementDeliveredCount(@Param("id") UUID id);

    @Transactional
    @Modifying
    @Query(value = "UPDATE campaigns SET opened_count = opened_count + 1 WHERE id = :id", nativeQuery = true)
    void incrementOpenedCount(@Param("id") UUID id);

    @Transactional
    @Modifying
    @Query(value = "UPDATE campaigns SET bounced_count = bounced_count + 1 WHERE id = :id", nativeQuery = true)
    void incrementBouncedCount(@Param("id") UUID id);

    @Transactional
    @Modifying
    @Query(value = "UPDATE campaigns SET failed_count = failed_count + 1 WHERE id = :id", nativeQuery = true)
    void incrementFailedCount(@Param("id") UUID id);

    @Query(value = """
    SELECT 
        COALESCE(SUM(delivered_count), 0) AS delivered,
        COALESCE(SUM(recipient_count), 0) AS recipients
    FROM campaigns
    WHERE account_id = :accountId
    AND status = 'sent'
    AND sent_at >= :since
    """, nativeQuery = true)
    DeliveryStats sumDeliveryStatsSince(@Param("accountId") UUID accountId, @Param("since") OffsetDateTime since);
}