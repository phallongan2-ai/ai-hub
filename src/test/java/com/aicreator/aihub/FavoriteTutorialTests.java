package com.aicreator.aihub;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.aicreator.aihub.config.SecurityConfig;
import com.aicreator.aihub.model.FavoriteTutorial;
import com.aicreator.aihub.model.Tutorial;
import com.aicreator.aihub.model.User;
import com.aicreator.aihub.repository.AdminRepository;
import com.aicreator.aihub.repository.FavoriteTutorialRepository;
import com.aicreator.aihub.repository.TutorialRepository;
import com.aicreator.aihub.repository.UserRepository;
import com.aicreator.aihub.service.AiDealService;
import com.aicreator.aihub.service.FavoriteTutorialService;
import com.aicreator.aihub.service.TutorialService;
import com.aicreator.aihub.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest
@Import(SecurityConfig.class)
class FavoriteTutorialTests {
    @Autowired MockMvc mvc;
    @MockitoBean AdminRepository admins;
    @MockitoBean UserRepository users;
    @MockitoBean TutorialService tutorials;
    @MockitoBean AiDealService deals;
    @MockitoBean UserService userService;
    @MockitoBean FavoriteTutorialService favorites;

    @Test
    void serviceAddsRemovesPreventsDuplicatesAndIsolatesUsers() {
        FavoriteTutorialRepository favRepo = mock(FavoriteTutorialRepository.class);
        UserRepository userRepo = mock(UserRepository.class);
        TutorialRepository tutRepo = mock(TutorialRepository.class);
        FavoriteTutorialService service = new FavoriteTutorialService(favRepo, userRepo, tutRepo);

        User alice = sampleUser(1L, "alice");
        Tutorial tut = sampleTutorial(10L, "Suno AI Duet");

        when(userRepo.findByUsernameIgnoreCase("alice")).thenReturn(Optional.of(alice));
        when(userRepo.findByUsernameIgnoreCase("admin_only")).thenReturn(Optional.empty());
        when(tutRepo.findById(10L)).thenReturn(Optional.of(tut));
        when(tutRepo.findById(999L)).thenReturn(Optional.empty());

        // First save succeeds
        when(favRepo.existsByUserIdAndTutorialId(1L, 10L)).thenReturn(false);
        when(favRepo.saveAndFlush(any(FavoriteTutorial.class))).thenAnswer(inv -> inv.getArgument(0));
        assertThat(service.saveFavorite("alice", 10L)).isTrue();
        verify(favRepo).saveAndFlush(any(FavoriteTutorial.class));

        // Duplicate save prevented
        when(favRepo.existsByUserIdAndTutorialId(1L, 10L)).thenReturn(true);
        assertThat(service.saveFavorite("alice", 10L)).isFalse();

        // Toggle removes when already saved
        when(favRepo.deleteByUserIdAndTutorialId(1L, 10L)).thenReturn(1L);
        assertThat(service.toggleFavorite("alice", 10L)).isFalse();
        verify(favRepo).deleteByUserIdAndTutorialId(1L, 10L);

        // User isolation: Bob only sees/removes Bob's own ID (2L)
        User bob = sampleUser(2L, "bob");
        when(userRepo.findByUsernameIgnoreCase("bob")).thenReturn(Optional.of(bob));
        when(favRepo.deleteByUserIdAndTutorialId(2L, 10L)).thenReturn(0L);
        assertThat(service.removeFavorite("bob", 10L)).isFalse();
        verify(favRepo, never()).deleteByUserIdAndTutorialId(1L, 999L);

        // Non-member (e.g., admin) and missing tutorial errors
        assertThatThrownBy(() -> service.saveFavorite("admin_only", 10L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.FORBIDDEN);
        assertThatThrownBy(() -> service.saveFavorite("alice", 999L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);

        // Single-query read helpers query by username directly
        when(favRepo.findTutorialIdsByUsernameIgnoreCase("alice")).thenReturn(Set.of(10L));
        when(favRepo.countByUsernameIgnoreCase("alice")).thenReturn(1L);
        when(favRepo.existsByUsernameIgnoreCaseAndTutorialId("alice", 10L)).thenReturn(true);
        assertThat(service.getSavedTutorialIds(" alice ")).containsExactly(10L);
        assertThat(service.countForUser(" alice ")).isEqualTo(1L);
        assertThat(service.isSaved(" alice ", 10L)).isTrue();
        assertThat(service.getSavedTutorialIds("  ")).isEmpty();
        assertThat(service.countForUser(null)).isZero();
        assertThat(service.isSaved("", 10L)).isFalse();
    }

    @Test
    void favoritesRequireAuthenticationAndCsrfAndForbidAdmins() throws Exception {
        mvc.perform(get("/favorites"))
                .andExpect(redirectedUrl("http://localhost/login"));
        mvc.perform(post("/favorites/10").with(csrf()))
                .andExpect(redirectedUrl("http://localhost/login"));
        mvc.perform(post("/favorites/10/remove").with(csrf()))
                .andExpect(redirectedUrl("http://localhost/login"));
        mvc.perform(post("/favorites/10/toggle").with(csrf()))
                .andExpect(redirectedUrl("http://localhost/login"));

        // Missing CSRF token rejected
        mvc.perform(post("/favorites/10/toggle").with(user("alice").roles("USER")))
                .andExpect(status().isForbidden());

        // Admin is blocked by Spring Security ROLE_USER filter before reaching service
        mvc.perform(get("/favorites").with(user("admin").roles("ADMIN")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/favorites/10/toggle").with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(status().isForbidden());
        verify(favorites, never()).listForUser("admin");
        verify(favorites, never()).toggleFavorite("admin", 10L);
    }

    @Test
    void memberCanViewSaveRemoveAndToggleFavoritesAndOpenRedirectIsBlocked() throws Exception {
        Tutorial tut = sampleTutorial(10L, "Suno AI Duet");
        FavoriteTutorial fav = new FavoriteTutorial(sampleUser(1L, "alice"), tut);
        fav.setCreatedAt(LocalDateTime.of(2026, 12, 9, 10, 0));

        when(favorites.getSavedTutorialIds("alice")).thenReturn(Set.of(10L));
        when(favorites.countForUser("alice")).thenReturn(1L);
        when(favorites.listForUser("alice")).thenReturn(List.of(fav));
        when(favorites.saveFavorite("alice", 10L)).thenReturn(false);
        when(favorites.removeFavorite("alice", 10L)).thenReturn(true);
        when(favorites.toggleFavorite("alice", 10L)).thenReturn(true);

        mvc.perform(get("/favorites").with(user("alice").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(view().name("favorites"))
                .andExpect(model().attribute("favoriteCount", 1))
                .andExpect(content().string(containsString("Suno AI Duet")))
                .andExpect(content().string(containsString("My Favorites")));

        // Duplicate save redirects cleanly with flash notice and blocks external returnTo
        mvc.perform(post("/favorites/10").with(user("alice").roles("USER")).with(csrf())
                        .param("returnTo", "https://evil.example/phish"))
                .andExpect(redirectedUrl("/tutorials/10"))
                .andExpect(flash().attribute("success", "Tutorial is already in My Favorites."));

        mvc.perform(post("/favorites/10/remove").with(user("alice").roles("USER")).with(csrf())
                        .param("returnTo", "//evil.example/phish"))
                .andExpect(redirectedUrl("/favorites"))
                .andExpect(flash().attribute("success", "Removed tutorial from My Favorites."));

        mvc.perform(post("/favorites/10/remove").with(user("alice").roles("USER")).with(csrf())
                        .param("returnTo", "/\\evil.example/phish"))
                .andExpect(redirectedUrl("/favorites"));

        mvc.perform(post("/favorites/10/remove").with(user("alice").roles("USER")).with(csrf())
                        .param("returnTo", "/tutorials\t10"))
                .andExpect(redirectedUrl("/favorites"));

        // Progressive AJAX toggle returns JSON state + count
        mvc.perform(post("/favorites/10/toggle").with(user("alice").roles("USER")).with(csrf())
                        .header("X-Requested-With", "XMLHttpRequest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saved").value(true))
                .andExpect(jsonPath("$.count").value(1));
    }

    @Test
    void tutorialCardsAndDetailShowBookmarkStatusForMembersAndSignInPromptForGuests() throws Exception {
        Tutorial tut = sampleTutorial(10L, "Suno AI Duet");
        when(tutorials.findPage("", "", "", "newest", 1, TutorialService.DEFAULT_PAGE_SIZE))
                .thenReturn(new PageImpl<>(List.of(tut), PageRequest.of(0, TutorialService.DEFAULT_PAGE_SIZE), 1));
        when(tutorials.get(10L)).thenReturn(tut);
        when(favorites.getSavedTutorialIds("alice")).thenReturn(Set.of(10L));
        when(favorites.countForUser("alice")).thenReturn(1L);

        // Guest sees sign-in prompt link on tutorials list & detail
        mvc.perform(get("/tutorials"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Sign in to save Suno AI Duet to favorites")));
        mvc.perform(get("/tutorials/10"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Save to Favorites")));

        // Member with saved tutorial sees Saved state and My Favorites nav count using single lookup
        mvc.perform(get("/tutorials").with(user("alice").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Remove Suno AI Duet from favorites")))
                .andExpect(content().string(containsString("is-saved")));
        verify(favorites, never()).countForUser("alice");
        mvc.perform(get("/tutorials/10").with(user("alice").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Saved")))
                .andExpect(content().string(containsString("/favorites/10/toggle")));
    }

    private User sampleUser(Long id, String username) {
        User u = new User();
        ReflectionTestUtils.setField(u, "id", id);
        u.setFullName(username + " Member");
        u.setUsername(username);
        u.setEmail(username + "@example.com");
        u.setPasswordHash("hash");
        return u;
    }

    private Tutorial sampleTutorial(Long id, String title) {
        Tutorial t = new Tutorial();
        ReflectionTestUtils.setField(t, "id", id);
        t.setTitle(title);
        t.setCategory("Music AI");
        t.setDescription("Create a duet with AI.");
        t.setDifficulty("Beginner");
        t.setDuration("2:30");
        t.setToolsUsed("Suno, CapCut");
        t.setVideoEmbedUrl("https://www.youtube.com/embed/Vfai49qhluA");
        t.setPromptText("Prompt");
        t.setStepsContent("Step 1");
        t.setCreatedAt(LocalDateTime.of(2026, 12, 8, 12, 0));
        return t;
    }
}
