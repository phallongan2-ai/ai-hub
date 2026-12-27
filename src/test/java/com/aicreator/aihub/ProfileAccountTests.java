package com.aicreator.aihub;

import java.time.LocalDateTime;
import java.util.Optional;

import com.aicreator.aihub.config.SecurityConfig;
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
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest
@Import(SecurityConfig.class)
class ProfileAccountTests {
    @Autowired MockMvc mvc;
    @Autowired PasswordEncoder encoder;
    @MockitoBean AdminRepository admins;
    @MockitoBean UserRepository users;
    @MockitoBean TutorialService tutorials;
    @MockitoBean AiDealService deals;
    @MockitoBean UserService userService;
    @MockitoBean FavoriteTutorialService favorites;

    @Test
    void userServiceProfileAndPasswordOperationsWork() {
        UserRepository userRepo = mock(UserRepository.class);
        AdminRepository adminRepo = mock(AdminRepository.class);
        PasswordEncoder bcrypt = new BCryptPasswordEncoder();
        UserService service = new UserService(userRepo, adminRepo, bcrypt);

        User member = new User();
        ReflectionTestUtils.setField(member, "id", 10L);
        member.setFullName("Original Name");
        member.setUsername("member_a");
        member.setEmail("member_a@example.com");
        member.setPasswordHash(bcrypt.encode("OldPass1!"));

        User other = new User();
        ReflectionTestUtils.setField(other, "id", 20L);
        other.setEmail("taken@example.com");

        when(userRepo.findByEmailIgnoreCase("member_a@example.com")).thenReturn(Optional.of(member));
        when(userRepo.findByEmailIgnoreCase("taken@example.com")).thenReturn(Optional.of(other));
        when(userRepo.findByEmailIgnoreCase("free@example.com")).thenReturn(Optional.empty());
        when(userRepo.findByUsernameIgnoreCase("member_a")).thenReturn(Optional.of(member));
        when(userRepo.saveAndFlush(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(service.isEmailTakenByAnotherUser("member_a@example.com", 10L)).isFalse();
        assertThat(service.isEmailTakenByAnotherUser("taken@example.com", 10L)).isTrue();
        assertThat(service.isEmailTakenByAnotherUser("free@example.com", 10L)).isFalse();
        assertThat(service.verifyPassword(member, "OldPass1!")).isTrue();
        assertThat(service.verifyPassword(member, "WrongPass1!")).isFalse();

        User updated = service.updateProfile("member_a", "  Updated Name  ", "  NEW@EXAMPLE.COM ");
        assertThat(updated.getFullName()).isEqualTo("Updated Name");
        assertThat(updated.getEmail()).isEqualTo("new@example.com");

        User withNewPassword = service.changePassword("member_a", "NewStrong1!");
        assertThat(bcrypt.matches("NewStrong1!", withNewPassword.getPasswordHash())).isTrue();
        assertThat(bcrypt.matches("OldPass1!", withNewPassword.getPasswordHash())).isFalse();
    }

    @Test
    void profilePostsRequireAuthenticationAndCsrf() throws Exception {
        mvc.perform(post("/profile").with(csrf())
                        .param("fullName", "Test User").param("email", "test@example.com"))
                .andExpect(redirectedUrl("http://localhost/login"));
        mvc.perform(post("/profile/password").with(csrf())
                        .param("currentPassword", "OldPass1!")
                        .param("newPassword", "NewPass1!")
                        .param("confirmNewPassword", "NewPass1!"))
                .andExpect(redirectedUrl("http://localhost/login"));

        mvc.perform(post("/profile").with(user("member_b").roles("USER"))
                        .param("fullName", "Test User").param("email", "test@example.com"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/profile/password").with(user("member_b").roles("USER"))
                        .param("currentPassword", "OldPass1!")
                        .param("newPassword", "NewPass1!")
                        .param("confirmNewPassword", "NewPass1!"))
                .andExpect(status().isForbidden());
    }

    @Test
    void memberCanUpdateProfileAndDuplicateEmailIsRejected() throws Exception {
        User member = sampleMember("OldPass1!");
        User updated = sampleMember("OldPass1!");
        updated.setFullName("New Member Name");
        updated.setEmail("updated@example.com");

        when(userService.findByUsername("member_b")).thenReturn(Optional.of(member));
        when(userService.isEmailTakenByAnotherUser("updated@example.com", 7L)).thenReturn(false);
        when(userService.updateProfile("member_b", "New Member Name", "updated@example.com")).thenReturn(updated);

        mvc.perform(post("/profile").with(user("member_b").roles("USER")).with(csrf())
                        .param("fullName", "New Member Name")
                        .param("email", "updated@example.com"))
                .andExpect(redirectedUrl("/profile"))
                .andExpect(flash().attributeExists("profileSuccess"));
        verify(userService).updateProfile("member_b", "New Member Name", "updated@example.com");

        when(userService.isEmailTakenByAnotherUser("taken@example.com", 7L)).thenReturn(true);
        mvc.perform(post("/profile").with(user("member_b").roles("USER")).with(csrf())
                        .param("fullName", "New Member Name")
                        .param("email", "taken@example.com"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile"))
                .andExpect(model().attributeHasFieldErrors("profileForm", "email"));
    }

    @Test
    void memberCanChangePasswordAndInvalidInputsAreRejected() throws Exception {
        User member = sampleMember("OldPass1!");
        when(userService.findByUsername("member_b")).thenReturn(Optional.of(member));
        when(userService.verifyPassword(member, "OldPass1!")).thenReturn(true);
        when(userService.verifyPassword(member, "WrongPass1!")).thenReturn(false);
        when(userService.validatePasswordStrength("NewPass1!")).thenReturn(null);
        when(userService.validatePasswordStrength("weak"))
                .thenReturn("Use at least 8 characters and at most 72 UTF-8 bytes for your password.");
        when(userService.changePassword("member_b", "NewPass1!")).thenReturn(member);

        // Wrong current password — must also clear submitted password values from re-rendered HTML
        mvc.perform(post("/profile/password").with(user("member_b").roles("USER")).with(csrf())
                        .param("currentPassword", "WrongPass1!")
                        .param("newPassword", "NewPass1!")
                        .param("confirmNewPassword", "NewPass1!"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile"))
                .andExpect(model().attributeHasFieldErrors("passwordForm", "currentPassword"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("WrongPass1!"))))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("NewPass1!"))));

        // Weak new password
        mvc.perform(post("/profile/password").with(user("member_b").roles("USER")).with(csrf())
                        .param("currentPassword", "OldPass1!")
                        .param("newPassword", "weak")
                        .param("confirmNewPassword", "weak"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile"))
                .andExpect(model().attributeHasFieldErrors("passwordForm", "newPassword"));

        // Same password as current
        when(userService.validatePasswordStrength("OldPass1!")).thenReturn(null);
        mvc.perform(post("/profile/password").with(user("member_b").roles("USER")).with(csrf())
                        .param("currentPassword", "OldPass1!")
                        .param("newPassword", "OldPass1!")
                        .param("confirmNewPassword", "OldPass1!"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile"))
                .andExpect(model().attributeHasFieldErrors("passwordForm", "newPassword"));

        // Mismatched confirmation
        mvc.perform(post("/profile/password").with(user("member_b").roles("USER")).with(csrf())
                        .param("currentPassword", "OldPass1!")
                        .param("newPassword", "NewPass1!")
                        .param("confirmNewPassword", "Different1!"))
                .andExpect(status().isOk())
                .andExpect(view().name("profile"))
                .andExpect(model().attributeHasFieldErrors("passwordForm", "confirmNewPassword"));

        verify(userService, never()).changePassword(any(), any());

        // Valid password change
        mvc.perform(post("/profile/password").with(user("member_b").roles("USER")).with(csrf())
                        .param("currentPassword", "OldPass1!")
                        .param("newPassword", "NewPass1!")
                        .param("confirmNewPassword", "NewPass1!"))
                .andExpect(redirectedUrl("/profile"))
                .andExpect(flash().attributeExists("passwordSuccess"));
        verify(userService).changePassword("member_b", "NewPass1!");
    }

    @Test
    void adminCannotSubmitMemberProfileForms() throws Exception {
        when(userService.findByUsername("admin")).thenReturn(Optional.empty());
        mvc.perform(post("/profile").with(user("admin").roles("ADMIN")).with(csrf())
                        .param("fullName", "Admin User").param("email", "admin@example.com"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/profile/password").with(user("admin").roles("ADMIN")).with(csrf())
                        .param("currentPassword", "OldPass1!")
                        .param("newPassword", "NewPass1!")
                        .param("confirmNewPassword", "NewPass1!"))
                .andExpect(status().isForbidden());
    }

    @Test
    void profilePageHandlesEmptyFullNameAvatarSafely() throws Exception {
        User emptyNameMember = sampleMember("OldPass1!");
        emptyNameMember.setFullName("");
        when(userService.findByUsername("member_b")).thenReturn(Optional.of(emptyNameMember));
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/profile")
                        .with(user("member_b").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(view().name("profile"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
                        .string(org.hamcrest.Matchers.containsString(">?<")));
    }

    private User sampleMember(String rawPassword) {
        User member = new User();
        ReflectionTestUtils.setField(member, "id", 7L);
        member.setFullName("Member B");
        member.setUsername("member_b");
        member.setEmail("member_b@example.com");
        member.setCreatedAt(LocalDateTime.of(2026, 12, 5, 10, 0));
        member.setPasswordHash(encoder.encode(rawPassword));
        return member;
    }
}
