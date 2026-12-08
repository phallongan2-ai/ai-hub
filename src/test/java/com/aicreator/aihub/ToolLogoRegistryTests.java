package com.aicreator.aihub;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.aicreator.aihub.model.AiDeal;
import com.aicreator.aihub.model.Tutorial;
import com.aicreator.aihub.service.ToolLogoRegistry;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ToolLogoRegistryTests {

    @Test
    void everyRegisteredLogoAssetExistsAndIsNonEmpty() throws Exception {
        Path staticRoot = Path.of("src", "main", "resources", "static");
        for (String webPath : ToolLogoRegistry.registeredAssetPaths()) {
            assertThat(webPath).startsWith("/images/logos/");
            Path file = staticRoot.resolve(webPath.substring(1));
            assertThat(file).exists().isRegularFile();
            assertThat(Files.size(file)).isGreaterThan(100L);
        }
    }

    @Test
    void resolvesCanonicalAndAliasNamesConsistently() {
        ToolLogoRegistry.ToolBadge chatgpt = ToolLogoRegistry.resolve("chatgpt");
        assertThat(chatgpt.official()).isTrue();
        assertThat(chatgpt.logoUrl()).isEqualTo("/images/logos/chatgpt.png");
        assertThat(chatgpt.lightSurface()).isTrue();

        ToolLogoRegistry.ToolBadge openai = ToolLogoRegistry.resolve("OpenAI");
        assertThat(openai.logoUrl()).isEqualTo(chatgpt.logoUrl());

        ToolLogoRegistry.ToolBadge antigravity = ToolLogoRegistry.resolve("Google Antigravity");
        assertThat(antigravity.official()).isTrue();
        assertThat(antigravity.logoUrl()).isEqualTo("/images/logos/antigravity.png");

        ToolLogoRegistry.ToolBadge flow = ToolLogoRegistry.resolve("Google Flow");
        assertThat(flow.official()).isTrue();
        assertThat(flow.logoUrl()).isEqualTo("/images/logos/google-flow.png");

        ToolLogoRegistry.ToolBadge distrokid = ToolLogoRegistry.resolve("DistroKid");
        assertThat(distrokid.official()).isTrue();
        assertThat(distrokid.logoUrl()).isEqualTo("/images/logos/distrokid.svg");
        assertThat(distrokid.hasDarkLogo()).isTrue();
        assertThat(distrokid.darkLogoUrl()).isEqualTo("/images/logos/distrokid-dark.svg");
    }

    @Test
    void fallsBackToNeutralToolIconForUnverifiedOrUnknownTools() {
        ToolLogoRegistry.ToolBadge luma = ToolLogoRegistry.resolve("Luma AI");
        assertThat(luma.official()).isFalse();
        assertThat(luma.logoUrl()).isEqualTo(ToolLogoRegistry.NEUTRAL_LOGO_PATH);

        ToolLogoRegistry.ToolBadge unknown = ToolLogoRegistry.resolve("BrandNewUnknownTool");
        assertThat(unknown.official()).isFalse();
        assertThat(unknown.logoUrl()).isEqualTo(ToolLogoRegistry.NEUTRAL_LOGO_PATH);

        AiDeal customDeal = new AiDeal();
        customDeal.setToolName("Experimental Studio");
        assertThat(customDeal.getToolBadge().logoUrl()).isEqualTo(ToolLogoRegistry.NEUTRAL_LOGO_PATH);
    }

    @Test
    void parsesTutorialToolsUsedIntoOfficialBadges() {
        Tutorial tutorial = new Tutorial();
        tutorial.setToolsUsed("ChatGPT, Google Antigravity, Google Flow, YouTube, DistroKid");
        List<ToolLogoRegistry.ToolBadge> badges = tutorial.getToolBadges();
        assertThat(badges).hasSize(5);
        assertThat(badges).extracting(ToolLogoRegistry.ToolBadge::name)
                .containsExactly("ChatGPT", "Google Antigravity", "Google Flow", "YouTube", "DistroKid");
        assertThat(badges).allMatch(ToolLogoRegistry.ToolBadge::official);
    }
}
