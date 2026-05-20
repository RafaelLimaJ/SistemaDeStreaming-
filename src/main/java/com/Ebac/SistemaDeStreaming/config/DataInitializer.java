package com.Ebac.SistemaDeStreaming.config;

import com.Ebac.SistemaDeStreaming.model.Movie;
import com.Ebac.SistemaDeStreaming.model.SubscriptionPlan;
import com.Ebac.SistemaDeStreaming.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final MovieRepository movieRepository;

    @Autowired
    public DataInitializer(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (movieRepository.count() == 0) {
            List<Movie> seedMovies = Arrays.asList(
                    new Movie("O Rei Leão", 0, "infantil, aventura, drama", SubscriptionPlan.BASIC, 8),
                    new Movie("Toy Story", 0, "infantil, comédia, fantasia", SubscriptionPlan.BASIC, 5),

                    new Movie("Homem de Ferro", 12, "ação, aventura, ficção", SubscriptionPlan.BASIC, 9),
                    new Movie("Harry Potter e a Pedra Filosofal", 12, "aventura, fantasia", SubscriptionPlan.BASIC, 7),

                    new Movie("Os Vingadores", 12, "ação, ficção", SubscriptionPlan.STANDARD, 10),

                    new Movie("Inception (A Origem)", 16, "ficção, ação, suspense", SubscriptionPlan.STANDARD, 9),
                    new Movie("Stranger Things - O Filme", 16, "terror, aventura, ficção", SubscriptionPlan.STANDARD, 6),

                    new Movie("Coringa", 18, "drama, suspense", SubscriptionPlan.STANDARD, 8),

                    new Movie("Deadpool", 18, "ação, comédia", SubscriptionPlan.PREMIUM, 4),
                    new Movie("Gladiador 2", 18, "ação, drama", SubscriptionPlan.PREMIUM, 10),

                    new Movie("Avatar: O Caminho da Água (Edição Deluxe)", 0, "ficção, aventura", SubscriptionPlan.PREMIUM, 10)
            );

            movieRepository.saveAll(seedMovies);
            System.out.println(">>> Banco de dados inicializado com sucesso com " + seedMovies.size() + " filmes Seed!");
        }
    }
}
