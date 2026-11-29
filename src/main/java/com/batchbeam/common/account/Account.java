package com.batchbeam.common.account;

import com.batchbeam.common.account.plan.Plan;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.OffsetDateTime;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "accounts")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Account {
    private static final Set<String> STRIPE_STATUSES_WITH_PAID_ACCESS = Set.of("active", "trialing", "past_due");

    @Getter
    @Setter
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false)
    private UUID id;

    @Getter
    @Column(name = "email", nullable = false)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Getter
    @Setter
    @Column(name = "plan", nullable = false)
    @Enumerated(EnumType.STRING)
    private Plan plan;

    @Column(name = "email_verified", nullable = false)
    private Boolean emailVerified = false;

    @Getter
    @Setter
    @Column(name = "stripe_customer_id")
    private String stripeCustomerId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;


    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @Getter
    @Setter
    @Column(name = "stripe_subscription_status")
    private String stripeSubscriptionStatus;

    @Getter
    @Setter
    @Column(name = "stripe_current_period_end")
    private OffsetDateTime stripeCurrentPeriodEnd;

    @Getter
    @Setter
    @Column(name = "stripe_cancel_at_period_end", nullable = false)
    private boolean stripeCancelAtPeriodEnd = false;

    public boolean hasPaidAccess() {
        return stripeSubscriptionStatus != null && STRIPE_STATUSES_WITH_PAID_ACCESS.contains(stripeSubscriptionStatus);
    }

    public Plan effectivePlan() {
        return hasPaidAccess() ? plan : Plan.FREE;
    }
}
