package com.aicreator.aihub.service;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Central mapping between AI tool names (and aliases) and their verified official
 * brand logo assets under {@code /images/logos/}. Falls back to a neutral tool icon
 * when an official logo cannot be verified or resolved.
 */
public final class ToolLogoRegistry {

    public static final String NEUTRAL_LOGO_PATH = "/images/logos/neutral-tool.svg";

    private record LogoSpec(String logoUrl, String darkLogoUrl, boolean lightSurface) {
    }

    public record ToolBadge(String name, String logoUrl, String darkLogoUrl, boolean lightSurface, boolean official) {
        public boolean hasDarkLogo() {
            return darkLogoUrl != null && !darkLogoUrl.isBlank();
        }
    }

    private static final Map<String, LogoSpec> REGISTRY;

    static {
        Map<String, LogoSpec> specs = new LinkedHashMap<>();

        // Active tools in AI Hub catalog and tutorials
        register(specs, new LogoSpec("/images/logos/capcut.png", null, false), "capcut");
        register(specs, new LogoSpec("/images/logos/runway.png", null, false), "runway", "runwayml", "runway ml");
        register(specs, new LogoSpec("/images/logos/google-flow.png", null, false), "google flow", "flow");
        register(specs, new LogoSpec("/images/logos/pika.png", null, false), "pika", "pika labs", "pika art");
        register(specs, new LogoSpec("/images/logos/heygen.png", null, true), "heygen");
        register(specs, new LogoSpec("/images/logos/suno.png", null, false), "suno", "suno ai");
        register(specs, new LogoSpec("/images/logos/moises.svg", null, false), "moises", "moises ai");
        register(specs, new LogoSpec("/images/logos/aiva.png", null, true), "aiva");
        register(specs, new LogoSpec("/images/logos/elevenlabs.svg", null, false), "elevenlabs", "eleven labs");
        register(specs, new LogoSpec("/images/logos/vbee.svg", null, false), "vbee", "vbee aivoice", "vbee ai voice");
        register(specs, new LogoSpec("/images/logos/adobe-firefly.svg", null, false), "adobe firefly", "firefly");
        register(specs, new LogoSpec("/images/logos/descript.svg", null, false), "descript");
        register(specs, new LogoSpec("/images/logos/chatgpt.png", null, true), "chatgpt", "openai", "openai chatgpt");
        register(specs, new LogoSpec("/images/logos/antigravity.png", null, true), "google antigravity", "antigravity");
        register(specs, new LogoSpec("/images/logos/youtube.svg", null, true), "youtube");
        register(specs, new LogoSpec("/images/logos/distrokid.svg", "/images/logos/distrokid-dark.svg", false), "distrokid");
        register(specs, new LogoSpec("/images/logos/ai-hub.svg", null, false), "ai hub", "aihub");

        // Pre-mapped official logos for additional AI tools
        register(specs, new LogoSpec("/images/logos/gemini.png", null, true), "google gemini", "gemini");
        register(specs, new LogoSpec("/images/logos/udio.png", null, true), "udio", "udio ai");
        register(specs, new LogoSpec("/images/logos/kling-ai.png", null, false), "kling", "kling ai");
        register(specs, new LogoSpec("/images/logos/hailuo-ai.png", null, false), "hailuo", "hailuo ai");
        register(specs, new LogoSpec("/images/logos/canva.png", null, false), "canva");

        REGISTRY = Collections.unmodifiableMap(specs);
    }

    private ToolLogoRegistry() {
    }

    private static void register(Map<String, LogoSpec> specs, LogoSpec spec, String... aliases) {
        for (String alias : aliases) {
            specs.put(normalize(alias), spec);
        }
    }

    public static ToolBadge resolve(String toolName) {
        return resolve(toolName, null);
    }

    public static ToolBadge resolve(String toolName, String explicitLogoUrl) {
        String displayName = (toolName == null || toolName.isBlank()) ? "AI Tool" : toolName.strip();
        LogoSpec spec = REGISTRY.get(normalize(displayName));
        if (spec != null && (explicitLogoUrl == null || explicitLogoUrl.isBlank()
                || explicitLogoUrl.strip().startsWith("/images/logos/"))) {
            return new ToolBadge(displayName, spec.logoUrl(), spec.darkLogoUrl(), spec.lightSurface(), true);
        }
        String safeExplicit = MediaLinks.logo(explicitLogoUrl);
        if (safeExplicit != null) {
            return new ToolBadge(displayName, safeExplicit, null, true, true);
        }
        if (spec != null) {
            return new ToolBadge(displayName, spec.logoUrl(), spec.darkLogoUrl(), spec.lightSurface(), true);
        }
        return new ToolBadge(displayName, NEUTRAL_LOGO_PATH, null, true, false);
    }

    public static List<ToolBadge> resolveList(String commaSeparatedTools) {
        if (commaSeparatedTools == null || commaSeparatedTools.isBlank()) {
            return List.of();
        }
        return Arrays.stream(commaSeparatedTools.split(","))
                .map(String::strip)
                .filter(name -> !name.isEmpty())
                .map(ToolLogoRegistry::resolve)
                .toList();
    }

    public static Collection<String> registeredAssetPaths() {
        Set<String> paths = new LinkedHashSet<>();
        paths.add(NEUTRAL_LOGO_PATH);
        for (LogoSpec spec : REGISTRY.values()) {
            paths.add(spec.logoUrl());
            if (spec.darkLogoUrl() != null) {
                paths.add(spec.darkLogoUrl());
            }
        }
        return Collections.unmodifiableSet(paths);
    }

    private static String normalize(String value) {
        return value == null
                ? ""
                : value.strip().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }
}
