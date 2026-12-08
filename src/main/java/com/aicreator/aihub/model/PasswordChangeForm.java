package com.aicreator.aihub.model;

import jakarta.validation.constraints.NotBlank;

/**
 * Form DTO for changing a member's password after current-password verification.
 */
public class PasswordChangeForm {
    @NotBlank(message = "Enter your current password.")
    private String currentPassword = "";

    @NotBlank(message = "Enter a new password.")
    private String newPassword = "";

    @NotBlank(message = "Confirm your new password.")
    private String confirmNewPassword = "";

    public String getCurrentPassword() {
        return currentPassword;
    }

    public void setCurrentPassword(String currentPassword) {
        this.currentPassword = currentPassword;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }

    public String getConfirmNewPassword() {
        return confirmNewPassword;
    }

    public void setConfirmNewPassword(String confirmNewPassword) {
        this.confirmNewPassword = confirmNewPassword;
    }
}
