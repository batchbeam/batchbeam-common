package com.batchbeam.common.unsubscribe;

import java.util.UUID;

public record UnsubscribeClaims(UUID recipientId, UUID accountId, String email) {
}
