package com.aicreator.aihub;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.aicreator.aihub.config.AdminInitializer;
import com.aicreator.aihub.model.AiDeal;
import com.aicreator.aihub.model.Tutorial;
import com.aicreator.aihub.model.User;
import com.aicreator.aihub.repository.AdminRepository;
import com.aicreator.aihub.repository.AiDealRepository;
import com.aicreator.aihub.repository.TutorialRepository;
import com.aicreator.aihub.repository.UserRepository;
import com.aicreator.aihub.service.AiDealService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@EnabledIfEnvironmentVariable(named = "AIHUB_TEST_MYSQL", matches = "(?i)true")
@SpringBootTest(properties = {"spring.jpa.hibernate.ddl-auto=update", "spring.jpa.show-sql=false",
        "aihub.admin-bootstrap=false", "aihub.seed-samples=false", "aihub.deal-backfill=false",
        "aihub.featured-backfill=false", "aihub.tutorial02-backfill=false"})
@AutoConfigureMockMvc
@Transactional
class MySqlCrudTests {
    @Autowired MockMvc mvc;
    @Autowired EntityManager entityManager;
    @Autowired JdbcTemplate jdbc;
    @Autowired TutorialRepository tutorials;
    @Autowired AiDealRepository deals;
    @Autowired AiDealService dealService;
    @Autowired AdminRepository admins;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;

