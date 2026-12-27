package com.aicreator.aihub.config;

import java.util.List;

import com.aicreator.aihub.repository.AdminRepository;
import com.aicreator.aihub.repository.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.security.web.header.writers.StaticHeadersWriter;

@Configuration
public class SecurityConfig {

    @Bean
    @Order(1)
    SecurityFilterChain adminSecurityFilterChain(HttpSecurity http, AdminRepository admins,
                                               PasswordEncoder encoder) throws Exception {
        UserDetailsService adminOnlyUsers = username -> {
            String normalized = username == null ? "" : username.strip();
            return admins.findByUsername(normalized)
                    .map(admin -> new AiHubPrincipal(
                            admin.getUsername(),
                            admin.getPasswordHash(),
                            admin.getUsername(),
                            List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                    .orElseThrow(() -> new UsernameNotFoundException("Invalid administrator account."));
        };

        DaoAuthenticationProvider adminAuthProvider = new DaoAuthenticationProvider(adminOnlyUsers);
        adminAuthProvider.setPasswordEncoder(encoder);

        return http.securityMatcher("/admin", "/admin/**")
                .authenticationProvider(adminAuthProvider)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/admin/login").permitAll()
                        .anyRequest().hasRole("ADMIN"))
                .formLogin(form -> form
                        .loginPage("/admin/login")
                        .loginProcessingUrl("/admin/login")
                        .defaultSuccessUrl("/admin", true)
                        .failureUrl("/admin/login?error"))
                .logout(logout -> logout
                        .logoutUrl("/admin/logout")
                        .logoutSuccessUrl("/admin/login?logout"))
                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin())
                        .referrerPolicy(ref -> ref.policy(
                                ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                        .addHeaderWriter(new StaticHeadersWriter(
                                "Permissions-Policy", "camera=(), microphone=(), geolocation=()"))
                        .addHeaderWriter(new StaticHeadersWriter(
                                "Cross-Origin-Opener-Policy", "same-origin")))
                .build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain publicSecurityFilterChain(HttpSecurity http, UserRepository users,
                                                AdminRepository admins, PasswordEncoder encoder) throws Exception {
        UserDetailsService memberUsers = identifier -> {
            String normalized = identifier == null ? "" : identifier.strip();
            if (normalized.isEmpty()) {
                throw new UsernameNotFoundException("Invalid account.");
            }
            return users.findByUsernameIgnoreCase(normalized)
                    .or(() -> users.findByEmailIgnoreCase(normalized))
                    .map(user -> new AiHubPrincipal(
                            user.getUsername(),
                            user.getPasswordHash(),
                            user.getFullName(),
                            List.of(new SimpleGrantedAuthority("ROLE_USER"))))
                    .or(() -> admins.findByUsername(normalized)
                            .map(admin -> new AiHubPrincipal(
                                    admin.getUsername(),
                                    admin.getPasswordHash(),
                                    admin.getUsername(),
                                    List.of(new SimpleGrantedAuthority("ROLE_ADMIN")))))
                    .orElseThrow(() -> new UsernameNotFoundException("Invalid account."));
        };

        DaoAuthenticationProvider publicAuthProvider = new DaoAuthenticationProvider(memberUsers);
        publicAuthProvider.setPasswordEncoder(encoder);

        return http.authenticationProvider(publicAuthProvider)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/profile", "/profile/**").authenticated()
                        .requestMatchers("/favorites", "/favorites/**").hasRole("USER")
                        .anyRequest().permitAll())
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/", false)
                        .failureUrl("/login?error"))
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout"))
                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin())
                        .referrerPolicy(ref -> ref.policy(
                                ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                        .addHeaderWriter(new StaticHeadersWriter(
                                "Permissions-Policy", "camera=(), microphone=(), geolocation=()"))
                        .addHeaderWriter(new StaticHeadersWriter(
                                "Cross-Origin-Opener-Policy", "same-origin")))
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
