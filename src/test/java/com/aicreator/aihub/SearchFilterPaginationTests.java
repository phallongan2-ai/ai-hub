package com.aicreator.aihub;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.aicreator.aihub.config.SecurityConfig;
import com.aicreator.aihub.model.AiDeal;
import com.aicreator.aihub.model.Tutorial;
import com.aicreator.aihub.repository.AdminRepository;
import com.aicreator.aihub.repository.AiDealRepository;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest
@Import(SecurityConfig.class)
class SearchFilterPaginationTests {
    @Autowired MockMvc mvc;
    @MockitoBean AdminRepository admins;
    @MockitoBean UserRepository users;
    @MockitoBean TutorialService tutorials;
    @MockitoBean AiDealService deals;
    @MockitoBean UserService userService;
    @MockitoBean FavoriteTutorialService favorites;

    @Test
    void tutorialServiceValidatesSortClampsPagesAndListsUniqueSortedTools() {
        TutorialRepository tutRepo = mock(TutorialRepository.class);
        FavoriteTutorialRepository favRepo = mock(FavoriteTutorialRepository.class);
        TutorialService service = new TutorialService(tutRepo, favRepo);

        when(tutRepo.findAllToolsUsed()).thenReturn(List.of(
                "ChatGPT, Google Flow, CapCut",
                "chatgpt, Suno, Moises"
        ));
        assertThat(service.listAvailableTools()).containsExactly("CapCut", "ChatGPT", "Google Flow", "Moises", "Suno");

        assertThat(TutorialService.normalizeSort("OLDEST")).isEqualTo("oldest");
        assertThat(TutorialService.normalizeSort("title-asc")).isEqualTo("title-asc");
        assertThat(TutorialService.normalizeSort("title; DROP TABLE tutorials--")).isEqualTo("newest");
        assertThat(TutorialService.normalizeCategory("InvalidCategory")).isEmpty();

        Tutorial sample = sampleTutorial(1L, "Music Video Guide");
        Page<Tutorial> pageOne = new PageImpl<>(List.of(sample), PageRequest.of(0, 3), 6);
        Page<Tutorial> pageTwo = new PageImpl<>(List.of(sample), PageRequest.of(1, 3), 6);
        when(tutRepo.findFilteredByTitleAsc(eq("suno"), eq("Music AI"), eq("Suno"), eq(PageRequest.of(4, 3))))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(4, 3), 6));
        when(tutRepo.findFilteredByTitleAsc(eq("suno"), eq("Music AI"), eq("Suno"), eq(PageRequest.of(1, 3))))
                .thenReturn(pageTwo);

        Page<Tutorial> clamped = service.findPage("  suno  ", "Music AI", " Suno ", "title-asc", 5, 3);
        assertThat(clamped.getNumber()).isEqualTo(1);
        assertThat(clamped.getTotalPages()).isEqualTo(2);

        when(tutRepo.findFilteredNewest(eq(""), eq(""), eq(""), any())).thenReturn(pageOne);
        Page<Tutorial> invalidSortFallback = service.findPage("", "", "", "invalid;sql", -2, 3);
        assertThat(invalidSortFallback.getNumber()).isEqualTo(0);
        verify(tutRepo).findFilteredNewest("", "", "", PageRequest.of(0, 3));
    }

    @Test
    void dealServiceValidatesSortPricingAndClampsPages() {
        AiDealRepository dealRepo = mock(AiDealRepository.class);
        AiDealService service = new AiDealService(dealRepo);

        assertThat(AiDealService.normalizeSort("price-asc")).isEqualTo("price-asc");
        assertThat(AiDealService.normalizeSort("PRICE-DESC")).isEqualTo("price-desc");
        assertThat(AiDealService.normalizeSort("name-asc")).isEqualTo("name-asc");
        assertThat(AiDealService.normalizeSort("unknown_sort")).isEqualTo("recommended");
        assertThat(AiDealService.normalizePricing("student-offers")).isEqualTo("student-offers");
        assertThat(AiDealService.normalizePricing("invalid")).isEmpty();

        AiDeal suno = sampleDeal("Suno", "Music", "FREE_CREDITS", new BigDecimal("8.00"));
        Page<AiDeal> cheapest = new PageImpl<>(List.of(suno), PageRequest.of(0, 6), 1);
        when(dealRepo.findFilteredCheapest("suno", "Music", PageRequest.of(0, 6))).thenReturn(cheapest);

        Page<AiDeal> result = service.findPage(" suno ", "Music AI", "cheapest-plans", "price-asc", 1, 6);
        assertThat(result.getContent()).hasSize(1);
        verify(dealRepo).findFilteredCheapest("suno", "Music", PageRequest.of(0, 6));

        var emptyMeta = com.aicreator.aihub.controller.PageMeta.from(Page.empty());
        assertThat(emptyMeta.currentPage()).isEqualTo(1);
        assertThat(emptyMeta.totalPages()).isZero();
        assertThat(emptyMeta.startItem()).isZero();
        assertThat(emptyMeta.endItem()).isZero();

        var pageTwoMeta = com.aicreator.aihub.controller.PageMeta.from(
                new PageImpl<>(List.of(suno, suno), PageRequest.of(1, 6), 8));
        assertThat(pageTwoMeta.currentPage()).isEqualTo(2);
        assertThat(pageTwoMeta.totalPages()).isEqualTo(2);
        assertThat(pageTwoMeta.startItem()).isEqualTo(7L);
        assertThat(pageTwoMeta.endItem()).isEqualTo(8L);
    }

    @Test
    void tutorialsEndpointRendersFiltersPaginationAndEmptyState() throws Exception {
        Tutorial t1 = sampleTutorial(1L, "AI Combo Guide");
        Tutorial t2 = sampleTutorial(2L, "Second Guide");
        Tutorial t3 = sampleTutorial(3L, "Third Guide");
        Page<Tutorial> paged = new PageImpl<>(List.of(t1, t2, t3), PageRequest.of(1, 3), 6);

        when(tutorials.listAvailableTools()).thenReturn(List.of("CapCut", "ChatGPT", "Google Flow", "Suno"));
        when(tutorials.findPage("suno", "Music AI", "Suno", "title-asc", 2, TutorialService.DEFAULT_PAGE_SIZE))
                .thenReturn(paged);

        mvc.perform(get("/tutorials")
                        .param("search", "suno")
                        .param("category", "Music AI")
                        .param("tool", "Suno")
                        .param("sort", "title-asc")
                        .param("page", "2"))
                .andExpect(status().isOk())
                .andExpect(view().name("tutorials"))
                .andExpect(model().attribute("currentPage", 2))
                .andExpect(model().attribute("totalPages", 2))
                .andExpect(model().attribute("totalTutorials", 6L))
                .andExpect(model().attribute("hasActiveFilters", true))
                .andExpect(content().string(containsString("Showing 4–6 of 6 tutorials")))
                .andExpect(content().string(containsString("Clear Filters")))
                .andExpect(content().string(containsString("tool=Suno")))
                .andExpect(content().string(containsString("sort=title-asc")));

        // Empty search results message + Clear Filters
        when(tutorials.findPage("nonexistent_xyz", "", "", "newest", 1, TutorialService.DEFAULT_PAGE_SIZE))
                .thenReturn(Page.empty());
        mvc.perform(get("/tutorials").param("search", "nonexistent_xyz"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No matching tutorials found")))
                .andExpect(content().string(containsString("Clear Filters")));
    }

    @Test
    void dealsEndpointRendersSortingPaginationContactShopAndEmptyState() throws Exception {
        AiDeal deal = sampleDeal("Suno", "Music", "FREE_CREDITS", new BigDecimal("8.00"));
        AiDeal d2 = sampleDeal("Moises", "Music", "FREE_FOREVER", new BigDecimal("3.33"));
        AiDeal d3 = sampleDeal("AIVA", "Music", "FREE_FOREVER", new BigDecimal("11.95"));
        AiDeal d4 = sampleDeal("Runway", "Video", "FREE_CREDITS", new BigDecimal("12.00"));
        AiDeal d5 = sampleDeal("CapCut", "Video", "FREE_FOREVER", new BigDecimal("15.00"));
        AiDeal d6 = sampleDeal("ElevenLabs", "Voice", "FREE_CREDITS", new BigDecimal("5.00"));
        Page<AiDeal> paged = new PageImpl<>(List.of(deal, d2, d3, d4, d5, d6), PageRequest.of(0, 6), 12);

        when(deals.findPage("", "Music", "free-credits", "price-asc", 1, AiDealService.DEFAULT_PAGE_SIZE))
                .thenReturn(paged);

        mvc.perform(get("/deals")
                        .param("category", "Music AI")
                        .param("pricing", "free-credits")
                        .param("sort", "price-asc")
                        .param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("deals"))
                .andExpect(model().attribute("currentPage", 1))
                .andExpect(model().attribute("totalPages", 2))
                .andExpect(model().attribute("totalDeals", 12L))
                .andExpect(model().attribute("hasActiveFilters", true))
                .andExpect(content().string(containsString("Showing 1–6 of 12 tools")))
                .andExpect(content().string(containsString("Clear Filters")))
                .andExpect(content().string(containsString("sort=price-asc")))
                .andExpect(content().string(containsString("AI TOOLIFY")));

        when(deals.findPage("unknown_tool", "", "", "recommended", 1, AiDealService.DEFAULT_PAGE_SIZE))
                .thenReturn(Page.empty());
        mvc.perform(get("/deals").param("search", "unknown_tool"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("No matching tools found")))
                .andExpect(content().string(containsString("Clear Filters")));
    }

    private Tutorial sampleTutorial(Long id, String title) {
        Tutorial t = new Tutorial();
        ReflectionTestUtils.setField(t, "id", id);
        t.setTitle(title);
        t.setCategory("Music AI");
        t.setDescription("Combine AI music tools.");
        t.setDifficulty("Beginner");
        t.setDuration("3:30");
        t.setToolsUsed("ChatGPT, Suno");
        t.setVideoEmbedUrl("https://www.youtube.com/embed/Vfai49qhluA");
        t.setPromptText("Prompt");
        t.setStepsContent("Step 1");
        t.setFeatured(true);
        t.setCreatedAt(LocalDateTime.of(2026, 12, 8, 12, 0));
        return t;
    }

    private AiDeal sampleDeal(String name, String category, String freeType, BigDecimal price) {
        AiDeal d = new AiDeal();
        d.setToolName(name);
        d.setCategory(category);
        d.setFreeAccessType(freeType);
        d.setFreeMethod("Sign up for free daily credits.");
        d.setCheapestPrice(price);
        d.setOptionalPaidPrice("$" + price + "/month");
        d.setDealLink("https://suno.com/pricing");
        return d;
    }
}
