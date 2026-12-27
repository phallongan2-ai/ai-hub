package com.aicreator.aihub.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Validated form DTO used by {@code POST /register} to create new {@code ROLE_USER} member accounts.
 * Enforces full-name length, username character allowlist, email syntax, and required confirmation fields.
 */
public class RegistrationForm {
    @NotBlank(message = "Enter your full name.")
    @Size(min = 2, max = 120, message = "Use 2–120 characters for your full name.")
    private String fullName = "";

    @NotBlank(message = "Enter a username.")
    @Size(min = 3, max = 50, message = "Use 3–50 characters for your username.")
    @Pattern(regexp = "^[A-Za-z0-9._-]+$", message = "Use only A–Z, a–z, 0–9, periods, underscores, or hyphens.")
    private String username = "";

    @NotBlank(message = "Enter your email.")
    @Email(message = "Enter a valid email address.")
    @Size(max = 160, message = "Use at most 160 characters for your email.")
    private String email = "";

    @NotBlank(message = "Enter your password.")
    private String password = "";

    @NotBlank(message = "Confirm your password.")
    private String confirmPassword = "";

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
