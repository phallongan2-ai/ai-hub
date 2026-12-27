package com.aicreator.aihub;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import com.aicreator.aihub.config.SecurityConfig;
import com.aicreator.aihub.model.AiDeal;
import com.aicreator.aihub.model.Tutorial;
import com.aicreator.aihub.model.User;
import com.aicreator.aihub.repository.AdminRepository;
import com.aicreator.aihub.repository.UserRepository;
import com.aicreator.aihub.service.AiDealService;
import com.aicreator.aihub.service.FavoriteTutorialService;
import com.aicreator.aihub.service.TutorialService;
import com.aicreator.aihub.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest
@Import(SecurityConfig.class)
class AdminDashboardTests {
    @Autowired MockMvc mvc;
    @Autowired PasswordEncoder encoder;
    @MockitoBean AdminRepository admins;
    @MockitoBean UserRepository users;
    @MockitoBean TutorialService tutorials;
    @MockitoBean AiDealService deals;
    @MockitoBean UserService userService;
    @MockitoBean FavoriteTutorialService favorites;

    @Test
    void adminMembersRouteRequiresAdminRole() throws Exception {
        mvc.perform(get("/admin/users"))
                .andExpect(redirectedUrl("http://localhost/admin/login"));
        mvc.perform(get("/admin/users").with(user("member_a").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminDashboardDisplaysDatabaseStatisticsAndRecentMembers() throws Exception {
        User alice = sampleMember(1L, "Alice Nguyen", "alice_n", "alice@example.com", LocalDateTime.of(2026, 12, 9, 9, 0));
        when(tutorials.count()).thenReturn(6L);
        when(tutorials.countFeatured()).thenReturn(1L);
        when(deals.count()).thenReturn(12L);
        when(deals.countFreeAccessDeals()).thenReturn(11L);
        when(deals.countStudentOfferDeals()).thenReturn(5L);
        when(deals.search("", "")).thenReturn(List.of());
        when(userService.countMembers()).thenReturn(2L);
        when(favorites.countAll()).thenReturn(4L);
        when(favorites.countSavedByUserId()).thenReturn(Map.of(1L, 3L));
        when(userService.findRecentMembers()).thenReturn(List.of(alice));

        mvc.perform(get("/admin").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"))
                .andExpect(model().attribute("tutorialCount", 6L))
                .andExpect(model().attribute("featuredTutorialCount", 1L))
                .andExpect(model().attribute("dealCount", 12L))
                .andExpect(model().attribute("freeDealCount", 11L))
                .andExpect(model().attribute("studentOfferCount", 5L))
                .andExpect(model().attribute("memberCount", 2L))
                .andExpect(model().attribute("favoriteCount", 4L))
                .andExpect(content().string(containsString("Registered Members")))
                .andExpect(content().string(containsString("Saved Bookmarks")))
                .andExpect(content().string(containsString("Alice Nguyen")))
                .andExpect(content().string(not(containsString("$2a$"))));
    }

    @Test
    void adminMembersSearchFilterAndSortWorkWithoutExposingPasswordHashes() throws Exception {
        User alice = sampleMember(1L, "Alice Nguyen", "alice_n", "alice@example.com", LocalDateTime.of(2026, 12, 9, 9, 0));
        User bob = sampleMember(2L, "Bob Tran", "bob_t", "bob@example.com", LocalDateTime.of(2026, 12, 8, 9, 0));

        when(userService.searchMembers("alice")).thenReturn(List.of(alice));
        when(userService.searchMembers("")).thenReturn(List.of(alice, bob));
        when(userService.countMembers()).thenReturn(2L);
        when(favorites.countAll()).thenReturn(3L);
        when(favorites.countSavedByUserId()).thenReturn(Map.of(1L, 3L));

        mvc.perform(get("/admin/users").with(user("admin").roles("ADMIN")).param("search", "alice"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/users"))
                .andExpect(model().attribute("hasActiveFilters", true))
                .andExpect(content().string(containsString("Alice Nguyen")))
                .andExpect(content().string(containsString("Showing 1 of 2 members")))
                .andExpect(content().string(not(containsString("SECRET_BCRYPT_HASH"))));

        mvc.perform(get("/admin/users").with(user("admin").roles("ADMIN"))
                        .param("filter", "with-favorites")
                        .param("sort", "name-asc"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Alice Nguyen")))
                .andExpect(content().string(not(containsString("Bob Tran"))));
    }

    @Test
    void adminTutorialsAndDealsSearchAndFilterPreserveCrudRoutes() throws Exception {
        Tutorial tut = new Tutorial();
        ReflectionTestUtils.setField(tut, "id", 10L);
        tut.setTitle("Suno Duet");
        tut.setCategory("Music AI");
        tut.setToolsUsed("Suno");
        tut.setVideoEmbedUrl("https://www.youtube.com/embed/Vfai49qhluA");
        tut.setPromptText("Prompt");
        tut.setStepsContent("Step 1");

        AiDeal deal = new AiDeal();
        ReflectionTestUtils.setField(deal, "id", 20L);
        deal.setToolName("Runway");
        deal.setCategory("Video");
        deal.setFreeAccessType("FREE_CREDITS");
        deal.setHasStudentOffer(true);
        deal.setFreeMethod("125 credits");
        deal.setCheapestPrice(new BigDecimal("12.00"));
        deal.setDealLink("https://runwayml.com/pricing");

        when(tutorials.search("suno", "Music AI")).thenReturn(List.of(tut));
        when(tutorials.count()).thenReturn(6L);
        when(deals.search("runway", "Video", "student-offers")).thenReturn(List.of(deal));
        when(deals.count()).thenReturn(12L);

        mvc.perform(get("/admin/tutorials").with(user("admin").roles("ADMIN"))
                        .param("search", "suno")
                        .param("category", "Music AI"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/tutorials"))
                .andExpect(content().string(containsString("Suno Duet")))
                .andExpect(content().string(containsString("Showing 1 of 6 tutorials")))
                .andExpect(content().string(containsString("Clear Filters")));
        verify(tutorials).search("suno", "Music AI");

        mvc.perform(get("/admin/deals").with(user("admin").roles("ADMIN"))
                        .param("search", "runway")
                        .param("category", "Video AI")
                        .param("pricing", "student-offers"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/deals"))
                .andExpect(content().string(containsString("Runway")))
                .andExpect(content().string(containsString("Showing 1 of 12 AI Deals")))
                .andExpect(content().string(containsString("Clear Filters")));
        verify(deals).search("runway", "Video", "student-offers");
    }

    @Test
    void userServiceMemberSummaryExcludesPasswordHashAndSearchesSafely() {
        UserRepository userRepo = mock(UserRepository.class);
        AdminRepository adminRepo = mock(AdminRepository.class);
        UserService service = new UserService(userRepo, adminRepo, encoder);

        User alice = sampleMember(1L, "Alice Nguyen", "alice_n", "alice@example.com", LocalDateTime.now());
        when(userRepo.searchMembers("alice")).thenReturn(List.of(alice));
        when(userRepo.count()).thenReturn(5L);

        assertThat(service.countMembers()).isEqualTo(5L);
        assertThat(service.searchMembers("  alice  ")).containsExactly(alice);

        UserService.MemberSummary summary = UserService.MemberSummary.from(alice, 2L);
        assertThat(summary.fullName()).isEqualTo("Alice Nguyen");
        assertThat(summary.savedCount()).isEqualTo(2L);
        assertThat(summary.toString()).doesNotContain("SECRET_BCRYPT_HASH");

        Tutorial normalized = new Tutorial();
        normalized.setEstimatedTime("   ");
        normalized.setAudioPreviewUrl("  /audio/yue_xia_xiang_si.mp3  ");
        assertThat(normalized.getEstimatedTime()).isNull();
        assertThat(normalized.getAudioPreviewUrl()).isEqualTo("/audio/yue_xia_xiang_si.mp3");

        User bob = sampleMember(2L, "Bob Tran", "bob_t", "bob@example.com", LocalDateTime.now().minusDays(1));
        List<UserService.MemberSummary> sorted = UserService.summarizeAndSort(
                List.of(alice, bob), Map.of(1L, 2L), "with-favorites", "oldest");
        assertThat(sorted).extracting(UserService.MemberSummary::username).containsExactly("alice_n");
        assertThat(UserService.normalizeMemberSort("invalid")).isEqualTo("newest");
    }

    private User sampleMember(Long id, String fullName, String username, String email, LocalDateTime createdAt) {
        User u = new User();
        ReflectionTestUtils.setField(u, "id", id);
        u.setFullName(fullName);
        u.setUsername(username);
        u.setEmail(email);
        u.setPasswordHash("$2a$10$SECRET_BCRYPT_HASH_VALUE");
        u.setCreatedAt(createdAt);
        return u;
    }
}
