package com.batchbeam.common.usage;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.UUID;

/** An address an account has emailed within the plan period. Outlives the campaign that sent to it. */
@Entity
@Table(name = "recipient_usage")
@IdClass(RecipientUsage.Key.class)
@NoArgsConstructor
@AllArgsConstructor
@Getter
public class RecipientUsage {

    @Id
    @Column(name = "account_id", nullable = false)
    private UUID accountId;

    @Id
    @Column(name = "email", nullable = false)
    private String email;

    @Column(name = "first_used_at", nullable = false)
    private OffsetDateTime firstUsedAt;

    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class Key implements Serializable {
        private UUID accountId;
        private String email;
    }
}
