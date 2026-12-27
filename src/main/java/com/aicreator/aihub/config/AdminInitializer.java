package com.aicreator.aihub.config;

import java.nio.charset.StandardCharsets;

import com.aicreator.aihub.model.Admin;
import com.aicreator.aihub.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Startup runner that creates the first {@code ROLE_ADMIN} account from environment variables
 * ({@code AIHUB_ADMIN_USERNAME} / {@code AIHUB_ADMIN_PASSWORD}) only when the {@code admins}
 * table is empty, enforcing a 12–72 UTF-8 byte password policy and BCrypt hashing.
 */
@Component
@ConditionalOnProperty(name = "aihub.admin-bootstrap", havingValue = "true", matchIfMissing = true)
public class AdminInitializer implements ApplicationRunner {
    private final AdminRepository admins;
    private final PasswordEncoder encoder;
    private final String username;
    private final String password;

    public AdminInitializer(AdminRepository admins, PasswordEncoder encoder,
                            @Value("${AIHUB_ADMIN_USERNAME:}") String username,
                            @Value("${AIHUB_ADMIN_PASSWORD:}") String password) {
        this.admins = admins;
        this.encoder = encoder;
        this.username = username.strip();
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments arguments) {
        if (password.isEmpty() || admins.count() > 0) {
            return;
        }
        if (username.isBlank() || username.length() > 80 || password.isBlank()
                || password.length() < 12 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException("Use an admin username of 1–80 characters and a password of at least 12 characters and at most 72 UTF-8 bytes.");
        }
        Admin admin = new Admin();
        admin.setUsername(username);
        admin.setPasswordHash(encoder.encode(password));
        try {
            admins.saveAndFlush(admin);
        } catch (DataIntegrityViolationException exception) {
            // A second instance may initialize the same username at the same time.
            if (admins.findByUsername(username).isEmpty()) {
                throw exception;
            }
        }
    }
}
