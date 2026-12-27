package com.aicreator.aihub;

import java.util.Set;

import com.aicreator.aihub.model.PasswordChangeForm;
import com.aicreator.aihub.model.ProfileUpdateForm;
import com.aicreator.aihub.model.RegistrationForm;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FormValidationTests {

    private static Validator validator;

    @BeforeAll
    static void initValidator() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void registrationFormValidatesAllFieldConstraints() {
        RegistrationForm valid = new RegistrationForm();
        valid.setFullName("Phal Longan");
        valid.setUsername("phal.longan_21-dev");
        valid.setEmail("student@hust.edu.vn");
        valid.setPassword("StrongPass1!");
        valid.setConfirmPassword("StrongPass1!");
        assertThat(validator.validate(valid)).isEmpty();

        RegistrationForm invalid = new RegistrationForm();
        invalid.setFullName("A");
        invalid.setUsername("bad user!");
        invalid.setEmail("not-an-email");
        invalid.setPassword(" ");
        invalid.setConfirmPassword("");
        Set<ConstraintViolation<RegistrationForm>> violations = validator.validate(invalid);
        assertThat(violations).extracting(v -> v.getPropertyPath().toString())
                .contains("fullName", "username", "email", "password", "confirmPassword");
    }

    @Test
    void profileAndPasswordChangeFormsRejectInvalidInputs() {
        ProfileUpdateForm validProfile = new ProfileUpdateForm();
        validProfile.setFullName("Alice Nguyen");
        validProfile.setEmail("alice@example.com");
        assertThat(validator.validate(validProfile)).isEmpty();

        ProfileUpdateForm invalidProfile = new ProfileUpdateForm();
        invalidProfile.setFullName("X");
        invalidProfile.setEmail("broken@");
        assertThat(validator.validate(invalidProfile))
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactlyInAnyOrder("fullName", "email");

        PasswordChangeForm blankPasswords = new PasswordChangeForm();
        assertThat(validator.validate(blankPasswords))
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactlyInAnyOrder("currentPassword", "newPassword", "confirmNewPassword");
    }
}
