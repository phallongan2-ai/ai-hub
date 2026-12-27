package com.aicreator.aihub;

import java.util.List;

import com.aicreator.aihub.config.AiHubPrincipal;
import com.aicreator.aihub.model.Admin;
import com.aicreator.aihub.model.FavoriteTutorial;
import com.aicreator.aihub.model.Tutorial;
import com.aicreator.aihub.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class PrincipalAndEntityTests {

    @Test
    void aiHubPrincipalExposesUserDetailsContractAndDisplayName() {
        AiHubPrincipal principal = new AiHubPrincipal(
                "alice_n", "$2a$10$hash", "Alice Nguyen",
                List.of(new SimpleGrantedAuthority("ROLE_USER")));

        assertThat(principal.getUsername()).isEqualTo("alice_n");
        assertThat(principal.getPassword()).isEqualTo("$2a$10$hash");
        assertThat(principal.getDisplayName()).isEqualTo("Alice Nguyen");
        assertThat(principal.getAuthorities()).extracting("authority").containsExactly("ROLE_USER");
        assertThat(principal.isAccountNonExpired()).isTrue();
        assertThat(principal.isAccountNonLocked()).isTrue();
        assertThat(principal.isCredentialsNonExpired()).isTrue();
        assertThat(principal.isEnabled()).isTrue();
    }

    @Test
    void entityPrePersistHooksPopulateTimestampsAndDefaults() {
        Tutorial tutorial = new Tutorial();
        tutorial.setFeatured(true);
        ReflectionTestUtils.invokeMethod(tutorial, "assignCreationDate");
        assertThat(tutorial.getCreatedAt()).isNotNull();
        assertThat(tutorial.getPinnedAt()).isEqualTo(tutorial.getCreatedAt());

        User user = new User();
        user.setFullName("Member");
        user.setUsername("member1");
        user.setEmail("member1@example.com");
        user.setPasswordHash("hash");
        ReflectionTestUtils.invokeMethod(user, "assignCreationDate");
        assertThat(user.getCreatedAt()).isNotNull();

        FavoriteTutorial fav = new FavoriteTutorial(user, tutorial);
        ReflectionTestUtils.invokeMethod(fav, "assignCreationDate");
        assertThat(fav.getCreatedAt()).isNotNull();
        assertThat(fav.getUser()).isSameAs(user);
        assertThat(fav.getTutorial()).isSameAs(tutorial);

        Admin admin = new Admin();
        admin.setUsername("admin");
        admin.setPasswordHash("hash");
        assertThat(admin.getUsername()).isEqualTo("admin");
        assertThat(admin.getPasswordHash()).isEqualTo("hash");
    }
}
