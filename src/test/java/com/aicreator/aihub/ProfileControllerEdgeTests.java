package com.aicreator.aihub;

import java.time.LocalDateTime;
import java.util.Optional;

import com.aicreator.aihub.config.SecurityConfig;
import com.aicreator.aihub.model.Admin;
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
import org.springframework.dao.DataIntegrityViolationException;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest
@Import(SecurityConfig.class)
class ProfileControllerEdgeTests {

    @Autowired MockMvc mvc;
    @MockitoBean AdminRepository admins;
    @MockitoBean UserRepository users;
    @MockitoBean TutorialService tutorials;
    @MockitoBean AiDealService deals;
    @MockitoBean UserService userService;
    @MockitoBean FavoriteTutorialService favorites;

    @Test
    void adminProfileDisplaysAdminViewWithoutMemberEditFormsAndMissingAccountReturns404() throws Exception {
        Admin admin = new Admin();
        admin.setUsername("site_admin");
        when(userService.findByUsername("site_admin")).thenReturn(Optional.empty());
        when(userService.findAdminByUsername("site_admin")).thenReturn(Optional.of(admin));

        mvc.perform(get("/profile").with(user("site_admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("profile"))
                .andExpect(model().attribute("profileIsAdmin", true))
                .andExpect(model().attribute("profileRole", "Administrator"))
                .andExpect(content().string(containsString("Open admin dashboard")))
                .andExpect(content().string(not(containsString("Change password"))));

        when(userService.findByUsername("ghost")).thenReturn(Optional.empty());
        when(userService.findAdminByUsername("ghost")).thenReturn(Optional.empty());
        mvc.perform(get("/profile").with(user("ghost").roles("USER")))
                .andExpect(status().isNotFound());
    }

    @Test
    void profileUpdateHandlesConcurrentEmailConstraintViolation() throws Exception {
        User member = new User();
        ReflectionTestUtils.setField(member, "id", 11L);
        member.setFullName("Member One");
        member.setUsername("member_one");
        member.setEmail("member1@example.com");
        member.setCreatedAt(LocalDateTime.of(2026, 12, 8, 9, 0));

        when(userService.findByUsername("member_one")).thenReturn(Optional.of(member));
        when(userService.isEmailTakenByAnotherUser("dup@example.com", 11L)).thenReturn(false);
        when(userService.updateProfile("member_one", "Member One", "dup@example.com"))
                .thenThrow(new DataIntegrityViolationException("duplicate email"));

        mvc.perform(post("/profile").with(user("member_one").roles("USER")).with(csrf())
                        .param("fullName", "Member One")
                        .param("email", "dup@example.com"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile"))
                .andExpect(model().attributeHasFieldErrors("profileForm", "email"));
    }
}
