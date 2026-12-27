package com.aicreator.aihub.controller;

import java.util.Objects;

import com.aicreator.aihub.model.RegistrationForm;
import com.aicreator.aihub.service.UserService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Spring MVC controller handling public member sign-in ({@code /login}) and registration
 * ({@code /register}) with password-strength validation, duplicate prevention, race-safe
 * persistence, and sensitive field clearing on validation errors.
 */
@Controller
public class AuthController {
    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @InitBinder("form")
    public void bindRegistrationForm(WebDataBinder binder) {
        binder.setAllowedFields("fullName", "username", "email", "password", "confirmPassword");
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new RegistrationForm());
        }
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegistrationForm form,
                           BindingResult errors, RedirectAttributes flash) {
        if (!errors.hasFieldErrors("password")) {
            String strengthError = userService.validatePasswordStrength(form.getPassword());
            if (strengthError != null) {
                errors.rejectValue("password", "strength", strengthError);
            }
        }
        if (!errors.hasFieldErrors("confirmPassword")
                && !Objects.equals(form.getPassword(), form.getConfirmPassword())) {
            errors.rejectValue("confirmPassword", "mismatch", "The passwords do not match.");
        }
        if (!errors.hasFieldErrors("username") && userService.isUsernameTaken(form.getUsername())) {
            errors.rejectValue("username", "duplicate", "This username is already in use.");
        }
        if (!errors.hasFieldErrors("email") && userService.isEmailTaken(form.getEmail())) {
            errors.rejectValue("email", "duplicate", "This email is already registered.");
        }
        if (errors.hasErrors()) {
            form.setPassword("");
            form.setConfirmPassword("");
            return "register";
        }
        try {
            userService.register(form);
        } catch (DataIntegrityViolationException exception) {
            if (userService.isUsernameTaken(form.getUsername())) {
                errors.rejectValue("username", "duplicate", "This username is already in use.");
            }
            if (userService.isEmailTaken(form.getEmail())) {
                errors.rejectValue("email", "duplicate", "This email is already registered.");
            }
            if (!errors.hasErrors()) {
                errors.reject("register", "We couldn’t create your account. Please try again.");
            }
            form.setPassword("");
            form.setConfirmPassword("");
            return "register";
        }
        flash.addFlashAttribute("success", "Account created. Please sign in.");
        return "redirect:/login";
    }
}
