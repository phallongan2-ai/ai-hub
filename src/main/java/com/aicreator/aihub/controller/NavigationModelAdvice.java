package com.aicreator.aihub.controller;

import java.util.Set;

import com.aicreator.aihub.config.AiHubPrincipal;
import com.aicreator.aihub.config.ShopContactConfig;
import com.aicreator.aihub.service.FavoriteTutorialService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Global {@link ControllerAdvice} populating shared navigation attributes (authentication state,
 * display name, single-query member bookmark state, and Telegram Contact Shop configuration)
 * across all Thymeleaf views.
 */
@ControllerAdvice
public class NavigationModelAdvice {

    private final ShopContactConfig shopContactConfig;
    private final FavoriteTutorialService favorites;

    public NavigationModelAdvice(
            @Value("${aihub.shop.name:AI TOOLIFY}") String shopName,
            @Value("${aihub.shop.label:AI TOOLIFY SHOP}") String shopLabel,
            @Value("${aihub.shop.telegram-username:@AITOOLIFY_BOT}") String telegramUsername,
            @Value("${aihub.shop.telegram-url:https://t.me/AITOOLIFY_BOT}") String telegramUrl,
            @Value("${aihub.shop.qr-image-path:/images/contact/aitoolify-telegram-qr.png}") String qrImagePath,
            FavoriteTutorialService favorites) {
        this.shopContactConfig = ShopContactConfig.of(shopName, shopLabel, telegramUsername, telegramUrl, qrImagePath);
        this.favorites = favorites;
    }

    @ModelAttribute("shopContact")
    public ShopContactConfig shopContact() {
        return shopContactConfig;
    }

    @ModelAttribute("navAuthenticated")
    public boolean navAuthenticated(Authentication authentication) {
        return isAuthenticated(authentication);
    }

    @ModelAttribute("navIsAdmin")
    public boolean navIsAdmin(Authentication authentication) {
        if (!isAuthenticated(authentication)) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }

    @ModelAttribute("navDisplayName")
    public String navDisplayName(Authentication authentication) {
        if (!isAuthenticated(authentication)) {
            return "";
        }
        if (authentication.getPrincipal() instanceof AiHubPrincipal principal
                && principal.getDisplayName() != null && !principal.getDisplayName().isBlank()) {
            return principal.getDisplayName();
        }
        return authentication.getName();
    }

    @ModelAttribute
    public void populateMemberFavorites(Authentication authentication, Model model) {
        if (!isAuthenticated(authentication) || navIsAdmin(authentication)) {
            model.addAttribute("savedTutorialIds", Set.of());
            model.addAttribute("navFavoriteCount", 0L);
            return;
        }
        Set<Long> ids = favorites.getSavedTutorialIds(authentication.getName());
        Set<Long> safeIds = ids == null ? Set.of() : ids;
        model.addAttribute("savedTutorialIds", safeIds);
        model.addAttribute("navFavoriteCount", (long) safeIds.size());
    }

    private boolean isAuthenticated(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }
}
