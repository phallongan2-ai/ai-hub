package com.aicreator.aihub;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.aicreator.aihub.config.SecurityConfig;
import com.aicreator.aihub.model.Admin;
import com.aicreator.aihub.model.RegistrationForm;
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
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest
@Import(SecurityConfig.class)
class WebFlowTests {
    @Autowired MockMvc mvc;
    @Autowired PasswordEncoder encoder;
    @MockitoBean AdminRepository admins;
    @MockitoBean UserRepository users;
    @MockitoBean TutorialService tutorials;
    @MockitoBean AiDealService deals;
    @MockitoBean UserService userService;
    @MockitoBean FavoriteTutorialService favorites;

    @Test
    void publicPagesForwardBothFiltersAndRenderEmptyResults() throws Exception {
        mvc.perform(get("/").param("search", "Suno").param("category", "Music AI"))
                .andExpect(status().isOk()).andExpect(view().name("index"))
                .andExpect(header().string("X-Frame-Options", "SAMEORIGIN"))
                .andExpect(header().string("Referrer-Policy", "strict-origin-when-cross-origin"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("Permissions-Policy", "camera=(), microphone=(), geolocation=()"))
                .andExpect(header().string("Cross-Origin-Opener-Policy", "same-origin"))
                .andExpect(model().attribute("search", "Suno")).andExpect(model().attributeExists("featuredDeals"));
        verify(tutorials).search("Suno", "Music AI");
        mvc.perform(get("/").param("search", "  Suno  ").param("category", "InvalidCategory"))
                .andExpect(status().isOk()).andExpect(view().name("index"))
                .andExpect(model().attribute("search", "Suno"))
                .andExpect(model().attribute("category", ""));
        verify(tutorials).search("Suno", "");
        mvc.perform(get("/tutorials").param("search", "Flow").param("category", "Video AI"))
                .andExpect(status().isOk()).andExpect(view().name("tutorials"))
                .andExpect(model().attribute("search", "Flow")).andExpect(model().attribute("category", "Video AI"));
        verify(tutorials).findPage("Flow", "Video AI", "", "newest", 1, TutorialService.DEFAULT_PAGE_SIZE);
        mvc.perform(get("/deals").param("search", "demo").param("category", "Voice"))
                .andExpect(status().isOk()).andExpect(view().name("deals"))
                .andExpect(model().attribute("category", "Voice"))
                .andExpect(model().attribute("pricing", ""))
                .andExpect(model().attributeExists("pricingFilters"));
        verify(deals).findPage("demo", "Voice", "", "recommended", 1, AiDealService.DEFAULT_PAGE_SIZE);

        mvc.perform(get("/deals").param("search", "Flow").param("category", "Video AI").param("pricing", "student-offers"))
                .andExpect(status().isOk()).andExpect(view().name("deals"))
                .andExpect(model().attribute("category", "Video"))
                .andExpect(model().attribute("pricing", "student-offers"));
        verify(deals).findPage("Flow", "Video", "student-offers", "recommended", 1, AiDealService.DEFAULT_PAGE_SIZE);
    }

    @Test
    void missingTutorialAndAdminRecordReturnNotFound() throws Exception {
        when(tutorials.get(100)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));
        when(deals.get(100)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));
        mvc.perform(get("/tutorials/100")).andExpect(status().isNotFound());
        mvc.perform(get("/tutorials/not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("status", 400))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Invalid request")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Browse tutorials")));
        mvc.perform(get("/deals").param("page", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("error"));
        mvc.perform(get("/admin/deals/100/edit").with(user("reviewer").roles("ADMIN")))
                .andExpect(status().isNotFound());
    }

    @Test
    void anonymousVisitorsAreDirectedToLoginAndCannotMutateData() throws Exception {
        mvc.perform(get("/admin")).andExpect(redirectedUrl("http://localhost/admin/login"));
        mvc.perform(get("/admin/tutorials/new")).andExpect(redirectedUrl("http://localhost/admin/login"));
        mvc.perform(post("/admin/deals/1/delete").with(csrf()))
                .andExpect(redirectedUrl("http://localhost/admin/login"));
        verifyNoInteractions(deals, tutorials);
    }

    @Test
    void loginVerifiesBcryptAndLogoutInvalidatesSession() throws Exception {
        String password = UUID.randomUUID().toString();
        Admin admin = new Admin();
        admin.setUsername("reviewer");
        admin.setPasswordHash(encoder.encode(password));
        when(admins.findByUsername("reviewer")).thenReturn(Optional.of(admin));
        mvc.perform(get("/admin/login")).andExpect(status().isOk());
        mvc.perform(post("/admin/login").with(csrf()).param("username", "reviewer").param("password", ""))
                .andExpect(redirectedUrl("/admin/login?error")).andExpect(unauthenticated());
        var login = mvc.perform(post("/admin/login").with(csrf()).param("username", "reviewer").param("password", password))
                .andExpect(redirectedUrl("/admin")).andExpect(authenticated().withRoles("ADMIN")).andReturn();
        var session = (org.springframework.mock.web.MockHttpSession) login.getRequest().getSession(false);
        mvc.perform(get("/admin").session(session)).andExpect(status().isOk());
        mvc.perform(post("/admin/logout").session(session).with(csrf()))
                .andExpect(redirectedUrl("/admin/login?logout")).andExpect(unauthenticated());
        org.assertj.core.api.Assertions.assertThat(session.isInvalid()).isTrue();
    }

    @Test
    void deletionRequiresPostAndCsrf() throws Exception {
        mvc.perform(get("/admin/deals/9/delete").with(user("reviewer").roles("ADMIN")))
                .andExpect(status().isMethodNotAllowed());
        mvc.perform(post("/admin/deals/9/delete").with(user("reviewer").roles("ADMIN")))
                .andExpect(status().isForbidden());
        verifyNoInteractions(deals);
    }

    @Test
    void tutorialPinRequiresAdminAndCsrf() throws Exception {
        mvc.perform(post("/admin/tutorials/1/pin").with(csrf()))
                .andExpect(redirectedUrl("http://localhost/admin/login"));
        mvc.perform(post("/admin/tutorials/1/pin").with(user("member").roles("USER")).with(csrf()))
                .andExpect(status().isForbidden());
        mvc.perform(post("/admin/tutorials/1/pin").with(user("reviewer").roles("ADMIN")))
                .andExpect(status().isForbidden());
        verifyNoInteractions(tutorials);

        when(tutorials.toggleFeatured(1L)).thenReturn(true);
        mvc.perform(post("/admin/tutorials/1/pin").with(user("reviewer").roles("ADMIN")).with(csrf()))
                .andExpect(redirectedUrl("/admin/tutorials"))
                .andExpect(flash().attribute("success", "Tutorial pinned as featured."));
        verify(tutorials).toggleFeatured(1L);
    }

    @Test
    void invalidTutorialDisplaysFieldErrors() throws Exception {
        mvc.perform(post("/admin/tutorials/new").with(user("reviewer").roles("ADMIN")).with(csrf())
                        .param("category", "Voice")
                        .param("videoEmbedUrl", "https://example.com/")
                        .param("audioPreviewUrl", "/audio/../secret.mp3")
                        .param("pinOrder", "0"))
                .andExpect(status().isOk()).andExpect(view().name("admin/tutorial-form"))
                .andExpect(model().attributeHasFieldErrors("tutorial", "title", "category", "videoEmbedUrl",
                        "audioPreviewUrl", "pinOrder", "toolsUsed", "stepsContent", "promptText"));
        verifyNoInteractions(tutorials);
    }

    @Test
    void invalidDealDisplaysFieldErrors() throws Exception {
        mvc.perform(post("/admin/deals/new").with(user("reviewer").roles("ADMIN")).with(csrf())
                        .param("category", "Video AI").param("cheapestPrice", "-1")
                        .param("dealLink", "broken").param("logoUrl", "javascript:alert(1)")
                        .param("lastVerifiedDate", "not-a-date"))
                .andExpect(status().isOk()).andExpect(view().name("admin/deal-form"))
                .andExpect(model().attributeHasFieldErrors("deal", "toolName", "category", "cheapestPrice",
                        "freeMethod", "dealLink", "logoUrl", "lastVerifiedDate"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("YYYY-MM-DD")));
        verifyNoInteractions(deals);
    }

    @Test
    void registerValidatesInputDuplicatesAndPasswordMatch() throws Exception {
        mvc.perform(get("/register")).andExpect(status().isOk()).andExpect(view().name("register"));
        when(userService.validatePasswordStrength("Weak1")).thenReturn("Use at least 8 characters and at most 72 UTF-8 bytes for your password.");
        when(userService.isUsernameTaken("taken_user")).thenReturn(true);
        when(userService.isEmailTaken("taken@example.com")).thenReturn(true);

        mvc.perform(post("/register").with(csrf())
                        .param("fullName", "A")
                        .param("username", "taken_user")
                        .param("email", "taken@example.com")
                        .param("password", "Weak1")
                        .param("confirmPassword", "Other1"))
                .andExpect(status().isOk()).andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrors("form", "fullName", "username", "email",
                        "password", "confirmPassword"));

        when(userService.validatePasswordStrength("StrongPass1!")).thenReturn(null);
        when(userService.isUsernameTaken("new_member")).thenReturn(false);
        when(userService.isEmailTaken("new_member@example.com")).thenReturn(false);

        mvc.perform(post("/register").with(csrf())
                        .param("fullName", "Nguyễn Văn A")
                        .param("username", "new_member")
                        .param("email", "new_member@example.com")
                        .param("password", "StrongPass1!")
                        .param("confirmPassword", "StrongPass1!"))
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attributeExists("success"));
        verify(userService).register(any(RegistrationForm.class));
    }

    @Test
    void normalUserLoginLogoutProfileAndAdminIsolation() throws Exception {
        String rawPassword = UUID.randomUUID() + "Aa1!";
        User member = new User();
        member.setFullName("Trần Thị B");
        member.setUsername("member_b");
        member.setEmail("member_b@example.com");
        member.setPasswordHash(encoder.encode(rawPassword));
        when(users.findByUsernameIgnoreCase("member_b@example.com")).thenReturn(Optional.empty());
        when(users.findByEmailIgnoreCase("member_b@example.com")).thenReturn(Optional.of(member));
        when(userService.findByUsername("member_b")).thenReturn(Optional.of(member));
        when(admins.findByUsername("member_b")).thenReturn(Optional.empty());

        mvc.perform(get("/profile")).andExpect(redirectedUrl("http://localhost/login"));
        mvc.perform(get("/login")).andExpect(status().isOk()).andExpect(view().name("login"));

        // Normal user cannot log into /admin/login
        mvc.perform(post("/admin/login").with(csrf())
                        .param("username", "member_b").param("password", rawPassword))
                .andExpect(redirectedUrl("/admin/login?error")).andExpect(unauthenticated());

        // Normal user logs into /login using email
        var login = mvc.perform(post("/login").with(csrf())
                        .param("username", "member_b@example.com").param("password", rawPassword))
                .andExpect(redirectedUrl("/")).andExpect(authenticated().withRoles("USER")).andReturn();
        var session = (org.springframework.mock.web.MockHttpSession) login.getRequest().getSession(false);

        mvc.perform(get("/profile").session(session)).andExpect(status().isOk())
                .andExpect(view().name("profile"))
                .andExpect(model().attribute("profileUsername", "member_b"))
                .andExpect(model().attribute("profileEmail", "member_b@example.com"));

        // ROLE_USER is forbidden from /admin routes
        mvc.perform(get("/admin").session(session)).andExpect(status().isForbidden());
        mvc.perform(get("/admin/tutorials/new").session(session)).andExpect(status().isForbidden());
        mvc.perform(post("/admin/deals/1/delete").session(session).with(csrf())).andExpect(status().isForbidden());

        mvc.perform(post("/logout").session(session).with(csrf()))
                .andExpect(redirectedUrl("/login?logout")).andExpect(unauthenticated());
        org.assertj.core.api.Assertions.assertThat(session.isInvalid()).isTrue();
    }

    @Test
    void tutorialsListingLocalVideoAndAdminPinAuthorizationWork() throws Exception {
        Tutorial featured = new Tutorial();
        featured.setTitle("AI Combo Guide");
        featured.setCategory("Music AI / Video AI");
        featured.setDescription("Build an AI music video.");
        featured.setDifficulty("Beginner");
        featured.setDuration("3:45");
        featured.setThumbnailUrl("/images/tutorials/ai-combo-music-video-thumbnail.png");
        featured.setVideoEmbedUrl("/videos/AI_Combo_Music_Video_Beginners_Guide.mp4");
        featured.setToolsUsed("ChatGPT, Google Antigravity, Google Flow");
        featured.setPromptText("Prompt");
        featured.setStepsContent("Step 1");
        featured.setFeatured(true);
        featured.setCreatedAt(LocalDateTime.now());
        when(tutorials.findPage("", "", "", "newest", 1, TutorialService.DEFAULT_PAGE_SIZE))
                .thenReturn(new PageImpl<>(List.of(featured), PageRequest.of(0, TutorialService.DEFAULT_PAGE_SIZE), 1));
        when(tutorials.get(42L)).thenReturn(featured);
        when(tutorials.toggleFeatured(42L)).thenReturn(false);

        mvc.perform(get("/tutorials"))
                .andExpect(status().isOk())
                .andExpect(view().name("tutorials"))
                .andExpect(model().attributeExists("tutorials"));

        boolean bundledLocalVideo = new org.springframework.core.io.ClassPathResource(
                "static/videos/AI_Combo_Music_Video_Beginners_Guide.mp4").exists();
        var detailResult = mvc.perform(get("/tutorials/42"))
                .andExpect(status().isOk())
                .andExpect(view().name("detail"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Featured")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Beginner")));
        if (bundledLocalVideo) {
            detailResult
                    .andExpect(model().attribute("localVideoUrl", "/videos/AI_Combo_Music_Video_Beginners_Guide.mp4"))
                    .andExpect(model().attribute("localVideoMissing", false))
                    .andExpect(content().string(org.hamcrest.Matchers.containsString("<video")));
        } else {
            detailResult
                    .andExpect(model().attribute("localVideoUrl", org.hamcrest.Matchers.nullValue()))
                    .andExpect(model().attribute("localVideoMissing", true))
                    .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("<video"))))
                    .andExpect(content().string(org.hamcrest.Matchers.containsString("Local demo video file not bundled in Git")));
        }

        Tutorial missingVideo = new Tutorial();
        missingVideo.setTitle("Missing Local Video Guide");
        missingVideo.setCategory("Video AI");
        missingVideo.setThumbnailUrl("/images/tutorials/music-video-chorus.webp");
        missingVideo.setVideoEmbedUrl("/videos/not-present-in-repo.mp4");
        missingVideo.setToolsUsed("ChatGPT, Google Flow");
        missingVideo.setPromptText("Prompt");
        missingVideo.setStepsContent("Step 1");
        missingVideo.setCreatedAt(LocalDateTime.now());
        when(tutorials.get(43L)).thenReturn(missingVideo);

        mvc.perform(get("/tutorials/43"))
                .andExpect(status().isOk())
                .andExpect(view().name("detail"))
                .andExpect(model().attribute("localVideoUrl", org.hamcrest.Matchers.nullValue()))
                .andExpect(model().attribute("localVideoMissing", true))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("<video"))))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Local demo video file not bundled in Git")));

        mvc.perform(post("/admin/tutorials/42/pin").with(csrf()))
                .andExpect(redirectedUrl("http://localhost/admin/login"));
        mvc.perform(post("/admin/tutorials/42/pin").with(user("member").roles("USER")).with(csrf()))
                .andExpect(status().isForbidden());
        mvc.perform(post("/admin/tutorials/42/pin").with(user("reviewer").roles("ADMIN")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/admin/tutorials/42/pin").with(user("reviewer").roles("ADMIN")).with(csrf()))
                .andExpect(redirectedUrl("/admin/tutorials"))
                .andExpect(flash().attributeExists("success"));
        verify(tutorials).toggleFeatured(42L);
    }

    @Test
    void homePinsBothTutorialsInOrderAndTutorial02RendersRichGuide() throws Exception {
        Tutorial first = com.aicreator.aihub.config.FeaturedTutorialCatalog.create();
        Tutorial second = com.aicreator.aihub.config.Tutorial02Catalog.create();
        org.springframework.test.util.ReflectionTestUtils.setField(first, "id", 8L);
        org.springframework.test.util.ReflectionTestUtils.setField(second, "id", 9L);
        first.setCreatedAt(LocalDateTime.now().minusDays(6));
        second.setCreatedAt(LocalDateTime.now());

        when(tutorials.search("", "")).thenReturn(List.of(first, second));
        when(tutorials.get(9L)).thenReturn(second);

        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Pinned #01")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Pinned #02")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Using AI Combo to Create Chinese Music for Beginners")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString(">NEW<")));

        mvc.perform(get("/tutorials/9"))
                .andExpect(status().isOk())
                .andExpect(view().name("detail"))
                .andExpect(model().attribute("audioPreviewUrl", "/audio/yue_xia_xiang_si.mp3"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Video Chapters")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("https://antigravity.google.com/remote")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Open Google Flow")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Completion Checklist")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Generate Chinese lyrics &amp; style prompt in ChatGPT")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Copy Lyrics")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("月下相思")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Free vs. Paid Features")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("9-step practice guide")))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("11-step practice guide"))))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Common Mistakes &amp; Solutions")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Frequently Asked Questions")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Previous Tutorial")));
    }

    @Test
    void tutorialDetailStripsLeadingStepNumbersWithoutBreakingInlineNumbers() throws Exception {
        Tutorial featured = com.aicreator.aihub.config.FeaturedTutorialCatalog.create();
        org.springframework.test.util.ReflectionTestUtils.setField(featured, "id", 8L);
        featured.setCreatedAt(LocalDateTime.now());
        when(tutorials.get(8L)).thenReturn(featured);

        mvc.perform(get("/tutorials/8"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("steps", List.of(
                        "Create your prompt using ChatGPT.",
                        "Copy and paste the prompt into Antigravity.",
                        "Use Antigravity to control Google Flow.",
                        "Generate cinematic video clips.",
                        "Assemble the final music video.",
                        "Prepare the video for YouTube or the original audio for music distribution.")));

        Tutorial legacy = new Tutorial();
        legacy.setTitle("Legacy numbered tutorial");
        legacy.setCategory("Video AI");
        legacy.setToolsUsed("ChatGPT");
        legacy.setVideoEmbedUrl("https://www.youtube.com/embed/Ab123456789");
        legacy.setPromptText("Write a 10-second prompt.");
        legacy.setStepsContent("1. Open ChatGPT\n2) Prepare 4 clips in 1080p");
        legacy.setCreatedAt(LocalDateTime.now());
        when(tutorials.get(99L)).thenReturn(legacy);

        mvc.perform(get("/tutorials/99"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("steps", List.of(
                        "Open ChatGPT",
                        "Prepare 4 clips in 1080p")));
    }
}
