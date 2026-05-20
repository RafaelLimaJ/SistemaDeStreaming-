package com.Ebac.SistemaDeStreaming.controller;

import com.Ebac.SistemaDeStreaming.dto.MovieResponseDTO;
import com.Ebac.SistemaDeStreaming.dto.WatchResponseDTO;
import com.Ebac.SistemaDeStreaming.model.WatchHistory;
import com.Ebac.SistemaDeStreaming.service.MovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieService movieService;

    @Autowired
    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @GetMapping
    public ResponseEntity<List<MovieResponseDTO>> getAvailableMovies(@RequestParam Long userId) {
        List<MovieResponseDTO> movies = movieService.getAvailableMovies(userId);
        return ResponseEntity.ok(movies);
    }

    @PostMapping("/{movieId}/watch")
    public ResponseEntity<WatchResponseDTO> watchMovie(
            @PathVariable Long movieId,
            @RequestParam Long userId) {
        WatchResponseDTO response = movieService.watchMovie(userId, movieId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/history")
    public ResponseEntity<List<String>> getWatchHistory(@RequestParam Long userId) {
        List<WatchHistory> history = movieService.getUserHistory(userId);
        List<String> formattedHistory = history.stream()
                .map(h -> String.format("[%s] assistiu ao filme '%s' (Duração: %ds, Gênero: %s) em %s", 
                        h.getUser().getName(), 
                        h.getMovie().getTitle(), 
                        h.getMovie().getDurationInSeconds(),
                        h.getMovie().getGenres(),
                        h.getWatchedAt().toString()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(formattedHistory);
    }
}
