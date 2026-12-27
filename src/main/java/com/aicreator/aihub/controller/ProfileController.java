package com.aicreator.aihub.controller;

import com.aicreator.aihub.config.AiHubPrincipal;
import com.aicreator.aihub.model.Admin;
import com.aicreator.aihub.model.PasswordChangeForm;
import com.aicreator.aihub.model.ProfileUpdateForm;
import com.aicreator.aihub.model.User;
import com.aicreator.aihub.service.UserService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Spring MVC controller for authenticated account views ({@code /profile}), allowing registered
 * members to update profile details and change passwords while refreshing the active security context.
 */
@Controller
public class ProfileController {
    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    @InitBinder("profileForm")
    public void bindProfileForm(WebDataBinder binder) {
        binder.setAllowedFields("fullName", "email");
    }

    @InitBinder("passwordForm")
    public void bindPasswordForm(WebDataBinder binder) {
        binder.setAllowedFields("currentPassword", "newPassword", "confirmNewPassword");
    }

    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {
        if (authentication == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        String username = authentication.getName();
        User user = userService.findByUsername(username).orElse(null);
        if (user != null) {
            populateMemberModel(model, user);
            model.addAttribute("profileForm", prefilledProfileForm(user));
            model.addAttribute("passwordForm", new PasswordChangeForm());
            return "profile";
        }
        Admin admin = userService.findAdminByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("profileFullName", admin.getUsername());
        model.addAttribute("profileUsername", admin.getUsername());
        model.addAttribute("profileEmail", null);
        model.addAttribute("profileCreatedAt", null);
        model.addAttribute("profileRole", "Administrator");
        model.addAttribute("profileIsAdmin", true);
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(Authentication authentication,
                                @Valid @ModelAttribute("profileForm") ProfileUpdateForm form,
                                BindingResult errors,
                                Model model,
                                RedirectAttributes redirect) {
        User member = requireAuthenticatedMember(authentication);

        if (!errors.hasFieldErrors("email")
                && userService.isEmailTakenByAnotherUser(form.getEmail(), member.getId())) {
            errors.rejectValue("email", "duplicate.email", "This email is already registered.");
        }
        if (errors.hasErrors()) {
            populateMemberModel(model, member);
            model.addAttribute("passwordForm", new PasswordChangeForm());
            return "profile";
        }

        try {
            User updated = userService.updateProfile(member.getUsername(), form.getFullName(), form.getEmail());
            refreshPrincipal(authentication, updated);
            redirect.addFlashAttribute("profileSuccess", "Your profile details have been updated.");
            return "redirect:/profile";
        } catch (DataIntegrityViolationException ex) {
            errors.rejectValue("email", "duplicate.email", "This email is already registered.");
            populateMemberModel(model, member);
            model.addAttribute("passwordForm", new PasswordChangeForm());
            return "profile";
        }
    }

    @PostMapping("/profile/password")
    public String changePassword(Authentication authentication,
                                 @Valid @ModelAttribute("passwordForm") PasswordChangeForm form,
                                 BindingResult errors,
                                 Model model,
                                 RedirectAttributes redirect) {
        User member = requireAuthenticatedMember(authentication);

        if (!errors.hasFieldErrors("currentPassword")
                && !userService.verifyPassword(member, form.getCurrentPassword())) {
            errors.rejectValue("currentPassword", "invalid.currentPassword", "Current password is incorrect.");
        }
        if (!errors.hasFieldErrors("newPassword")) {
            String strengthError = userService.validatePasswordStrength(form.getNewPassword());
            if (strengthError != null) {
                errors.rejectValue("newPassword", "weak.newPassword", strengthError);
            } else if (!errors.hasFieldErrors("currentPassword")
                    && form.getNewPassword().equals(form.getCurrentPassword())) {
                errors.rejectValue("newPassword", "same.newPassword",
                        "Choose a new password different from your current password.");
            }
        }
        if (!errors.hasFieldErrors("confirmNewPassword")
                && !form.getNewPassword().equals(form.getConfirmNewPassword())) {
            errors.rejectValue("confirmNewPassword", "mismatch.confirmNewPassword",
                    "New password confirmation does not match.");
        }

        if (errors.hasErrors()) {
            form.setCurrentPassword("");
            form.setNewPassword("");
            form.setConfirmNewPassword("");
            populateMemberModel(model, member);
            model.addAttribute("profileForm", prefilledProfileForm(member));
            return "profile";
        }

        User updated = userService.changePassword(member.getUsername(), form.getNewPassword());
        refreshPrincipal(authentication, updated);
        redirect.addFlashAttribute("passwordSuccess", "Your password has been updated.");
        return "redirect:/profile";
    }

    private User requireAuthenticatedMember(Authentication authentication) {
        if (authentication == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
    }

    private void populateMemberModel(Model model, User user) {
        model.addAttribute("profileFullName", user.getFullName());
        model.addAttribute("profileUsername", user.getUsername());
        model.addAttribute("profileEmail", user.getEmail());
        model.addAttribute("profileCreatedAt", user.getCreatedAt());
        model.addAttribute("profileRole", "Member");
        model.addAttribute("profileIsAdmin", false);
    }

    private ProfileUpdateForm prefilledProfileForm(User user) {
        ProfileUpdateForm form = new ProfileUpdateForm();
        form.setFullName(user.getFullName());
        form.setEmail(user.getEmail());
        return form;
    }

    private void refreshPrincipal(Authentication authentication, User updated) {
        AiHubPrincipal principal = new AiHubPrincipal(
                updated.getUsername(),
                updated.getPasswordHash(),
                updated.getFullName(),
                authentication.getAuthorities()
        );
        UsernamePasswordAuthenticationToken refreshed = new UsernamePasswordAuthenticationToken(
                principal, null, authentication.getAuthorities());
        refreshed.setDetails(authentication.getDetails());
        SecurityContextHolder.getContext().setAuthentication(refreshed);
    }
}
