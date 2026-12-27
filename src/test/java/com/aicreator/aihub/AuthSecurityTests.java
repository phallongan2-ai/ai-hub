package com.aicreator.aihub;

import java.util.List;
import java.util.Set;

import com.aicreator.aihub.config.AiHubPrincipal;
import com.aicreator.aihub.controller.NavigationModelAdvice;
import com.aicreator.aihub.repository.AdminRepository;
import com.aicreator.aihub.repository.UserRepository;
import com.aicreator.aihub.service.FavoriteTutorialService;
import com.aicreator.aihub.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.ui.ConcurrentModel;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class AuthSecurityTests {

    @Test
    void passwordPolicyEnforcesLengthUtf8ByteLimitAndCharacterClasses() {
        UserService service = new UserService(
                mock(UserRepository.class), mock(AdminRepository.class), new BCryptPasswordEncoder());

        assertThat(service.validatePasswordStrength(null)).isNotNull();
        assertThat(service.validatePasswordStrength("   ")).isNotNull();
        assertThat(service.validatePasswordStrength("Aa1!567")).isNotNull();
        assertThat(service.validatePasswordStrength("Aa1!5678")).isNull();
        // Spaces do not count as special characters
        assertThat(service.validatePasswordStrength("Abcdef 12")).isNotNull();
        // Multibyte UTF-8 exceeding BCrypt's 72-byte limit must be rejected
        assertThat(service.validatePasswordStrength("Aa1!" + "é".repeat(35))).isNotNull();
    }

    @Test
    void usernameTakenChecksBothUsersAndAdminsCaseInsensitively() {
        UserRepository userRepo = mock(UserRepository.class);
        AdminRepository adminRepo = mock(AdminRepository.class);
        UserService service = new UserService(userRepo, adminRepo, new BCryptPasswordEncoder());

        when(userRepo.existsByUsernameIgnoreCase("admin")).thenReturn(false);
        when(adminRepo.existsByUsernameIgnoreCase("admin")).thenReturn(true);
        assertThat(service.isUsernameTaken("  admin  ")).isTrue();
        assertThat(service.isUsernameTaken("   ")).isFalse();
        assertThat(service.isEmailTaken(null)).isFalse();
    }

    @Test
    void navigationModelAdviceHandlesAnonymousMemberAndAdminSafely() {
        FavoriteTutorialService favService = mock(FavoriteTutorialService.class);
        NavigationModelAdvice advice = new NavigationModelAdvice(
                "AI TOOLIFY", "AI TOOLIFY SHOP", "@AITOOLIFY_BOT",
                "https://t.me/AITOOLIFY_BOT", "/images/contact/aitoolify-telegram-qr.png", favService);

        AnonymousAuthenticationToken anon = new AnonymousAuthenticationToken(
                "key", "anonymousUser", List.of(new SimpleGrantedAuthority("ROLE_ANONYMOUS")));
        assertThat(advice.navAuthenticated(anon)).isFalse();
        assertThat(advice.navIsAdmin(anon)).isFalse();
        assertThat(advice.navDisplayName(anon)).isEmpty();
        ConcurrentModel anonModel = new ConcurrentModel();
        advice.populateMemberFavorites(anon, anonModel);
        assertThat(anonModel.getAttribute("navFavoriteCount")).isEqualTo(0L);
        verifyNoInteractions(favService);

        AiHubPrincipal memberPrincipal = new AiHubPrincipal(
                "alice", "hash", "Alice Nguyen", List.of(new SimpleGrantedAuthority("ROLE_USER")));
        var memberAuth = new UsernamePasswordAuthenticationToken(
                memberPrincipal, null, memberPrincipal.getAuthorities());
        when(favService.getSavedTutorialIds("alice")).thenReturn(Set.of(1L, 2L));
        ConcurrentModel memberModel = new ConcurrentModel();
        advice.populateMemberFavorites(memberAuth, memberModel);
        assertThat(advice.navAuthenticated(memberAuth)).isTrue();
        assertThat(advice.navIsAdmin(memberAuth)).isFalse();
        assertThat(advice.navDisplayName(memberAuth)).isEqualTo("Alice Nguyen");
        assertThat(memberModel.getAttribute("navFavoriteCount")).isEqualTo(2L);
        assertThat(memberModel.getAttribute("savedTutorialIds")).isEqualTo(Set.of(1L, 2L));

        AiHubPrincipal adminPrincipal = new AiHubPrincipal(
                "admin", "hash", "admin", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        var adminAuth = new UsernamePasswordAuthenticationToken(
                adminPrincipal, null, adminPrincipal.getAuthorities());
        ConcurrentModel adminModel = new ConcurrentModel();
        advice.populateMemberFavorites(adminAuth, adminModel);
        assertThat(advice.navIsAdmin(adminAuth)).isTrue();
        assertThat(adminModel.getAttribute("navFavoriteCount")).isEqualTo(0L);
    }
}
