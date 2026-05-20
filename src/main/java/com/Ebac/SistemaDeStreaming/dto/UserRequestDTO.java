package com.Ebac.SistemaDeStreaming.dto;

import com.Ebac.SistemaDeStreaming.model.SubscriptionPlan;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class UserRequestDTO {

    @NotBlank(message = "O nome é obrigatório.")
    private String name;

    @Min(value = 0, message = "A idade não pode ser negativa.")
    private int age;

    @NotNull(message = "O campo isSubscriber é obrigatório.")
    private Boolean isSubscriber;

    private SubscriptionPlan plan;

    private Long subscriberId;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public Boolean getIsSubscriber() {
        return isSubscriber;
    }

    public void setIsSubscriber(Boolean isSubscriber) {
        this.isSubscriber = isSubscriber;
    }

    public SubscriptionPlan getPlan() {
        return plan;
    }

    public void setPlan(SubscriptionPlan plan) {
        this.plan = plan;
    }

    public Long getSubscriberId() {
        return subscriberId;
    }

    public void setSubscriberId(Long subscriberId) {
        this.subscriberId = subscriberId;
    }
}
