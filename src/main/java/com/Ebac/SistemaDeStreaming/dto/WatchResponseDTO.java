package com.Ebac.SistemaDeStreaming.dto;

import java.time.LocalDateTime;

public class WatchResponseDTO {

    private String message;
    private String movieTitle;
    private int durationInSeconds;
    private LocalDateTime watchedAt;

    public WatchResponseDTO(String message, String movieTitle, int durationInSeconds, LocalDateTime watchedAt) {
        this.message = message;
        this.movieTitle = movieTitle;
        this.durationInSeconds = durationInSeconds;
        this.watchedAt = watchedAt;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public void setMovieTitle(String movieTitle) {
        this.movieTitle = movieTitle;
    }

    public int getDurationInSeconds() {
        return durationInSeconds;
    }

    public void setDurationInSeconds(int durationInSeconds) {
        this.durationInSeconds = durationInSeconds;
    }

    public LocalDateTime getWatchedAt() {
        return watchedAt;
    }

    public void setWatchedAt(LocalDateTime watchedAt) {
        this.watchedAt = watchedAt;
    }
}
