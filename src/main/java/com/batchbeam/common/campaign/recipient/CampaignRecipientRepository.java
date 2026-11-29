package com.batchbeam.common.campaign.recipient;

import com.batchbeam.common.campaign.CampaignStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CampaignRecipientRepository extends JpaRepository<CampaignRecipient, UUID> {
    Page<CampaignRecipient> findByCampaignId(UUID campaignId, Pageable pageable);
    long countByCampaignId(UUID campaignId);
    Page<CampaignRecipient> findByCampaignIdAndStatus(UUID campaignId, RecipientStatus status, Pageable pageable);
    Page<CampaignRecipient> findByCampaignIdAndStatusIn(UUID campaignId, List<RecipientStatus> statuses, Pageable pageable);
    @Query(value = """
            SELECT
                COUNT(*) FILTER (WHERE status = 'queued') AS queued,
                COUNT(*) AS total,
                COUNT(*) FILTER (WHERE status = 'failed') AS failed
            FROM campaign_recipients
            WHERE campaign_id = :campaignId
            """, nativeQuery = true)
    RecipientStatusCounts countStatusesByCampaignId(@Param("campaignId") UUID campaignId);

    /** Recipients of the account's campaigns in these statuses, newest campaign first, optionally leaving one campaign out. */
    @Query(
        value = """
            SELECT new com.batchbeam.common.campaign.recipient.RecipientHistoryRow(
                c.id, c.name, c.sentAt, r.email, r.externalUserId, r.status)
            FROM CampaignRecipient r, Campaign c
            WHERE r.campaignId = c.id
              AND c.accountId = :accountId
              AND c.status IN :statuses
              AND (:currentCampaignId IS NULL OR c.id != :currentCampaignId)
            ORDER BY c.sentAt DESC NULLS LAST, r.email ASC
            """,
        countQuery = """
            SELECT COUNT(r)
            FROM CampaignRecipient r, Campaign c
            WHERE r.campaignId = c.id
              AND c.accountId = :accountId
              AND c.status IN :statuses
              AND (:currentCampaignId IS NULL OR c.id != :currentCampaignId)
            """
    )
    Page<RecipientHistoryRow> findHistory(@Param("accountId") UUID accountId,
                                          @Param("statuses") Collection<CampaignStatus> statuses,
                                          @Param("currentCampaignId") UUID currentCampaignId,
                                          Pageable pageable);

    /** Distinct addresses of the campaign's recipients in this status that the account hasn't emailed since {@code since}. */
    @Query("""
            SELECT COUNT(DISTINCT r.email)
            FROM CampaignRecipient r
            WHERE r.campaignId = :campaignId
              AND r.status = :status
              AND NOT EXISTS (
                  SELECT 1 FROM RecipientUsage u
                  WHERE u.accountId = :accountId AND u.email = r.email AND u.firstUsedAt >= :since)
            """)
    long countEmailsNotUsedSince(@Param("campaignId") UUID campaignId,
                                 @Param("status") RecipientStatus status,
                                 @Param("accountId") UUID accountId,
                                 @Param("since") OffsetDateTime since);

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query(value = "UPDATE campaign_recipients SET status = 'delivered', delivered_at = now() WHERE resend_message_id = :emailId", nativeQuery = true)
    void markDelivered(@Param("emailId") String emailId);

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query(value = "UPDATE campaign_recipients SET status = 'opened', opened_at = now() WHERE resend_message_id = :emailId", nativeQuery = true)
    void markOpened(@Param("emailId") String emailId);

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query(value = "UPDATE campaign_recipients SET status = 'bounced', bounced_at = now() WHERE resend_message_id = :emailId", nativeQuery = true)
    void markBounced(@Param("emailId") String emailId);

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query(value = "UPDATE campaign_recipients SET status = 'failed', failed_reason = :reason WHERE resend_message_id = :emailId", nativeQuery = true)
    void markFailed(@Param("emailId") String emailId, @Param("reason") String reason);

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query(value = "UPDATE campaign_recipients SET status = 'unsubscribed' WHERE id = :id", nativeQuery = true)
    void markUnsubscribed(@Param("id") UUID id);

    Optional<CampaignRecipient> findByResendMessageId(String resendMessageId);

    @Query("SELECT r.externalUserId FROM CampaignRecipient r WHERE r.campaignId = :campaignId")
    List<String> findExternalUserIdsByCampaignId(@Param("campaignId") UUID campaignId);

    @Query("SELECT DISTINCT r.email FROM CampaignRecipient r WHERE r.campaignId = :campaignId")
    List<String> findDistinctEmailsByCampaignId(@Param("campaignId") UUID campaignId);

    @Query("SELECT DISTINCT r.email FROM CampaignRecipient r WHERE r.externalUserId IN :externalUserIds AND r.campaignId IN (SELECT c.id FROM Campaign c WHERE c.accountId = :accountId)")
    List<String> findDistinctEmailsByExternalUserIds(@Param("accountId") UUID accountId, @Param("externalUserIds") List<String> externalUserIds);


    @Transactional
    @Modifying
    @Query(value = """
    INSERT INTO campaign_recipients
        (id, campaign_id, external_user_id, email, status, idempotency_key, created_at)
    SELECT
        gen_random_uuid(),
        :campaignId,
        r.user_id,
        r.email,
        'queued',
        CAST(:campaignId AS text) || ':' || r.user_id,
        now()
    FROM unnest(CAST(:userIds AS text[]), CAST(:emails AS text[])) AS r(user_id, email)
    WHERE NOT EXISTS (
        SELECT 1 FROM suppressions s
        JOIN campaigns c ON c.id = :campaignId
        WHERE s.account_id = c.account_id AND s.email = lower(r.email)
    )
    ON CONFLICT (idempotency_key) DO NOTHING
    """, nativeQuery = true)
    void upsertRecipients(
            @Param("campaignId") UUID campaignId,
            @Param("userIds") String[] userIds,
            @Param("emails") String[] emails
    );

    @Query(value = """
    SELECT id FROM campaign_recipients
    WHERE campaign_id = :campaignId
    AND external_user_id IN (:userIds)
    AND created_at >= :insertedAfter
    """, nativeQuery = true)
    List<UUID> findInsertedAfter(
            @Param("campaignId") UUID campaignId,
            @Param("userIds") List<String> userIds,
            @Param("insertedAfter") OffsetDateTime insertedAfter
    );

    @Transactional
    @Modifying
    @Query(value = """
    DELETE FROM campaign_recipients
    WHERE id IN (
        SELECT id FROM campaign_recipients
        WHERE campaign_id = :campaignId
        AND status = 'failed'
        LIMIT :batchSize
    )
    """, nativeQuery = true)
    int deleteFailedBatch(@Param("campaignId") UUID campaignId, @Param("batchSize") int batchSize);

    @Transactional
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = "UPDATE campaign_recipients SET status = 'failed', failed_reason = :reason WHERE campaign_id = :campaignId AND status = 'queued'", nativeQuery = true)
    int failQueuedByCampaignId(@Param("campaignId") UUID campaignId, @Param("reason") String reason);
}