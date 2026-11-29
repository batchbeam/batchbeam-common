package com.batchbeam.common.account;

import com.batchbeam.common.account.plan.Plan;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class AccountTest {

    @ParameterizedTest
    @CsvSource(value = {
            "active, STARTER",
            "trialing, STARTER",
            "past_due, STARTER",
            "unpaid, FREE",
            "canceled, FREE",
            "incomplete, FREE",
            "paused, FREE",
            "NULL, FREE"
    }, nullValues = "NULL")
    void starterPlanIsEffectiveOnlyWhileTheSubscriptionHasPaidAccess(String status, Plan expected) {
        // Given
        Account account = Account.builder().plan(Plan.STARTER).stripeSubscriptionStatus(status).build();

        // When
        Plan effective = account.effectivePlan();

        // Then
        assertThat(effective).isEqualTo(expected);
    }
}
