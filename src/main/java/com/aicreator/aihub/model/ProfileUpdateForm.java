package com.aicreator.aihub.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Form DTO for updating a member's public profile details.
 */
public class ProfileUpdateForm {
    @NotBlank(message = "Enter your full name.")
    @Size(min = 2, max = 120, message = "Use 2–120 characters for your full name.")
    private String fullName = "";

    @NotBlank(message = "Enter your email.")
    @Email(message = "Enter a valid email address.")
    @Size(max = 160, message = "Use at most 160 characters for your email.")
    private String email = "";

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
