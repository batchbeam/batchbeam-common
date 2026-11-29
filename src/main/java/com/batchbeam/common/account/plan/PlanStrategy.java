package com.batchbeam.common.account.plan;

public interface PlanStrategy {
    int recipientLimit();
    int filterConditionLimit();
    int retentionDays();
    boolean has(PlanFeature feature);
    void checkRecipientLimit(long current,long newRecipients);
}
