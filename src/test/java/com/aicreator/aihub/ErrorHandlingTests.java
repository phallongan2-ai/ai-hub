package com.aicreator.aihub;

import com.aicreator.aihub.config.SecurityConfig;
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
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest
@Import(SecurityConfig.class)
class ErrorHandlingTests {

    @Autowired MockMvc mvc;
    @MockitoBean AdminRepository admins;
    @MockitoBean UserRepository users;
    @MockitoBean TutorialService tutorials;
    @MockitoBean AiDealService deals;
    @MockitoBean UserService userService;
    @MockitoBean FavoriteTutorialService favorites;

    @Test
    void malformedNumericIdsAndPageParamsReturnFriendly400ErrorView() throws Exception {
        mvc.perform(get("/tutorials/invalid-id"))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("status", 400))
                .andExpect(content().string(containsString("Invalid request")));

        mvc.perform(get("/tutorials").param("page", "xyz"))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("error"));

        mvc.perform(get("/admin/tutorials/bad-id/edit").with(user("admin").roles("ADMIN")))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("error"));

        mvc.perform(get("/admin/deals/bad-id/edit").with(user("admin").roles("ADMIN")))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("error"));

        mvc.perform(post("/favorites/bad-id/toggle").with(user("alice").roles("USER")).with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("error"));
    }

    @Test
    void missingResourcesReturn404AndWrongHttpMethodsReturn405() throws Exception {
        when(tutorials.get(404L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));
        mvc.perform(get("/admin/tutorials/404/edit").with(user("admin").roles("ADMIN")))
                .andExpect(status().isNotFound());

        mvc.perform(get("/admin/tutorials/1/delete").with(user("admin").roles("ADMIN")))
                .andExpect(status().isMethodNotAllowed());

        mvc.perform(get("/favorites/1/toggle").with(user("alice").roles("USER")))
                .andExpect(status().isMethodNotAllowed());
    }
}
