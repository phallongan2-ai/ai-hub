package com.aicreator.aihub;

import java.util.Optional;

import com.aicreator.aihub.config.AdminInitializer;
import com.aicreator.aihub.model.Admin;
import com.aicreator.aihub.repository.AdminRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminInitializerTests {

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();

    @Test
    void skipsWhenPasswordIsBlankOrAdminAlreadyExists() {
        AdminRepository repo = mock(AdminRepository.class);
        new AdminInitializer(repo, encoder, "admin", "").run(new DefaultApplicationArguments());
        verify(repo, never()).saveAndFlush(any());

        when(repo.count()).thenReturn(1L);
        new AdminInitializer(repo, encoder, "admin", "StrongAdminPass123!").run(new DefaultApplicationArguments());
        verify(repo, never()).saveAndFlush(any());
    }

    @Test
    void rejectsShortOrOverlongPasswordsAndBlankUsername() {
        AdminRepository repo = mock(AdminRepository.class);
        when(repo.count()).thenReturn(0L);

        AdminInitializer shortPass = new AdminInitializer(repo, encoder, "admin", "Short1!pass");
        assertThatThrownBy(() -> shortPass.run(new DefaultApplicationArguments()))
                .isInstanceOf(IllegalStateException.class);

        AdminInitializer over72Bytes = new AdminInitializer(repo, encoder, "admin", "é".repeat(40));
        assertThatThrownBy(() -> over72Bytes.run(new DefaultApplicationArguments()))
                .isInstanceOf(IllegalStateException.class);

        AdminInitializer blankUser = new AdminInitializer(repo, encoder, "   ", "StrongAdminPass123!");
        assertThatThrownBy(() -> blankUser.run(new DefaultApplicationArguments()))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void createsFirstAdminWithBcryptHashAndHandlesConcurrentDuplicateInsert() {
        AdminRepository repo = mock(AdminRepository.class);
        when(repo.count()).thenReturn(0L);

        new AdminInitializer(repo, encoder, "  admin  ", "StrongAdminPass123!")
                .run(new DefaultApplicationArguments());

        ArgumentCaptor<Admin> captor = ArgumentCaptor.forClass(Admin.class);
        verify(repo).saveAndFlush(captor.capture());
        Admin saved = captor.getValue();
        assertThat(saved.getUsername()).isEqualTo("admin");
        assertThat(encoder.matches("StrongAdminPass123!", saved.getPasswordHash())).isTrue();

        AdminRepository racingRepo = mock(AdminRepository.class);
        when(racingRepo.count()).thenReturn(0L);
        when(racingRepo.saveAndFlush(any(Admin.class))).thenThrow(new DataIntegrityViolationException("duplicate"));
        when(racingRepo.findByUsername("admin")).thenReturn(Optional.of(saved));

        new AdminInitializer(racingRepo, encoder, "admin", "StrongAdminPass123!")
                .run(new DefaultApplicationArguments());
    }
}
