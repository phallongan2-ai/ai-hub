package com.aicreator.aihub.config;

import java.time.LocalDateTime;

import com.aicreator.aihub.model.Tutorial;

/**
 * Curated factory and reusable prompts for Featured Tutorial #02 (Chinese music AI combo workflow).
 */
public final class Tutorial02Catalog {

    public static final String TITLE = "Using AI Combo to Create Chinese Music for Beginners";

    public static final String DESCRIPTION =
            "Learn how to create an original Chinese song (月下相思 / Longing Under the Moon) from scratch using ChatGPT, Google Antigravity, Suno AI, and Google Flow. Turn your ideas into cinematic music videos and learn how to share them on YouTube.";

    public static final String TOOLS_USED = "ChatGPT, Google Antigravity, Suno AI, Google Flow, YouTube";

    public static final String DURATION = "3:47";

    public static final String SUNO_STYLE_PROMPT =
            "Chinese Guofeng fantasy ballad, guzheng, bamboo flute dizi, ethereal female vocals, emotional melody, cinematic strings, ancient romance, poetic rhymes, 76 BPM.";

    public static final String MAIN_CHATGPT_PROMPT = """
            Write an original Chinese Guofeng ballad titled "月下相思" (Longing Under the Moon) for a beginner creating music with Suno AI v6.

            Provide:
            1) Structured Chinese lyrics with [Verse 1], [Chorus], and [Outro] tags using simple, poetic, singable lines about a moonlit mountain pavilion, floating golden lanterns, and timeless longing.
            2) A concise Suno v6 style prompt under 180 characters covering guzheng, bamboo flute (dizi), ethereal female vocals, cinematic strings, and 76 BPM.
            3) Line-by-line Pinyin pronunciation and natural English translation so non-Mandarin speakers can follow every phrase.""";

    public static final String ANTIGRAVITY_AUTOMATION_PROMPT = """
            Help me prepare my Chinese song project '月下相思 (Longing Under the Moon)' for Suno AI v6 and Google Flow:
            Style: Chinese Guofeng fantasy ballad, guzheng, bamboo flute dizi, ethereal female vocals, emotional melody, cinematic strings, ancient romance, poetic rhymes, 76 BPM.
            Chorus: 月下相思夜未央 / 千山万水念君郎 / 愿随明月到君旁 / 一生一世不相忘.""";

    public static final String GOOGLE_FLOW_VISUAL_PROMPT = """
            Cinematic slow-motion 16:9 shot in an ancient Chinese moonlit mountain pavilion. An adult Chinese woman wearing flowing white and pale-blue traditional Hanfu stands gracefully on a carved stone terrace under a glowing full moon, warm golden floating lanterns drifting upward across misty peaks and tranquil river reflections, gentle breeze moving silk sleeves and lotus petals, ultra-detailed film lighting, smooth slow push-in camera movement.""";

    public static final String STEPS_CONTENT = String.join("\n",
            "Step 1 — Open ChatGPT and write a clear request for a Chinese Guofeng song about moonlight, Hanfu, mountains, and floating lanterns.",
            "Step 2 — Generate structured Chinese lyrics (月下相思), Pinyin pronunciation, English translation, and a concise 157-character Suno v6 style prompt.",
            "Step 3 — Copy the generated Chinese lyrics and music style tags to your clipboard.",
            "Step 4 — Open Google Antigravity Web (https://antigravity.google.com/remote), start a New Conversation, paste your song concept, and generate an organized Suno & Google Flow production kit.",
            "Step 5 — Open Suno AI, switch to Custom / Advanced v6 mode, and enter your Lyrics, Style of Music, and Song Title (月下相思).",
            "Step 6 — Generate two complete song variations, compare vocal clarity during the chorus, pick your favorite take, and download the lossless WAV file.",
            "Step 7 — Open Google Flow, enter consistent visual prompts featuring moonlit Chinese fantasy landscapes, Hanfu silk motion, and floating golden lanterns, and generate cohesive 16:9 scenes.",
            "Step 8 — Combine your Google Flow video clips and downloaded Suno WAV audio in a video editor timeline and export a finished 1080p MP4 music video.",
            "Step 9 — Open YouTube Studio to upload your music video, configure your title, lyrics description, custom 1280×720 thumbnail, and visibility settings.");

    private Tutorial02Catalog() {
    }

    public static Tutorial create() {
        return createWithDuration(DURATION);
    }

    public static Tutorial createWithDuration(String duration) {
        Tutorial tutorial = new Tutorial();
        tutorial.setTitle(TITLE);
        tutorial.setDescription(DESCRIPTION);
        tutorial.setCategory("Music AI / Video AI");
        tutorial.setDifficulty("Beginner");
        tutorial.setDuration(duration);
        tutorial.setEstimatedTime("25–35 minutes");
        tutorial.setThumbnailUrl("/images/tutorials/chinese-music-ai-combo-thumbnail.jpg");
        tutorial.setVideoEmbedUrl("/videos/Using_AI_Combo_to_Create_Chinese_Music_for_Beginners.mp4");
        tutorial.setAudioPreviewUrl("/audio/yue_xia_xiang_si.mp3");
        tutorial.setToolsUsed(TOOLS_USED);
        tutorial.setFeatured(true);
        tutorial.setPinOrder(2);
        LocalDateTime now = LocalDateTime.now();
        tutorial.setPinnedAt(now);
        tutorial.setPublishedAt(now);
        tutorial.setStepsContent(STEPS_CONTENT);
        tutorial.setPromptText(MAIN_CHATGPT_PROMPT);
        return tutorial;
    }
}
