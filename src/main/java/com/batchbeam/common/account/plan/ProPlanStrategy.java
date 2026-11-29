package com.batchbeam.common.account.plan;

public class ProPlanStrategy implements PlanStrategy {

    @Override
    public boolean has(PlanFeature feature) {
        return true;
    }

    @Override
    public int recipientLimit() {
        return 20000;
    }

    @Override
    public int filterConditionLimit() {
        return Integer.MAX_VALUE;
    }

    @Override
    public int retentionDays() {
        return 90;
    }

    @Override
    public void checkRecipientLimit(long current, long newRecipients) {
        if(current + newRecipients > recipientLimit()) {
            throw new PlanLimitExceededException();
        }
    }
}
