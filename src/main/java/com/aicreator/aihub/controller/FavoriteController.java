package com.aicreator.aihub.controller;

import java.util.List;
import java.util.Map;

import com.aicreator.aihub.model.FavoriteTutorial;
import com.aicreator.aihub.service.FavoriteTutorialService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Spring MVC controller for {@code ROLE_USER} tutorial bookmarking ({@code /favorites}),
 * supporting both standard form redirects with open-redirect validation and progressive
 * JSON responses for AJAX toggle actions.
 */
@Controller
public class FavoriteController {
    private final FavoriteTutorialService favoriteService;

    public FavoriteController(FavoriteTutorialService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @GetMapping("/favorites")
    public String list(Authentication authentication, Model model) {
        String username = requireUsername(authentication);
        List<FavoriteTutorial> items = favoriteService.listForUser(username);
        model.addAttribute("favorites", items);
        model.addAttribute("favoriteCount", items.size());
        return "favorites";
    }

    @PostMapping("/favorites/{tutorialId}")
    public String save(@PathVariable long tutorialId,
                       @RequestParam(required = false) String returnTo,
                       Authentication authentication,
                       RedirectAttributes redirect) {
        String username = requireUsername(authentication);
        boolean added = favoriteService.saveFavorite(username, tutorialId);
        redirect.addFlashAttribute("success",
                added ? "Saved tutorial to My Favorites." : "Tutorial is already in My Favorites.");
        return "redirect:" + safeReturnUrl(returnTo, "/tutorials/" + tutorialId);
    }

    @PostMapping("/favorites/{tutorialId}/remove")
    public String remove(@PathVariable long tutorialId,
                         @RequestParam(required = false) String returnTo,
                         Authentication authentication,
                         RedirectAttributes redirect) {
        String username = requireUsername(authentication);
        favoriteService.removeFavorite(username, tutorialId);
        redirect.addFlashAttribute("success", "Removed tutorial from My Favorites.");
        return "redirect:" + safeReturnUrl(returnTo, "/favorites");
    }

    @PostMapping("/favorites/{tutorialId}/toggle")
    public Object toggle(@PathVariable long tutorialId,
                         @RequestParam(required = false) String returnTo,
                         Authentication authentication,
                         HttpServletRequest request,
                         RedirectAttributes redirect) {
        String username = requireUsername(authentication);
        boolean saved = favoriteService.toggleFavorite(username, tutorialId);
        String message = saved ? "Saved tutorial to My Favorites." : "Removed tutorial from My Favorites.";

        String requestedWith = request.getHeader("X-Requested-With");
        String accept = request.getHeader("Accept");
        if ("XMLHttpRequest".equalsIgnoreCase(requestedWith)
                || (accept != null && accept.contains("application/json"))) {
            long count = favoriteService.countForUser(username);
            return ResponseEntity.ok(Map.of(
                    "saved", saved,
                    "count", count,
                    "message", message
            ));
        }

        redirect.addFlashAttribute("success", message);
        return "redirect:" + safeReturnUrl(returnTo, "/tutorials/" + tutorialId);
    }

    private String requireUsername(Authentication authentication) {
        if (authentication == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return authentication.getName();
    }

    static String safeReturnUrl(String returnTo, String fallback) {
        if (returnTo == null || returnTo.isBlank()) {
            return fallback;
        }
        String trimmed = returnTo.strip();
        if (!trimmed.startsWith("/") || trimmed.startsWith("//")
                || trimmed.contains("\\")) {
            return fallback;
        }
        for (int i = 0; i < trimmed.length(); i++) {
            char ch = trimmed.charAt(i);
            if (Character.isISOControl(ch)) {
                return fallback;
            }
        }
        return trimmed;
    }
}
