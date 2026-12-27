package com.aicreator.aihub;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.aicreator.aihub.config.SecurityConfig;
import com.aicreator.aihub.model.AiDeal;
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
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest
@Import(SecurityConfig.class)
class AdminCrudControllerTests {

    @Autowired MockMvc mvc;
    @MockitoBean AdminRepository admins;
    @MockitoBean UserRepository users;
    @MockitoBean TutorialService tutorials;
    @MockitoBean AiDealService deals;
    @MockitoBean UserService userService;
    @MockitoBean FavoriteTutorialService favorites;

    @Test
    void adminTutorialCreateEditAndDeleteFlowsSucceedWithFlashMessages() throws Exception {
        mvc.perform(get("/admin/tutorials/new").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/tutorial-form"))
                .andExpect(model().attribute("editing", false));

        mvc.perform(post("/admin/tutorials/new").with(user("admin").roles("ADMIN")).with(csrf())
                        .param("title", "New AI Video Workflow")
                        .param("category", "Video AI")
                        .param("difficulty", "Beginner")
                        .param("videoEmbedUrl", "https://www.youtube.com/embed/bUXcEHiaJ6M")
                        .param("toolsUsed", "ChatGPT, CapCut")
                        .param("stepsContent", "Step 1\nStep 2")
                        .param("promptText", "Sample prompt"))
                .andExpect(redirectedUrl("/admin/tutorials"))
                .andExpect(flash().attribute("success", "Tutorial added."));
        verify(tutorials).create(any(Tutorial.class));

        Tutorial existing = new Tutorial();
        existing.setTitle("Existing");
        existing.setCategory("Video AI");
        existing.setVideoEmbedUrl("https://www.youtube.com/embed/bUXcEHiaJ6M");
        existing.setToolsUsed("ChatGPT");
        existing.setStepsContent("Step 1");
        existing.setPromptText("Prompt");
        when(tutorials.get(5L)).thenReturn(existing);

        mvc.perform(get("/admin/tutorials/5/edit").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/tutorial-form"))
                .andExpect(model().attribute("editing", true));

        mvc.perform(post("/admin/tutorials/5/edit").with(user("admin").roles("ADMIN")).with(csrf())
                        .param("title", "Updated AI Video Workflow")
                        .param("category", "Video AI")
                        .param("videoEmbedUrl", "https://www.youtube.com/embed/bUXcEHiaJ6M")
                        .param("toolsUsed", "ChatGPT, CapCut")
                        .param("stepsContent", "Step 1")
                        .param("promptText", "Updated prompt"))
                .andExpect(redirectedUrl("/admin/tutorials"))
                .andExpect(flash().attribute("success", "Tutorial updated."));
        verify(tutorials).update(eq(5L), any(Tutorial.class));

        mvc.perform(post("/admin/tutorials/5/delete").with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(redirectedUrl("/admin/tutorials"))
                .andExpect(flash().attribute("success", "Tutorial deleted."));
        verify(tutorials).delete(5L);
    }

    @Test
    void adminDealCreateEditAndDeleteFlowsSucceedWithFlashMessages() throws Exception {
        mvc.perform(get("/admin/deals/new").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/deal-form"))
                .andExpect(model().attribute("editing", false));

        mvc.perform(post("/admin/deals/new").with(user("admin").roles("ADMIN")).with(csrf())
                        .param("toolName", "Runway")
                        .param("category", "Video")
                        .param("freeAccessType", "FREE_CREDITS")
                        .param("freeMethod", "125 free credits")
                        .param("cheapestPrice", "12.00")
                        .param("dealLink", "https://runwayml.com/pricing")
                        .param("lastVerifiedDate", "2026-12-08"))
                .andExpect(redirectedUrl("/admin/deals"))
                .andExpect(flash().attribute("success", "Deal guide added."));
        verify(deals).create(any(AiDeal.class));

        AiDeal existing = new AiDeal();
        existing.setToolName("Runway");
        existing.setCategory("Video");
        existing.setFreeAccessType("FREE_CREDITS");
        existing.setFreeMethod("125 credits");
        existing.setCheapestPrice(new BigDecimal("12.00"));
        existing.setDealLink("https://runwayml.com/pricing");
        existing.setLastVerifiedDate(LocalDate.of(2026, 12, 8));
        when(deals.get(9L)).thenReturn(existing);

        mvc.perform(get("/admin/deals/9/edit").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/deal-form"))
                .andExpect(model().attribute("editing", true));

        mvc.perform(post("/admin/deals/9/edit").with(user("admin").roles("ADMIN")).with(csrf())
                        .param("toolName", "Runway Pro")
                        .param("category", "Video")
                        .param("freeAccessType", "FREE_CREDITS")
                        .param("freeMethod", "125 free credits")
                        .param("cheapestPrice", "12.00")
                        .param("dealLink", "https://runwayml.com/pricing"))
                .andExpect(redirectedUrl("/admin/deals"))
                .andExpect(flash().attribute("success", "Deal guide updated."));
        verify(deals).update(eq(9L), any(AiDeal.class));

        mvc.perform(post("/admin/deals/9/delete").with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(redirectedUrl("/admin/deals"))
                .andExpect(flash().attribute("success", "Deal guide deleted."));
        verify(deals).delete(9L);
    }
}
