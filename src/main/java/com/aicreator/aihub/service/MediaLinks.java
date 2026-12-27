package com.aicreator.aihub.service;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Strict URL and static asset path sanitizer for external provider links, official YouTube/TikTok
 * video embeds, and curated local media assets ({@code /videos/}, {@code /audio/}, {@code /images/}).
 * Prevents unsafe schemes (e.g., {@code javascript:}, {@code file:}) and directory traversal ({@code ..}).
 */
public final class MediaLinks {
    private static final Set<String> YOUTUBE_EMBED_HOSTS = Set.of(
            "www.youtube.com", "youtube.com", "www.youtube-nocookie.com", "youtube-nocookie.com");
    private static final Set<String> TIKTOK_HOSTS = Set.of("www.tiktok.com", "tiktok.com");
    private static final Pattern YOUTUBE_EMBED = Pattern.compile("/embed/([A-Za-z0-9_-]{11})");
    private static final Pattern TIKTOK_EMBED = Pattern.compile("/(?:player/v1|embed/v2)/([0-9]{10,22})");
    private static final Pattern YOUTUBE_WATCH = Pattern.compile("v=([A-Za-z0-9_-]{11})");
    private static final Pattern TIKTOK_WATCH = Pattern.compile("/@[A-Za-z0-9._]+/video/[0-9]{10,22}");
    private static final Pattern LOCAL_LOGO = Pattern.compile("^/images/logos/[a-z0-9-]+\\.(?:svg|png|webp)$");
    private static final Pattern LOCAL_AUDIO = Pattern.compile("^/audio/[A-Za-z0-9._-]+\\.(?:mp3|wav|ogg)$");
    private static final Pattern LOCAL_VIDEO = Pattern.compile("^/videos/[A-Za-z0-9._-]+\\.(?:mp4|webm)$");
    private static final Pattern LOCAL_THUMBNAIL = Pattern.compile("^/images/(?:tutorials/)?[A-Za-z0-9._-]+\\.(?:png|jpg|jpeg|webp)$");

    private MediaLinks() {
    }

    public static String localAudio(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.strip();
        if (trimmed.isEmpty() || trimmed.length() > 512 || trimmed.contains("..")) {
            return null;
        }
        return LOCAL_AUDIO.matcher(trimmed).matches() ? trimmed : null;
    }

    public static String localVideo(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.strip();
        if (trimmed.isEmpty() || trimmed.length() > 512 || trimmed.contains("..")) {
            return null;
        }
        return LOCAL_VIDEO.matcher(trimmed).matches() ? trimmed : null;
    }

    public static boolean isValidTutorialVideo(String value) {
        return embed(value) != null || localVideo(value) != null;
    }

    public static String thumbnail(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.strip();
        if (trimmed.isEmpty() || trimmed.length() > 512) {
            return null;
        }
        if (!trimmed.contains("..") && LOCAL_THUMBNAIL.matcher(trimmed).matches()) {
            return trimmed;
        }
        return external(trimmed);
    }

    public static String logo(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.strip();
        if (trimmed.isEmpty() || trimmed.length() > 512) {
            return null;
        }
        if (LOCAL_LOGO.matcher(trimmed).matches()) {
            return trimmed;
        }
        return external(trimmed);
    }

    public static String external(String value) {
        if (value == null || value.length() > 2048) {
            return null;
        }
        try {
            URI uri = new URI(value.strip());
            String host = uri.getHost();
            if (!"https".equalsIgnoreCase(uri.getScheme()) || host == null || !host.contains(".")
                    || uri.getRawUserInfo() != null || (uri.getPort() != -1 && uri.getPort() != 443)) {
                return null;
            }
            return uri.toASCIIString();
        } catch (URISyntaxException exception) {
            return null;
        }
    }

    public static String embed(String value) {
        String link = external(value);
        if (link == null) {
            return null;
        }
        URI uri = URI.create(link);
        String host = uri.getHost().toLowerCase(java.util.Locale.ROOT);
        Matcher youtube = YOUTUBE_EMBED.matcher(uri.getRawPath());
        if (YOUTUBE_EMBED_HOSTS.contains(host) && youtube.matches()) {
            return "https://www.youtube-nocookie.com/embed/" + youtube.group(1);
        }
        Matcher tiktok = TIKTOK_EMBED.matcher(uri.getRawPath());
        if (TIKTOK_HOSTS.contains(host) && tiktok.matches()) {
            return "https://www.tiktok.com/player/v1/" + tiktok.group(1);
        }
        return null;
    }

    public static String watch(String value) {
        String normalized = embed(value);
        if (normalized != null) {
            String id = normalized.substring(normalized.lastIndexOf('/') + 1);
            return normalized.startsWith("https://www.youtube-nocookie.com/")
                    ? "https://www.youtube.com/watch?v=" + id : "https://www.tiktok.com/share/video/" + id;
        }
        // Older rows can contain a watch URL instead of an embed URL.
        String link = external(value);
        if (link == null) {
            return null;
        }
        URI uri = URI.create(link);
        String host = uri.getHost().toLowerCase(java.util.Locale.ROOT);
        if ((host.equals("www.youtube.com") || host.equals("youtube.com"))
                && "/watch".equals(uri.getRawPath()) && uri.getRawQuery() != null) {
            for (String part : uri.getRawQuery().split("&")) {
                Matcher video = YOUTUBE_WATCH.matcher(part);
                if (video.matches()) {
                    return "https://www.youtube.com/watch?" + part;
                }
            }
        }
        if (host.equals("youtu.be") && uri.getRawPath().matches("/[A-Za-z0-9_-]{11}")) {
            return "https://www.youtube.com/watch?v=" + uri.getRawPath().substring(1);
        }
        if (TIKTOK_HOSTS.contains(host) && TIKTOK_WATCH.matcher(uri.getRawPath()).matches()) {
            return "https://www.tiktok.com" + uri.getRawPath();
        }
        return null;
    }
}
