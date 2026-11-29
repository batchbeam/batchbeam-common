package com.batchbeam.common.account.plan;

public enum Plan {
    FREE(new FreePlanStrategy()),
    STARTER(new StarterPlanStrategy());

    private final PlanStrategy strategy;

    Plan(PlanStrategy strategy) {
        this.strategy = strategy;
    }

    public PlanStrategy strategy() {
        return strategy;
    }
}
