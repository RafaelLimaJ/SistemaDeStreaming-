package com.Ebac.SistemaDeStreaming.dto;

import com.Ebac.SistemaDeStreaming.model.ProfileType;
import com.Ebac.SistemaDeStreaming.model.SubscriptionPlan;
import com.Ebac.SistemaDeStreaming.model.User;
import java.util.List;
import java.util.stream.Collectors;

public class UserResponseDTO {

    private Long id;
    private String name;
    private int age;
    private boolean isSubscriber;
    private ProfileType profileType;
    private SubscriptionPlan plan;
    private boolean allowAdultContent;
    private Long subscriberId;
    private List<Long> linkedUserIds;

    public UserResponseDTO(User user) {
        this.id = user.getId();
        this.name = user.getName();
        this.age = user.getAge();
        this.isSubscriber = user.isSubscriber();
        this.profileType = user.getProfileType();
        this.plan = user.isSubscriber() ? user.getPlan() : (user.getSubscriber() != null ? user.getSubscriber().getPlan() : null);
        this.allowAdultContent = user.isAllowAdultContent();
        if (user.getSubscriber() != null) {
            this.subscriberId = user.getSubscriber().getId();
        }
        if (user.getLinkedUsers() != null) {
            this.linkedUserIds = user.getLinkedUsers().stream().map(User::getId).collect(Collectors.toList());
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public boolean isSubscriber() {
        return isSubscriber;
    }

    public void setSubscriber(boolean subscriber) {
        isSubscriber = subscriber;
    }

    public ProfileType getProfileType() {
        return profileType;
    }

    public void setProfileType(ProfileType profileType) {
        this.profileType = profileType;
    }

    public SubscriptionPlan getPlan() {
        return plan;
    }

    public void setPlan(SubscriptionPlan plan) {
        this.plan = plan;
    }

    public boolean isAllowAdultContent() {
        return allowAdultContent;
    }

    public void setAllowAdultContent(boolean allowAdultContent) {
        this.allowAdultContent = allowAdultContent;
    }

    public Long getSubscriberId() {
        return subscriberId;
    }

    public void setSubscriberId(Long subscriberId) {
        this.subscriberId = subscriberId;
    }

    public List<Long> getLinkedUserIds() {
        return linkedUserIds;
    }

    public void setLinkedUserIds(List<Long> linkedUserIds) {
        this.linkedUserIds = linkedUserIds;
    }
}
