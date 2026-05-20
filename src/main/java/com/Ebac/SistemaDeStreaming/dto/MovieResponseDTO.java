package com.Ebac.SistemaDeStreaming.dto;

import com.Ebac.SistemaDeStreaming.model.Movie;
import com.Ebac.SistemaDeStreaming.model.SubscriptionPlan;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class MovieResponseDTO {

    private Long id;
    private String title;
    private Integer ageRating;
    private String genres;
    private SubscriptionPlan minPlan;
    private Integer durationInSeconds;

    public MovieResponseDTO(Movie movie, SubscriptionPlan userPlan) {
        this.id = movie.getId();
        this.title = movie.getTitle();
        
        if (userPlan == SubscriptionPlan.PREMIUM) {
            this.minPlan = null;
            this.ageRating = null;
            this.genres = null;
            this.durationInSeconds = null;
        } else {
            this.minPlan = movie.getMinPlan();
            this.ageRating = movie.getAgeRating();
            this.genres = movie.getGenres();
            this.durationInSeconds = movie.getDurationInSeconds();
        }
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

    public Integer getAgeRating() {
        return ageRating;
    }

    public void setAgeRating(Integer ageRating) {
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

    public Integer getDurationInSeconds() {
        return durationInSeconds;
    }

    public void setDurationInSeconds(Integer durationInSeconds) {
        this.durationInSeconds = durationInSeconds;
    }
}
