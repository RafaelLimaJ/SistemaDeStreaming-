package com.Ebac.SistemaDeStreaming.service;

import com.Ebac.SistemaDeStreaming.dto.MovieResponseDTO;
import com.Ebac.SistemaDeStreaming.dto.WatchResponseDTO;
import com.Ebac.SistemaDeStreaming.model.*;
import com.Ebac.SistemaDeStreaming.repository.MovieRepository;
import com.Ebac.SistemaDeStreaming.repository.UserRepository;
import com.Ebac.SistemaDeStreaming.repository.WatchHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MovieService {

    private final MovieRepository movieRepository;
    private final UserRepository userRepository;
    private final WatchHistoryRepository watchHistoryRepository;

    @Autowired
    public MovieService(MovieRepository movieRepository, UserRepository userRepository, WatchHistoryRepository watchHistoryRepository) {
        this.movieRepository = movieRepository;
        this.userRepository = userRepository;
        this.watchHistoryRepository = watchHistoryRepository;
    }

    public List<MovieResponseDTO> getAvailableMovies(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));

        SubscriptionPlan userPlan = getAccountPlan(user);
        List<Movie> allMovies = movieRepository.findAll();

        return allMovies.stream()
                .filter(movie -> isMovieAllowed(user, movie, userPlan))
                .map(movie -> new MovieResponseDTO(movie, userPlan))
                .collect(Collectors.toList());
    }

    @Transactional
    public WatchResponseDTO watchMovie(Long userId, Long movieId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));

        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new IllegalArgumentException("Filme não encontrado."));

        SubscriptionPlan userPlan = getAccountPlan(user);

        if (!userPlan.satisfies(movie.getMinPlan())) {
            throw new IllegalStateException("Acesso negado: Seu plano atual (" + userPlan + 
                    ") é insuficiente para assistir a este filme. O plano mínimo exigido é " + movie.getMinPlan() + ".");
        }

        if (!isAgeRatingAllowed(user, movie.getAgeRating())) {
            String profileMsg = "";
            if (user.getProfileType() == ProfileType.INFANTIL) {
                profileMsg = "Seu perfil é INFANTIL e não permite assistir a filmes com classificação de " + movie.getAgeRating() + " anos.";
            } else if (user.getProfileType() == ProfileType.ADOLESCENTE) {
                profileMsg = "Seu perfil é ADOLESCENTE e este filme de " + movie.getAgeRating() + 
                        " anos está bloqueado (permissão de conteúdo adulto desativada pelo assinante).";
            }
            throw new IllegalStateException("Acesso negado por restrição de faixa etária: " + profileMsg);
        }

        WatchHistory watchHistory = new WatchHistory(user, movie, LocalDateTime.now());
        watchHistoryRepository.save(watchHistory);

        return new WatchResponseDTO(
                "Filme assistido com sucesso!",
                movie.getTitle(),
                movie.getDurationInSeconds(),
                watchHistory.getWatchedAt()
        );
    }

    public List<WatchHistory> getUserHistory(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));
        return watchHistoryRepository.findByUserIdOrderByWatchedAtAsc(userId);
    }

    private SubscriptionPlan getAccountPlan(User user) {
        if (user.isSubscriber()) {
            return user.getPlan();
        } else {
            if (user.getSubscriber() == null) {
                throw new IllegalStateException("Usuário não assinante inconsistente: sem vínculo com assinante.");
            }
            return user.getSubscriber().getPlan();
        }
    }

    private boolean isMovieAllowed(User user, Movie movie, SubscriptionPlan userPlan) {
        return userPlan.satisfies(movie.getMinPlan()) && isAgeRatingAllowed(user, movie.getAgeRating());
    }

    private boolean isAgeRatingAllowed(User user, int rating) {
        ProfileType profile = user.getProfileType();
        switch (profile) {
            case INFANTIL:
                return rating == 0 || rating == 12;
            case ADOLESCENTE:
                if (rating == 18) {
                    return user.isAllowAdultContent();
                }
                return rating == 0 || rating == 12 || rating == 16;
            case ADULTO:
                return true;
            default:
                return false;
        }
    }
}
