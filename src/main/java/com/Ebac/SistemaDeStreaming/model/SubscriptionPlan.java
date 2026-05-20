package com.Ebac.SistemaDeStreaming.model;

public enum SubscriptionPlan {
    BASIC(1),
    STANDARD(2),
    PREMIUM(3);

    private final int level;

    SubscriptionPlan(int level) {
        this.level = level;
    }

    public int getLevel() {
        return level;
    }

    public boolean satisfies(SubscriptionPlan requiredPlan) {
        if (requiredPlan == null) {
            return true;
        }
        return this.level >= requiredPlan.getLevel();
    }
}
