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
class TutorialDetailNavigationTests {

    @Autowired MockMvc mvc;
    @MockitoBean AdminRepository admins;
    @MockitoBean UserRepository users;
    @MockitoBean TutorialService tutorials;
    @MockitoBean AiDealService deals;
    @MockitoBean UserService userService;
    @MockitoBean FavoriteTutorialService favorites;

    @Test
    @SuppressWarnings("unchecked")
    void detailComputesPrevNextPagerAndRanksTop3RelatedTutorials() throws Exception {
        Tutorial t1 = make(1L, "First Video", "Video AI", "Runway");
        Tutorial target = make(2L, "Target Music", "Music AI", "ChatGPT, Suno");
        Tutorial t3 = make(3L, "Best Related", "Music AI", "ChatGPT, Suno");
        Tutorial t4 = make(4L, "Second Related", "Music AI", "Moises");
        Tutorial t5 = make(5L, "Third Related", "Video AI", "ChatGPT");

        when(tutorials.get(2L)).thenReturn(target);
        when(tutorials.search("", "")).thenReturn(List.of(t1, target, t3, t4, t5));

        var result = mvc.perform(get("/tutorials/2"))
                .andExpect(status().isOk())
                .andExpect(view().name("detail"))
                .andExpect(model().attribute("prevTutorial", t1))
                .andExpect(model().attribute("nextTutorial", t3))
                .andReturn();

        List<Tutorial> related = (List<Tutorial>) result.getModelAndView().getModel().get("relatedTutorials");
        assertThat(related).hasSize(3);
        assertThat(related.get(0).getId()).isEqualTo(3L);
        assertThat(related.get(1).getId()).isEqualTo(4L);
        assertThat(related).noneMatch(t -> t.getId().equals(2L));
    }

    private Tutorial make(Long id, String title, String category, String tools) {
        Tutorial t = new Tutorial();
        ReflectionTestUtils.setField(t, "id", id);
        t.setTitle(title);
        t.setCategory(category);
        t.setToolsUsed(tools);
        t.setVideoEmbedUrl("https://www.youtube.com/embed/Vfai49qhluA");
        t.setPromptText("Prompt");
        t.setStepsContent("Step 1");
        t.setCreatedAt(LocalDateTime.of(2026, 12, 8, 10, 0));
        return t;
    }
}
