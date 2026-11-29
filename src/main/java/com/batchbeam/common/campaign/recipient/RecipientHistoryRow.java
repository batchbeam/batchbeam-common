package com.batchbeam.common.campaign.recipient;

import java.time.OffsetDateTime;
import java.util.UUID;

/** One recipient of one of an account's sent campaigns, with the campaign it was sent in. */
public record RecipientHistoryRow(
        UUID campaignId,
        String campaignName,
        OffsetDateTime campaignSentAt,
        String email,
        String externalUserId,
        RecipientStatus status
) {}
