package com.batchbeam.common.campaign;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "campaigns")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
public class Campaign {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false)
    @Setter
    @Getter
    private UUID id;

    @NotNull
    @Column(name = "account_id", nullable = false)
    private UUID accountId;

    @NotNull
    @Column(name = "connection_id", nullable = false)
    private UUID connectionId;

    @Column(name = "retry_of_campaign_id")
    private UUID retryOfCampaignId;

    @NotNull
    @Setter
    @Column(name = "name", nullable = false)
    private String name;

    @NotNull
    @Setter
    @Column(name = "subject", nullable = false)
    private String subject;

    @NotNull
    @Setter
    @Column(name = "body_html", nullable = false)
    private String bodyHtml;

    /** Inbox snippet text; rendered as a hidden preheader at send time. Null means none. */
    @Setter
    @Column(name = "preview_text")
    private String previewText;

    @NotNull
    @Setter
    @Column(name = "status", nullable = false)
    @Getter
    private CampaignStatus status;

    @Setter
    @Column(name = "recipient_count")
    private Integer recipientCount;

    @Builder.Default
    @Setter
    @Column(name = "sent_count", nullable = false)
    private Integer sentCount = 0;

    @Builder.Default
    @Setter
    @Column(name = "delivered_count", nullable = false)
    private Integer deliveredCount = 0;

    @Builder.Default
    @Setter
    @Column(name = "opened_count", nullable = false)
    private Integer openedCount = 0;

    @Builder.Default
    @Setter
    @Column(name = "bounced_count", nullable = false)
    private Integer bouncedCount = 0;

    @Builder.Default
    @Setter
    @Column(name = "failed_count", nullable = false)
    private Integer failedCount = 0;

    @Setter
    @Column(name = "scheduled_at")
    private OffsetDateTime scheduledAt;

    @Column(name = "sent_at")
    @Setter
    private OffsetDateTime sentAt;

    @Setter
    @Column(name = "failure_reason")
    private String failureReason;

    @Builder.Default
    @Setter
    @Column(name = "rate_limit_acknowledged", nullable = false)
    private boolean rateLimitAcknowledged = false;

    @Setter
    @Column(name = "audience_mode")
    private AudienceMode audienceMode;

    @Setter
    @Column(name = "filter_root_logic")
    private String filterRootLogic;

    @Setter
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "included_ids")
    private List<String> includedIds;

    @Setter
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "excluded_ids")
    private List<String> excludedIds;

    @Setter
    @Column(name = "excluded_campaign_id")
    private UUID excludedCampaignId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;
}