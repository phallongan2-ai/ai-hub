package com.aicreator.aihub;

import java.time.LocalDateTime;
import java.util.List;

import com.aicreator.aihub.config.SecurityConfig;
import com.aicreator.aihub.model.Tutorial;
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
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest
@Import(SecurityConfig.class)
class HomeControllerTests {

    @Autowired MockMvc mvc;
    @MockitoBean AdminRepository admins;
    @MockitoBean UserRepository users;
    @MockitoBean TutorialService tutorials;
    @MockitoBean AiDealService deals;
    @MockitoBean UserService userService;
    @MockitoBean FavoriteTutorialService favorites;

    @Test
    @SuppressWarnings("unchecked")
    void homePartitionsFeaturedAndStandardTutorialsAndHandlesNullResults() throws Exception {
        Tutorial featured = make(1L, "Featured Guide", true);
        Tutorial regular = make(2L, "Regular Guide", false);
        when(tutorials.search("", "")).thenReturn(List.of(featured, regular));
        when(deals.featured()).thenReturn(List.of());

        var result = mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attribute("featuredTutorial", featured))
                .andReturn();

        List<Tutorial> featuredList = (List<Tutorial>) result.getModelAndView().getModel().get("featuredTutorials");
        List<Tutorial> gridList = (List<Tutorial>) result.getModelAndView().getModel().get("gridTutorials");
        assertThat(featuredList).containsExactly(featured);
        assertThat(gridList).containsExactly(regular);

        when(tutorials.search("missing", "")).thenReturn(null);
        mvc.perform(get("/").param("search", "missing"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("featuredTutorial", (Object) null));
    }

    private Tutorial make(Long id, String title, boolean featured) {
        Tutorial t = new Tutorial();
        ReflectionTestUtils.setField(t, "id", id);
        t.setTitle(title);
        t.setCategory("Video AI");
        t.setToolsUsed("ChatGPT");
        t.setVideoEmbedUrl("https://www.youtube.com/embed/bUXcEHiaJ6M");
        t.setPromptText("Prompt");
        t.setStepsContent("Step 1");
        t.setFeatured(featured);
        t.setCreatedAt(LocalDateTime.of(2026, 12, 8, 10, 0));
        return t;
    }
}
