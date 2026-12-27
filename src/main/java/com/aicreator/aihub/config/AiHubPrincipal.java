package com.aicreator.aihub.config;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * Custom Spring Security {@link UserDetails} implementation carrying a human-readable display name
 * alongside the account's username, BCrypt hash, and granted roles.
 */
public class AiHubPrincipal implements UserDetails {
    private final String username;
    private final String passwordHash;
    private final String displayName;
    private final Collection<? extends GrantedAuthority> authorities;

    public AiHubPrincipal(String username, String passwordHash, String displayName,
                          Collection<? extends GrantedAuthority> authorities) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.displayName = displayName;
        this.authorities = authorities;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return username;
    }
}
