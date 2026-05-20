package com.Ebac.SistemaDeStreaming.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int age;

    @Column(name = "is_subscriber", nullable = false)
    private boolean isSubscriber;

    @Enumerated(EnumType.STRING)
    @Column(name = "profile_type")
    private ProfileType profileType;

    @Enumerated(EnumType.STRING)
    private SubscriptionPlan plan;

    @Column(name = "allow_adult_content", nullable = false)
    private boolean allowAdultContent = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subscriber_id")
    @JsonIgnore
    private User subscriber;

    @OneToMany(mappedBy = "subscriber", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<User> linkedUsers = new ArrayList<>();

    public User() {
    }

    public User(String name, int age, boolean isSubscriber, SubscriptionPlan plan) {
        this.name = name;
        this.age = age;
        this.isSubscriber = isSubscriber;
        this.plan = plan;
        updateProfileType();
    }

    @PrePersist
    @PreUpdate
    public void onPrePersistOrUpdate() {
        updateProfileType();
    }

    public void updateProfileType() {
        if (this.age < 0) {
            throw new IllegalArgumentException("A idade não pode ser negativa.");
        }
        if (this.age < 12) {
            this.profileType = ProfileType.INFANTIL;
        } else if (this.age < 18) {
            this.profileType = ProfileType.ADOLESCENTE;
        } else {
            this.profileType = ProfileType.ADULTO;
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
        updateProfileType();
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

    public User getSubscriber() {
        return subscriber;
    }

    public void setSubscriber(User subscriber) {
        this.subscriber = subscriber;
    }

    public List<User> getLinkedUsers() {
        return linkedUsers;
    }

    public void setLinkedUsers(List<User> linkedUsers) {
        this.linkedUsers = linkedUsers;
    }
}