    @DynamicPropertySource
    static void useDedicatedSchema(DynamicPropertyRegistry registry) {
        String port = System.getenv().getOrDefault("AIHUB_TEST_DB_PORT", "3306");
        int portNumber = Integer.parseInt(port);
        if (portNumber < 1 || portNumber > 65535) {
            throw new IllegalArgumentException("Invalid AIHUB_TEST_DB_PORT.");
        }
        String password = System.getenv("AIHUB_TEST_DB_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Set AIHUB_TEST_DB_PASSWORD for the dedicated test account.");
        }
        registry.add("spring.datasource.url", () -> "jdbc:mysql://127.0.0.1:" + portNumber + "/ai_hub_test");
        registry.add("spring.datasource.username", () -> "aihub_test_user");
        registry.add("spring.datasource.password", () -> password);
    }

    @BeforeEach
    void verifyIsolationBeforeAnyWrite() {
        assertThat(jdbc.queryForObject("SELECT DATABASE()", String.class)).isEqualTo("ai_hub_test");
        assertThat(jdbc.queryForObject("SELECT CURRENT_USER()", String.class)).startsWith("aihub_test_user@");
        assertThat(jdbc.queryForObject("SELECT VERSION()", String.class)).startsWith("8.");
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void tutorialCrudPersistsFieldsAndFeedsPublicPages() throws Exception {
        String title = "QA " + UUID.randomUUID();
        String video = "https://www.youtube.com/embed/Ab123456789";
        mvc.perform(post("/admin/tutorials/new").with(csrf()).param("title", title)
                        .param("category", "Music AI").param("toolsUsed", "Sample guitar")
                        .param("stepsContent", "Compose music\n\nExport audio").param("promptText", "Acoustic music")
                        .param("videoEmbedUrl", video))
                .andExpect(redirectedUrl("/admin/tutorials")).andExpect(flash().attributeExists("success"));
        flushAndReload();
        var matches = tutorials.search(title.toLowerCase(), "Music AI");
        assertThat(matches).hasSize(1);
        Tutorial saved = matches.getFirst();
        var createdAt = saved.getCreatedAt();
        assertThat(createdAt).isNotNull();
        assertThat(tutorials.search(title, "Video AI")).isEmpty();
        mvc.perform(get("/").param("search", title).param("category", "Music AI"))
                .andExpect(content().string(containsString(title)));
        mvc.perform(get("/tutorials/" + saved.getId())).andExpect(status().isOk())
                .andExpect(model().attribute("steps", java.util.List.of("Compose music", "Export audio")))
                .andExpect(content().string(containsString("https://www.youtube-nocookie.com/embed/Ab123456789")))
                .andExpect(content().string(containsString("Acoustic music")));
        mvc.perform(get("/admin/tutorials")).andExpect(content().string(containsString(title)));
        String url = "/admin/tutorials/" + saved.getId();
        mvc.perform(get(url + "/edit")).andExpect(status().isOk()).andExpect(content().string(containsString(title)));
        mvc.perform(post(url + "/edit").with(csrf()).param("title", title + " edited")
                        .param("category", "Video AI").param("toolsUsed", "Sample video")
                        .param("stepsContent", "Export video").param("promptText", "Mountain scene")
                        .param("videoEmbedUrl", video))
                .andExpect(redirectedUrl("/admin/tutorials"));
        flushAndReload();
        Tutorial changed = tutorials.findById(saved.getId()).orElseThrow();
        assertThat(changed.getTitle()).isEqualTo(title + " edited");
        assertThat(changed.getCreatedAt()).isEqualTo(createdAt);
        assertThat(tutorials.search(title, "Music AI")).isEmpty();
        mvc.perform(post(url + "/delete").with(csrf())).andExpect(redirectedUrl("/admin/tutorials"));
        flushAndReload();
        assertThat(tutorials.findById(saved.getId())).isEmpty();
        mvc.perform(get("/tutorials/" + saved.getId())).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void featuredTutorialPinningCombinedCategoryAndLocalVideoPersistInMySql() throws Exception {
        String tag = "QA-FEAT-" + UUID.randomUUID().toString().substring(0, 6);
        mvc.perform(post("/admin/tutorials/new").with(csrf())
                        .param("title", tag + " Standard")
                        .param("category", "Video AI")
                        .param("toolsUsed", "Google Flow")
                        .param("stepsContent", "Generate clip")
                        .param("promptText", "Standard prompt")
                        .param("videoEmbedUrl", "https://www.youtube.com/embed/Ab123456789"))
                .andExpect(redirectedUrl("/admin/tutorials"));
        mvc.perform(post("/admin/tutorials/new").with(csrf())
                        .param("title", tag + " Featured Combo")
                        .param("category", "Music AI / Video AI")
                        .param("description", "Combo workflow description.")
                        .param("difficulty", "Beginner")
                        .param("duration", "4:05")
                        .param("thumbnailUrl", "/images/tutorials/ai-combo-music-video-thumbnail.png")
                        .param("toolsUsed", "ChatGPT, Google Antigravity, Google Flow")
                        .param("stepsContent", "Create prompt\nGenerate clips")
                        .param("promptText", "Combo prompt")
                        .param("videoEmbedUrl", "/videos/AI_Combo_Music_Video_Beginners_Guide.mp4")
                        .param("featured", "true"))
                .andExpect(redirectedUrl("/admin/tutorials"));
        flushAndReload();

        List<Tutorial> all = tutorials.search(tag, "");
        assertThat(all).hasSize(2);
        assertThat(all.getFirst().getTitle()).isEqualTo(tag + " Featured Combo");
        assertThat(all.getFirst().isFeaturedTutorial()).isTrue();
        assertThat(all.getFirst().getPinnedAt()).isNotNull();

        assertThat(tutorials.search(tag, "Music AI")).extracting(Tutorial::getTitle)
                .containsExactly(tag + " Featured Combo");
        assertThat(tutorials.search(tag, "Video AI")).extracting(Tutorial::getTitle)
                .containsExactly(tag + " Featured Combo", tag + " Standard");

        long featuredId = all.getFirst().getId();
        mvc.perform(get("/tutorials/" + featuredId))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/videos/AI_Combo_Music_Video_Beginners_Guide.mp4")))
                .andExpect(content().string(containsString("Beginner")))
                .andExpect(content().string(containsString("4:05")));

        mvc.perform(post("/admin/tutorials/" + featuredId + "/pin").with(csrf()))
                .andExpect(redirectedUrl("/admin/tutorials"));
        flushAndReload();
        assertThat(tutorials.findById(featuredId).orElseThrow().isFeaturedTutorial()).isFalse();

        mvc.perform(post("/admin/tutorials/" + featuredId + "/pin").with(csrf()))
                .andExpect(redirectedUrl("/admin/tutorials"));
        flushAndReload();
        assertThat(tutorials.findById(featuredId).orElseThrow().isFeaturedTutorial()).isTrue();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void dealCrudDistinguishesUnknownFreeAndPaidUsdPrices() throws Exception {
        String name = "QA " + UUID.randomUUID();
        mvc.perform(post("/admin/deals/new").with(csrf()).param("toolName", name).param("category", "Voice")
                        .param("logoUrl", "/images/logos/elevenlabs.svg")
                        .param("freeAccessType", "FREE_CREDITS")
                        .param("hasFreeTrial", "true")
                        .param("hasStudentOffer", "true")
                        .param("studentOfferDetails", "Verified student discount.")
                        .param("freeLimitations", "10,000 credits/month limit.")
                        .param("freeMethod", "Check the plan on the official site.").param("cheapestPrice", "")
                        .param("optionalPaidPrice", "From $5/month (billed annually) or $6/month Starter")
                        .param("dealLink", "https://example.org/plans")
                        .param("lastVerifiedDate", "2026-12-08"))
                .andExpect(redirectedUrl("/admin/deals"));
        flushAndReload();
        var matches = deals.search(name.toLowerCase(), "Voice");
        assertThat(matches).hasSize(1);
        AiDeal deal = matches.getFirst();
        assertThat(deal.getCheapestPrice()).isNull();
        assertThat(deal.getLogoUrl()).isEqualTo("/images/logos/elevenlabs.svg");
        assertThat(deal.getFreeAccessType()).isEqualTo("FREE_CREDITS");
        assertThat(deal.isFreeTrialAvailable()).isTrue();
        assertThat(deal.isStudentOfferAvailable()).isTrue();
        assertThat(deal.getFreeLimitations()).isEqualTo("10,000 credits/month limit.");
        assertThat(deal.getOptionalPaidPrice()).isEqualTo("From $5/month (billed annually) or $6/month Starter");
        assertThat(deal.getLastVerifiedDate()).isEqualTo(LocalDate.of(2026, 12, 8));
        assertThat(deals.search(name, "Video")).isEmpty();
        mvc.perform(get("/deals").param("search", name).param("category", "Voice").param("pricing", "student-offers"))
                .andExpect(content().string(containsString(name)))
                .andExpect(content().string(containsString("Free · $0.00")))
                .andExpect(content().string(containsString("Get Free Access")))
                .andExpect(content().string(containsString("Optional Paid Upgrade")))
                .andExpect(content().string(not(containsString("VND"))));
        mvc.perform(get("/admin/deals")).andExpect(content().string(containsString(name)));
        String url = "/admin/deals/" + deal.getId();
        mvc.perform(get(url + "/edit")).andExpect(status().isOk()).andExpect(content().string(containsString(name)));
        for (String price : java.util.List.of("0", "9.99", "19.99")) {
            mvc.perform(post(url + "/edit").with(csrf()).param("toolName", name).param("category", "Music")
                            .param("freeAccessType", "FREE_FOREVER")
                            .param("freeMethod", "Check the provider’s terms.").param("cheapestPrice", price)
                            .param("dealLink", "https://example.org/pricing"))
                    .andExpect(redirectedUrl("/admin/deals"));
            flushAndReload();
            assertThat(deals.findById(deal.getId()).orElseThrow().getCheapestPrice())
                    .isEqualByComparingTo(new BigDecimal(price));
        }
        assertThat(deals.search(name, "Voice")).isEmpty();
        mvc.perform(post(url + "/delete").with(csrf())).andExpect(redirectedUrl("/admin/deals"));
        flushAndReload();
        assertThat(deals.findById(deal.getId())).isEmpty();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void pricingFiltersAndFreeFirstFeaturedOrderingWorkInMySql() {
        String tag = "QA-PF-" + UUID.randomUUID().toString().substring(0, 6);
        AiDeal paidOnly = new AiDeal();
        paidOnly.setToolName(tag + " Alpha Paid");
        paidOnly.setCategory("Video");
        paidOnly.setFreeAccessType("PAID_ONLY");
        paidOnly.setFreeMethod("Paid subscription only.");
        paidOnly.setCheapestPrice(new BigDecimal("29.99"));
        paidOnly.setDealLink("https://example.org/paid");

        AiDeal freeForever = new AiDeal();
        freeForever.setToolName(tag + " Beta Forever");
        freeForever.setCategory("Music");
        freeForever.setFreeAccessType("FREE_FOREVER");
        freeForever.setFreeMethod("Free forever tier.");
        freeForever.setCheapestPrice(new BigDecimal("3.33"));
        freeForever.setDealLink("https://example.org/forever");

        AiDeal freeCreditsStudent = new AiDeal();
        freeCreditsStudent.setToolName(tag + " Gamma Credits");
        freeCreditsStudent.setCategory("Voice");
        freeCreditsStudent.setFreeAccessType("FREE_CREDITS");
        freeCreditsStudent.setHasFreeTrial(true);
        freeCreditsStudent.setHasStudentOffer(true);
        freeCreditsStudent.setStudentOfferDetails("Student deal.");
        freeCreditsStudent.setFreeMethod("Daily free credits.");
        freeCreditsStudent.setCheapestPrice(new BigDecimal("9.99"));
        freeCreditsStudent.setDealLink("https://example.org/credits");

        deals.saveAllAndFlush(List.of(paidOnly, freeForever, freeCreditsStudent));
        flushAndReload();

        assertThat(dealService.search(tag, "", "free-forever")).extracting(AiDeal::getToolName)
                .containsExactly(tag + " Beta Forever");
        assertThat(dealService.search(tag, "", "free-credits")).extracting(AiDeal::getToolName)
                .containsExactly(tag + " Gamma Credits");
        assertThat(dealService.search(tag, "", "free-trial")).extracting(AiDeal::getToolName)
                .containsExactly(tag + " Gamma Credits");
        assertThat(dealService.search(tag, "", "student-offers")).extracting(AiDeal::getToolName)
                .containsExactly(tag + " Gamma Credits");
        assertThat(dealService.search(tag, "", "cheapest-plans")).extracting(AiDeal::getToolName)
                .containsExactly(tag + " Beta Forever", tag + " Gamma Credits", tag + " Alpha Paid");

        // All Tools and featured() must prioritize free-access tools before PAID_ONLY
        List<AiDeal> allOrdered = dealService.search(tag, "", "");
        assertThat(allOrdered).hasSize(3);
        assertThat(allOrdered.getLast().getFreeAccessType()).isEqualTo("PAID_ONLY");

        List<AiDeal> featured = dealService.featured();
        assertThat(featured.getFirst().hasFreeAccess()).isTrue();
    }

    @Test
    void adminBootstrapHashesPasswordAndPreservesExistingAccount() {
        String username = "qa-" + UUID.randomUUID();
        String password = UUID.randomUUID().toString();
        assertThat(admins.count()).as("Use the dedicated test schema with an empty admins table").isZero();
        new AdminInitializer(admins, encoder, username, password).run(null);
        flushAndReload();
        String hash = admins.findByUsername(username).orElseThrow().getPasswordHash();
        assertThat(hash).isNotEqualTo(password);
        assertThat(encoder.matches(password, hash)).isTrue();
        new AdminInitializer(admins, encoder, username, UUID.randomUUID().toString()).run(null);
        assertThat(admins.count()).isEqualTo(1);
        assertThat(admins.findByUsername(username).orElseThrow().getPasswordHash()).isEqualTo(hash);
    }

    @Test
    void userRegistrationLoginAndProfilePersistInMySql() throws Exception {
        String username = "qa_user_" + UUID.randomUUID().toString().substring(0, 8);
        String email = username + "@example.com";
        String password = "QaUser1!" + UUID.randomUUID().toString().substring(0, 8);

        mvc.perform(post("/register").with(csrf())
                        .param("fullName", "Lê Kiểm Thử")
                        .param("username", username)
                        .param("email", email)
                        .param("password", password)
                        .param("confirmPassword", password))
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attributeExists("success"));
        flushAndReload();

        User saved = users.findByUsernameIgnoreCase(username).orElseThrow();
        assertThat(saved.getFullName()).isEqualTo("Lê Kiểm Thử");
        assertThat(saved.getEmail()).isEqualTo(email.toLowerCase());
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getPasswordHash()).isNotEqualTo(password);
        assertThat(encoder.matches(password, saved.getPasswordHash())).isTrue();

        // Duplicate username and email are rejected
        mvc.perform(post("/register").with(csrf())
                        .param("fullName", "Người Khác")
                        .param("username", username.toUpperCase())
                        .param("email", email.toUpperCase())
                        .param("password", password)
                        .param("confirmPassword", password))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrors("form", "username", "email"));

        // Authenticate via /login with email (without @WithMockUser overriding)
        var login = mvc.perform(post("/login").with(csrf())
                        .param("username", email)
                        .param("password", password))
                .andExpect(redirectedUrl("/"))
                .andReturn();
        var session = (org.springframework.mock.web.MockHttpSession) login.getRequest().getSession(false);

        mvc.perform(get("/profile").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Lê Kiểm Thử")))
                .andExpect(content().string(containsString(username)))
                .andExpect(content().string(containsString(email)))
                .andExpect(content().string(not(containsString(saved.getPasswordHash()))));

        mvc.perform(get("/admin").session(session)).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void featuredComboTutorialPersistsOrderCategoryMatchingAndPinToggle() throws Exception {
        String featuredTitle = "QA Featured " + UUID.randomUUID();
        String standardTitle = "QA Standard " + UUID.randomUUID();

        mvc.perform(post("/admin/tutorials/new").with(csrf())
                        .param("title", featuredTitle)
                        .param("category", "Music AI / Video AI")
                        .param("description", "Combined AI music video guide.")
                        .param("difficulty", "Beginner")
                        .param("duration", "3:45")
                        .param("thumbnailUrl", "/images/tutorials/ai-combo-music-video-thumbnail.png")
                        .param("videoEmbedUrl", "/videos/AI_Combo_Music_Video_Beginners_Guide.mp4")
                        .param("toolsUsed", "ChatGPT, Google Antigravity, Google Flow, YouTube, DistroKid")
                        .param("stepsContent", "Create prompt\nAssemble video")
                        .param("promptText", "Ancient Chinese fantasy landscape prompt")
                        .param("featured", "true"))
                .andExpect(redirectedUrl("/admin/tutorials"))
                .andExpect(flash().attributeExists("success"));

        mvc.perform(post("/admin/tutorials/new").with(csrf())
                        .param("title", standardTitle)
                        .param("category", "Video AI")
                        .param("videoEmbedUrl", "https://www.youtube.com/embed/Ab123456789")
                        .param("toolsUsed", "Runway")
                        .param("stepsContent", "Open Runway")
                        .param("promptText", "Mountain pan"))
                .andExpect(redirectedUrl("/admin/tutorials"));
        flushAndReload();

        Tutorial pinned = tutorials.findByTitle(featuredTitle).orElseThrow();
        assertThat(pinned.isFeaturedTutorial()).isTrue();
        assertThat(pinned.getPinnedAt()).isNotNull();
        assertThat(pinned.getDifficulty()).isEqualTo("Beginner");
        assertThat(pinned.getDuration()).isEqualTo("3:45");

        // Featured tutorial appears first in default order ahead of newer standard tutorials
        List<Tutorial> ordered = tutorials.search("", "");
        assertThat(ordered.getFirst().getTitle()).isEqualTo(featuredTitle);

        // Matches Music AI, Video AI, and Music AI / Video AI category filters
        assertThat(tutorials.search("Google Flow", "Music AI")).extracting(Tutorial::getTitle).contains(featuredTitle);
        assertThat(tutorials.search("Google Flow", "Video AI")).extracting(Tutorial::getTitle).contains(featuredTitle);
        assertThat(tutorials.search("Google Flow", "Music AI / Video AI")).extracting(Tutorial::getTitle).contains(featuredTitle);

        // Unpinning moves it behind newer standard tutorial; re-pinning restores it first
        mvc.perform(post("/admin/tutorials/" + pinned.getId() + "/pin").with(csrf()))
                .andExpect(redirectedUrl("/admin/tutorials"));
        flushAndReload();
        assertThat(tutorials.findById(pinned.getId()).orElseThrow().isFeaturedTutorial()).isFalse();
        assertThat(tutorials.search("QA ", "").getFirst().getTitle()).isEqualTo(standardTitle);

        mvc.perform(post("/admin/tutorials/" + pinned.getId() + "/pin").with(csrf()))
                .andExpect(redirectedUrl("/admin/tutorials"));
        flushAndReload();
        assertThat(tutorials.findById(pinned.getId()).orElseThrow().isFeaturedTutorial()).isTrue();
        assertThat(tutorials.search("QA ", "").getFirst().getTitle()).isEqualTo(featuredTitle);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void dualPinnedOrderAndFourteenDayNewBadgePersistInMySql() throws Exception {
        String firstTitle = "QA Pin 1 " + UUID.randomUUID();
        String secondTitle = "QA Pin 2 " + UUID.randomUUID();
        mvc.perform(post("/admin/tutorials/new").with(csrf())
                        .param("title", firstTitle)
                        .param("category", "Music AI / Video AI")
                        .param("videoEmbedUrl", "/videos/AI_Combo_Music_Video_Beginners_Guide.mp4")
                        .param("toolsUsed", "ChatGPT, Google Flow")
                        .param("stepsContent", "Step 1")
                        .param("promptText", "Prompt 1")
                        .param("featured", "true")
                        .param("pinOrder", "1"))
                .andExpect(redirectedUrl("/admin/tutorials"));
        mvc.perform(post("/admin/tutorials/new").with(csrf())
                        .param("title", secondTitle)
                        .param("category", "Music AI / Video AI")
                        .param("videoEmbedUrl", "/videos/Using_AI_Combo_to_Create_Chinese_Music_for_Beginners.mp4")
                        .param("audioPreviewUrl", "/audio/yue_xia_xiang_si.mp3")
                        .param("estimatedTime", "25–35 minutes")
                        .param("toolsUsed", "ChatGPT, Google Antigravity, Suno AI, YouTube, AI Hub")
                        .param("stepsContent", "Step 1")
                        .param("promptText", "Prompt 2")
                        .param("featured", "true")
                        .param("pinOrder", "2"))
                .andExpect(redirectedUrl("/admin/tutorials"));
        flushAndReload();

        Tutorial second = tutorials.findByTitle(secondTitle).orElseThrow();
        second.setPublishedAt(java.time.LocalDateTime.now().minusDays(3));
        tutorials.save(second);
        flushAndReload();

        List<Tutorial> ordered = tutorials.search("QA Pin ", "");
        assertThat(ordered).extracting(Tutorial::getTitle).containsExactly(firstTitle, secondTitle);
        Tutorial reloadedSecond = tutorials.findByTitle(secondTitle).orElseThrow();
        assertThat(reloadedSecond.isNewRelease()).isTrue();
        assertThat(reloadedSecond.getSafeAudioPreviewUrl()).isEqualTo("/audio/yue_xia_xiang_si.mp3");

        reloadedSecond.setPublishedAt(java.time.LocalDateTime.now().minusDays(15));
        tutorials.save(reloadedSecond);
        flushAndReload();
        assertThat(tutorials.findByTitle(secondTitle).orElseThrow().isNewRelease()).isFalse();
    }

    private void flushAndReload() {
        entityManager.flush();
        entityManager.clear();
    }
}
