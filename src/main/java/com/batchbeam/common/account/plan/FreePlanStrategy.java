package com.batchbeam.common.account.plan;

public class FreePlanStrategy implements PlanStrategy {
    @Override
    public int recipientLimit() {
        return 500;
    }

    @Override
    public int filterConditionLimit() {
        return 1;
    }

    @Override
    public int retentionDays() {
        return 7;
    }

    @Override
    public boolean has(PlanFeature feature) {
        return false;
    }

    @Override
    public void checkRecipientLimit(long recipientCount, long newRecipients) {
        if (recipientCount + newRecipients > recipientLimit()) {
            throw new PlanLimitExceededException();
        }
    }
}
