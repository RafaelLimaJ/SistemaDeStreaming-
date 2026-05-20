package com.Ebac.SistemaDeStreaming.dto;

import com.Ebac.SistemaDeStreaming.model.SubscriptionPlan;
import jakarta.validation.constraints.NotNull;

public class PlanMigrationRequestDTO {

    @NotNull(message = "O novo plano é obrigatório.")
    private SubscriptionPlan plan;

    public SubscriptionPlan getPlan() {
        return plan;
    }

    public void setPlan(SubscriptionPlan plan) {
        this.plan = plan;
    }
}
