package com.aicreator.aihub;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.aicreator.aihub.config.SecurityConfig;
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
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest
@Import(SecurityConfig.class)
class AccessibilityViewTests {

    @Autowired MockMvc mvc;
    @MockitoBean AdminRepository admins;
    @MockitoBean UserRepository users;
    @MockitoBean TutorialService tutorials;
    @MockitoBean AiDealService deals;
    @MockitoBean UserService userService;
    @MockitoBean FavoriteTutorialService favorites;

    @Test
    void publicPagesIncludeLangSkipLinkAriaCurrentSemanticTimeAndModalRoles() throws Exception {
        Tutorial card = new Tutorial();
        ReflectionTestUtils.setField(card, "id", 1L);
        card.setTitle("Accessible Tutorial");
        card.setCategory("Video AI");
        card.setToolsUsed("ChatGPT, CapCut");
        card.setVideoEmbedUrl("https://www.youtube.com/embed/bUXcEHiaJ6M");
        card.setPromptText("Prompt");
        card.setStepsContent("Step 1");
        card.setCreatedAt(LocalDateTime.of(2026, 12, 8, 12, 0));

        when(tutorials.search("", "")).thenReturn(List.of(card));
        when(tutorials.findPage("", "", "", "newest", 1, TutorialService.DEFAULT_PAGE_SIZE))
                .thenReturn(new PageImpl<>(List.of(card), PageRequest.of(0, 3), 1));
        when(deals.featured()).thenReturn(List.of());
        when(deals.findPage("", "", "", "recommended", 1, AiDealService.DEFAULT_PAGE_SIZE))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 6), 0));

        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("lang=\"en\"")))
                .andExpect(content().string(containsString("href=\"#main\"")))
                .andExpect(content().string(containsString("aria-current=\"page\"")))
                .andExpect(content().string(containsString("aria-current=\"true\"")))
                .andExpect(content().string(containsString("<time")))
                .andExpect(content().string(containsString("tabindex=\"-1\" aria-hidden=\"true\"")));

        mvc.perform(get("/deals"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("role=\"dialog\"")))
                .andExpect(content().string(containsString("aria-modal=\"true\"")))
                .andExpect(content().string(containsString("aria-current=\"page\"")));
    }

    @Test
    void invalidRegistrationAndAdminFormsWireAriaInvalidAndAriaDescribedBy() throws Exception {
        mvc.perform(post("/register").with(csrf())
                        .param("fullName", "A")
                        .param("username", "bad user")
                        .param("email", "broken")
                        .param("password", "weak")
                        .param("confirmPassword", "diff"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("aria-invalid=\"true\"")))
                .andExpect(content().string(containsString("aria-describedby=\"fullName-error\"")))
                .andExpect(content().string(containsString("id=\"fullName-error\"")));

        mvc.perform(post("/admin/tutorials/new").with(user("admin").roles("ADMIN")).with(csrf())
                        .param("category", "Invalid"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("aria-invalid=\"true\"")))
                .andExpect(content().string(containsString("aria-describedby=\"title-error\"")));

        User member = new User();
        ReflectionTestUtils.setField(member, "id", 1L);
        member.setFullName("Alice");
        member.setUsername("alice");
        member.setEmail("alice@example.com");
        when(userService.findByUsername("alice")).thenReturn(Optional.of(member));
        when(favorites.countSavedByUserId()).thenReturn(Map.of());
        when(userService.findRecentMembers()).thenReturn(List.of());

        mvc.perform(get("/admin").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("aria-label=\"Admin navigation\"")))
                .andExpect(content().string(containsString("aria-current=\"page\"")))
                .andExpect(content().string(not(containsString("aria-hidden=\"true\" href="))));
    }
}
