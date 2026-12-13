package com.aicreator.aihub;

import com.aicreator.aihub.config.Tutorial02Catalog;
import com.aicreator.aihub.service.MediaLinks;
import com.aicreator.aihub.service.ToolLogoRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class MediaLinksTests {
    @Test
    void normalizesOfficialYoutubeAndTiktokPlayersAndWatchLinks() {
        String youtube = "https://www.youtube.com/embed/Ab123456789?feature=shared";
        String tiktok = "https://www.tiktok.com/embed/v2/1234567890123456789";
        assertThat(MediaLinks.embed(youtube)).isEqualTo("https://www.youtube-nocookie.com/embed/Ab123456789");
        assertThat(MediaLinks.watch(youtube)).isEqualTo("https://www.youtube.com/watch?v=Ab123456789");
        assertThat(MediaLinks.embed(tiktok)).isEqualTo("https://www.tiktok.com/player/v1/1234567890123456789");
        assertThat(MediaLinks.watch(tiktok)).isEqualTo("https://www.tiktok.com/share/video/1234567890123456789");
    }

    @ParameterizedTest
    @ValueSource(strings = {"https://www.youtube.com/watch?v=Ab123456789", "https://youtu.be/Ab123456789"})
    void legacyVideoOffersWatchLinkOnly(String url) {
        assertThat(MediaLinks.embed(url)).isNull();
        assertThat(MediaLinks.watch(url)).isEqualTo("https://www.youtube.com/watch?v=Ab123456789");
    }

    @ParameterizedTest
    @ValueSource(strings = {"http://www.youtube.com/embed/Ab123456789", "https://example.org/embed/Ab123456789",
            "https://www.youtube.com/channel/Ab123456789", "/relative/path", "not a link"})
    void unsupportedVideoUrlsDoNotReachIframeOrFallback(String value) {
        assertThat(MediaLinks.embed(value)).isNull();
        assertThat(MediaLinks.watch(value)).isNull();
    }

    @Test
    void referencesRequireAbsoluteHttpsLinks() {
        assertThat(MediaLinks.external("https://example.org/plans")).isEqualTo("https://example.org/plans");
        assertThat(MediaLinks.external("file:///plans")).isNull();
        assertThat(MediaLinks.external("http://example.org/plans")).isNull();
        assertThat(MediaLinks.external(null)).isNull();
    }

    @Test
    void logosAllowCuratedLocalAssetsAndHttpsUrlsOnly() {
        assertThat(MediaLinks.logo("/images/logos/capcut.svg")).isEqualTo("/images/logos/capcut.svg");
        assertThat(MediaLinks.logo("/images/logos/capcut.png")).isEqualTo("/images/logos/capcut.png");
        assertThat(MediaLinks.logo("https://example.org/logo.png")).isEqualTo("https://example.org/logo.png");
        assertThat(MediaLinks.logo("http://example.org/logo.png")).isNull();
        assertThat(MediaLinks.logo("/images/logos/../studio.webp")).isNull();
        assertThat(MediaLinks.logo("javascript:alert(1)")).isNull();
        assertThat(MediaLinks.logo("   ")).isNull();
    }

    @Test
    void localVideosAndThumbnailsValidateSafePathsOnly() {
        assertThat(MediaLinks.localVideo("/videos/AI_Combo_Music_Video_Beginners_Guide.mp4"))
                .isEqualTo("/videos/AI_Combo_Music_Video_Beginners_Guide.mp4");
        assertThat(MediaLinks.isValidTutorialVideo("/videos/AI_Combo_Music_Video_Beginners_Guide.mp4")).isTrue();
        assertThat(MediaLinks.isValidTutorialVideo("https://www.youtube.com/embed/Ab123456789")).isTrue();
        assertThat(MediaLinks.localVideo("/videos/../secret.mp4")).isNull();
        assertThat(MediaLinks.localVideo("/videos/clip.avi")).isNull();
        assertThat(MediaLinks.localVideo("https://example.org/video.mp4")).isNull();

        assertThat(MediaLinks.thumbnail("/images/tutorials/ai-combo-music-video-thumbnail.png"))
                .isEqualTo("/images/tutorials/ai-combo-music-video-thumbnail.png");
        assertThat(MediaLinks.thumbnail("https://example.org/thumb.png"))
                .isEqualTo("https://example.org/thumb.png");
        assertThat(MediaLinks.thumbnail("/images/tutorials/../secret.png")).isNull();
        assertThat(MediaLinks.thumbnail("javascript:alert(1)")).isNull();

        assertThat(MediaLinks.localAudio("/audio/yue_xia_xiang_si.mp3"))
                .isEqualTo("/audio/yue_xia_xiang_si.mp3");
        assertThat(MediaLinks.localAudio("/audio/../secret.mp3")).isNull();
        assertThat(MediaLinks.localAudio("/audio/song.exe")).isNull();

        assertThat(ToolLogoRegistry.resolveList("ChatGPT, Google Antigravity, Suno AI, Google Flow, YouTube"))
                .extracting(ToolLogoRegistry.ToolBadge::logoUrl)
                .contains("/images/logos/chatgpt.png", "/images/logos/antigravity.png",
                        "/images/logos/suno.png", "/images/logos/google-flow.png", "/images/logos/youtube.svg");
        assertThat(Tutorial02Catalog.SUNO_STYLE_PROMPT.length()).isLessThan(200);
    }
}
