package com.Ebac.SistemaDeStreaming.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Entity
@Table(name = "movies")
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(name = "age_rating", nullable = false)
    private int ageRating;

    @Column(nullable = false)
    private String genres;

    @Enumerated(EnumType.STRING)
    @Column(name = "min_plan", nullable = false)
    private SubscriptionPlan minPlan;

    @Column(name = "duration_in_seconds", nullable = false)
    @Min(0)
    @Max(10)
    private int durationInSeconds;

    public Movie() {
    }

    public Movie(String title, int ageRating, String genres, SubscriptionPlan minPlan, int durationInSeconds) {
        this.title = title;
        this.ageRating = ageRating;
        this.genres = genres;
        this.minPlan = minPlan;
        this.durationInSeconds = durationInSeconds;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getAgeRating() {
        return ageRating;
    }

    public void setAgeRating(int ageRating) {
        this.ageRating = ageRating;
    }

    public String getGenres() {
        return genres;
    }

    public void setGenres(String genres) {
        this.genres = genres;
    }

    public SubscriptionPlan getMinPlan() {
        return minPlan;
    }

    public void setMinPlan(SubscriptionPlan minPlan) {
        this.minPlan = minPlan;
    }

    public int getDurationInSeconds() {
        return durationInSeconds;
    }

    public void setDurationInSeconds(int durationInSeconds) {
        this.durationInSeconds = durationInSeconds;
    }
}
