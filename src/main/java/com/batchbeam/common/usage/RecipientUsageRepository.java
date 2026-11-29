package com.batchbeam.common.usage;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface RecipientUsageRepository extends JpaRepository<RecipientUsage, RecipientUsage.Key> {

    /**
     * Records that a campaign's recipients were emailed. An address already counted in the current period keeps
     * its date; one whose period has expired counts as new again. Run in the same transaction that inserts the
     * recipients, so the two can't drift. Native SQL because JPQL has no INSERT ... SELECT ... ON CONFLICT.
     */
    @Transactional
    @Modifying
    @Query(value = """
            INSERT INTO recipient_usage (account_id, email, first_used_at)
            SELECT DISTINCT c.account_id, cr.email, now()
            FROM campaign_recipients cr
            JOIN campaigns c ON c.id = cr.campaign_id
            WHERE cr.campaign_id = :campaignId
              AND cr.external_user_id = ANY(CAST(:userIds AS text[]))
            ON CONFLICT (account_id, email) DO UPDATE
               SET first_used_at = EXCLUDED.first_used_at
             WHERE recipient_usage.first_used_at < now() - interval '30 days'
            """, nativeQuery = true)
    void recordForCampaign(@Param("campaignId") UUID campaignId, @Param("userIds") String[] userIds);

    @Query("SELECT COUNT(u) FROM RecipientUsage u WHERE u.accountId = :accountId AND u.firstUsedAt >= :since")
    long countSince(@Param("accountId") UUID accountId, @Param("since") OffsetDateTime since);

    @Query("SELECT u.email FROM RecipientUsage u WHERE u.accountId = :accountId AND u.firstUsedAt >= :since")
    List<String> findEmailsSince(@Param("accountId") UUID accountId, @Param("since") OffsetDateTime since);

    @Transactional
    @Modifying
    @Query("DELETE FROM RecipientUsage u WHERE u.firstUsedAt < :cutoff")
    void deleteOlderThan(@Param("cutoff") OffsetDateTime cutoff);
}
