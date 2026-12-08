package com.aicreator.aihub.config;

import com.aicreator.aihub.service.MediaLinks;
import org.springframework.core.io.ClassPathResource;

/**
 * Centralized configuration for the AI TOOLIFY Telegram shop contact section.
 */
public record ShopContactConfig(
        String name,
        String label,
        String telegramUsername,
        String telegramUrl,
        String qrImagePath,
        boolean qrImageAvailable) {

    public static ShopContactConfig of(String name, String label, String telegramUsername,
                                       String telegramUrl, String qrImagePath) {
        String safeName = normalizeOrDefault(name, "AI TOOLIFY");
        String safeLabel = normalizeOrDefault(label, "AI TOOLIFY SHOP");
        String safeUsername = normalizeOrDefault(telegramUsername, "@AITOOLIFY_BOT");
        String safeUrl = MediaLinks.external(telegramUrl);
        String cleanQrPath = sanitizeContactPath(qrImagePath);
        boolean qrAvailable = cleanQrPath != null && new ClassPathResource("static" + cleanQrPath).exists();
        return new ShopContactConfig(safeName, safeLabel, safeUsername, safeUrl, cleanQrPath, qrAvailable);
    }

    public String safeTelegramUrl() {
        return MediaLinks.external(telegramUrl);
    }

    private static String normalizeOrDefault(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value.strip();
    }

    private static String sanitizeContactPath(String path) {
        if (path == null) {
            return null;
        }
        String trimmed = path.strip();
        if (trimmed.startsWith("/images/contact/") && !trimmed.contains("..")) {
            return trimmed;
        }
        return null;
    }
}
