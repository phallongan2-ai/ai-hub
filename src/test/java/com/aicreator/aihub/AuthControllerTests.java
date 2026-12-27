package com.aicreator.aihub;

import com.aicreator.aihub.config.SecurityConfig;
import com.aicreator.aihub.model.RegistrationForm;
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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest
@Import(SecurityConfig.class)
class AuthControllerTests {

    @Autowired MockMvc mvc;
    @MockitoBean AdminRepository admins;
    @MockitoBean UserRepository users;
    @MockitoBean TutorialService tutorials;
    @MockitoBean AiDealService deals;
    @MockitoBean UserService userService;
    @MockitoBean FavoriteTutorialService favorites;

    @Test
    void registrationHandlesConcurrentDuplicateUsernameRaceAndClearsPasswords() throws Exception {
        when(userService.validatePasswordStrength("RacePass1!")).thenReturn(null);
        when(userService.isUsernameTaken("race_user")).thenReturn(false, true);
        when(userService.isEmailTaken("race@example.com")).thenReturn(false);
        when(userService.register(any(RegistrationForm.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate username"));

        mvc.perform(post("/register").with(csrf())
                        .param("fullName", "Race Member")
                        .param("username", "race_user")
                        .param("email", "race@example.com")
                        .param("password", "RacePass1!")
                        .param("confirmPassword", "RacePass1!"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(model().attributeHasFieldErrors("form", "username"))
                .andExpect(content().string(not(containsString("RacePass1!"))));
    }

    @Test
    void registrationHandlesGenericDatabaseConflictGracefully() throws Exception {
        when(userService.validatePasswordStrength("RacePass1!")).thenReturn(null);
        when(userService.isUsernameTaken("other_user")).thenReturn(false);
        when(userService.isEmailTaken("other@example.com")).thenReturn(false);
        when(userService.register(any(RegistrationForm.class)))
                .thenThrow(new DataIntegrityViolationException("constraint error"));

        mvc.perform(post("/register").with(csrf())
                        .param("fullName", "Other Member")
                        .param("username", "other_user")
                        .param("email", "other@example.com")
                        .param("password", "RacePass1!")
                        .param("confirmPassword", "RacePass1!"))
                .andExpect(status().isOk())
                .andExpect(view().name("register"))
                .andExpect(content().string(containsString("create your account")))
                .andExpect(content().string(not(containsString("RacePass1!"))));
    }
}
