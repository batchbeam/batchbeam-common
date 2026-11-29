package com.batchbeam.common.account.plan;

public class StarterPlanStrategy implements PlanStrategy {

    @Override
    public boolean has(PlanFeature feature) {
        return true;
    }

    @Override
    public int recipientLimit() {
        return 5000;
    }

    @Override
    public int retentionDays() {
        return 90;
    }

    @Override
    public int filterConditionLimit() {
        return Integer.MAX_VALUE;
    }
    @Override
    public void checkRecipientLimit(long recipientCount, long newRecipients) {
        if (recipientCount + newRecipients > recipientLimit()) {
            throw new PlanLimitExceededException();
        }
    }
}
