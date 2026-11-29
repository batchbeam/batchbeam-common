package com.batchbeam.common.suppressions;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "suppressions")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
public class Suppression {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "account_id", nullable = false)
    private UUID accountId;

    @Column(name = "email", nullable = false)
    @Getter
    private String email;

    @Column(name = "reason", nullable = false)
    @Builder.Default
    private String reason = "UNSUBSCRIBE";

    @CreationTimestamp
    @Column(name = "unsubscribed_at", nullable = false)
    private OffsetDateTime unsubscribedAt;
}
