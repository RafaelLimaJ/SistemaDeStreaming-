package com.Ebac.SistemaDeStreaming;

import com.Ebac.SistemaDeStreaming.dto.MovieResponseDTO;
import com.Ebac.SistemaDeStreaming.dto.PlanMigrationRequestDTO;
import com.Ebac.SistemaDeStreaming.dto.UserRequestDTO;
import com.Ebac.SistemaDeStreaming.model.*;
import com.Ebac.SistemaDeStreaming.repository.MovieRepository;
import com.Ebac.SistemaDeStreaming.repository.UserRepository;
import com.Ebac.SistemaDeStreaming.repository.WatchHistoryRepository;
import com.Ebac.SistemaDeStreaming.service.MovieService;
import com.Ebac.SistemaDeStreaming.service.PlanService;
import com.Ebac.SistemaDeStreaming.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class StreamingBusinessRulesTests {

    @Mock
    private UserRepository userRepository;

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private WatchHistoryRepository watchHistoryRepository;

    @InjectMocks
    private UserService userService;

    @InjectMocks
    private PlanService planService;

    @InjectMocks
    private MovieService movieService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testProfileTypeClassificationBasedOnAge() {
        User child = new User("John", 10, true, SubscriptionPlan.BASIC);
        assertEquals(ProfileType.INFANTIL, child.getProfileType());

        User teen = new User("Mary", 15, true, SubscriptionPlan.BASIC);
        assertEquals(ProfileType.ADOLESCENTE, teen.getProfileType());

        User adult = new User("Carl", 20, true, SubscriptionPlan.BASIC);
        assertEquals(ProfileType.ADULTO, adult.getProfileType());
    }

    @Test
    void testSubscriberMustBeAtLeast18() {
        UserRequestDTO dto = new UserRequestDTO();
        dto.setName("Underage Subscriber");
        dto.setAge(17);
        dto.setIsSubscriber(true);
        dto.setPlan(SubscriptionPlan.BASIC);

        assertThrows(IllegalArgumentException.class, () -> userService.createUser(dto));
    }

    @Test
    void testNonSubscriberMustBeLinkedToSubscriber() {
        UserRequestDTO dto = new UserRequestDTO();
        dto.setName("Linked Profile");
        dto.setAge(10);
        dto.setIsSubscriber(false);
        dto.setSubscriberId(null);

        assertThrows(IllegalArgumentException.class, () -> userService.createUser(dto));
    }

    @Test
    void testSharingLimitStandardPlan() {
        User subscriber = new User("Assinante Standard", 30, true, SubscriptionPlan.STANDARD);
        subscriber.setId(1L);

        User linked1 = new User("Linked 1", 12, false, null);
        User linked2 = new User("Linked 2", 8, false, null);
        subscriber.getLinkedUsers().addAll(Arrays.asList(linked1, linked2));

        when(userRepository.findById(1L)).thenReturn(Optional.of(subscriber));

        UserRequestDTO dto = new UserRequestDTO();
        dto.setName("Linked 3 (Exceeds Standard limit)");
        dto.setAge(14);
        dto.setIsSubscriber(false);
        dto.setSubscriberId(1L);

        assertThrows(IllegalStateException.class, () -> userService.createUser(dto));
    }

    @Test
    void testPlanDowngradeDeletesAllLinkedUsers() {
        User subscriber = new User("Assinante Premium", 35, true, SubscriptionPlan.PREMIUM);
        subscriber.setId(1L);
        
        User linked1 = new User("Linked 1", 10, false, null);
        linked1.setSubscriber(subscriber);
        subscriber.getLinkedUsers().add(linked1);

        when(userRepository.findById(1L)).thenReturn(Optional.of(subscriber));
        when(userRepository.save(any(User.class))).thenReturn(subscriber);

        User result = planService.migratePlan(1L, SubscriptionPlan.STANDARD);

        assertEquals(SubscriptionPlan.STANDARD, result.getPlan());
        assertTrue(result.getLinkedUsers().isEmpty(), "Linked users must be cleared on downgrade");
    }

    @Test
    void testMovieFilteringForInfantil() {
        User child = new User("Infantil User", 9, false, null);
        child.setId(2L);
        User subscriber = new User("Subscriber", 30, true, SubscriptionPlan.STANDARD);
        child.setSubscriber(subscriber);

        Movie movieLivre = new Movie("O Rei Leão", 0, "infantil", SubscriptionPlan.BASIC, 8);
        Movie movie16 = new Movie("Stranger Things", 16, "suspense", SubscriptionPlan.BASIC, 6);

        when(userRepository.findById(2L)).thenReturn(Optional.of(child));
        when(movieRepository.findAll()).thenReturn(Arrays.asList(movieLivre, movie16));

        List<MovieResponseDTO> available = movieService.getAvailableMovies(2L);

        assertEquals(1, available.size());
        assertEquals("O Rei Leão", available.get(0).getTitle());
    }

    @Test
    void testMovieFilteringForPremiumSelectiveResponse() {
        User premiumUser = new User("Premium User", 25, true, SubscriptionPlan.PREMIUM);
        premiumUser.setId(3L);

        Movie movie = new Movie("Gladiador", 16, "ação", SubscriptionPlan.STANDARD, 10);

        when(userRepository.findById(3L)).thenReturn(Optional.of(premiumUser));
        when(movieRepository.findAll()).thenReturn(Arrays.asList(movie));

        List<MovieResponseDTO> available = movieService.getAvailableMovies(3L);

        assertEquals(1, available.size());
        assertNull(available.get(0).getMinPlan(), "Premium users should NOT see the minPlan in listing");
    }

    @Test
    void testMovieFilteringForBasicStandardResponse() {
        User basicUser = new User("Basic User", 25, true, SubscriptionPlan.BASIC);
        basicUser.setId(4L);

        Movie movie = new Movie("O Rei Leão", 0, "infantil", SubscriptionPlan.BASIC, 8);

        when(userRepository.findById(4L)).thenReturn(Optional.of(basicUser));
        when(movieRepository.findAll()).thenReturn(Arrays.asList(movie));

        List<MovieResponseDTO> available = movieService.getAvailableMovies(4L);

        assertEquals(1, available.size());
        assertEquals(SubscriptionPlan.BASIC, available.get(0).getMinPlan(), "Non-premium users MUST see the minPlan");
    }
}
