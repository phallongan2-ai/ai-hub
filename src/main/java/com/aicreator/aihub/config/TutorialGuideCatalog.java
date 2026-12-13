package com.aicreator.aihub.config;

import java.util.List;

import com.aicreator.aihub.model.Tutorial;

/**
 * Rich, interactive guide data (verified free/paid plans, step breakdown,
 * video chapters, expandable prompts, synchronized lyrics, FAQ, mistakes,
 * and completion checklist) for Tutorial #02.
 */
public final class TutorialGuideCatalog {

    public record PlanInfo(String toolName, String freeTier, String paidTier, String officialUrl,
                           String highlights) {
    }

    public record WorkflowStep(int stepNumber, String tool, String title, String description, String tip) {
    }

    public record VideoChapter(String timestamp, int seconds, String title, String summary) {
    }

    public record PromptSection(String id, String title, String tool, String badgeText, String promptBody,
                                boolean defaultOpen) {
    }

    public record LyricLine(String zh, String pinyin, String en) {
    }

    public record LyricStanza(String label, List<LyricLine> lines) {
    }

    public record ToolAction(String name, String url, String tag) {
    }

    public record FaqItem(String question, String answer) {
    }

    public record MistakeItem(String mistake, String solution) {
    }

    public record ChecklistItem(String key, String label) {
    }

    public record RichGuide(
            String songTitle,
            String songEnglishTitle,
            String songMetadata,
            String sunoSongUrl,
            String fullLyricsCopyText,
            List<LyricStanza> lyricsStanzas,
            List<PlanInfo> verifiedPlans,
            List<VideoChapter> chapters,
            List<WorkflowStep> workflowSteps,
            List<PromptSection> promptSections,
            List<ToolAction> toolLinks,
            List<FaqItem> faqs,
            List<MistakeItem> commonMistakes,
            List<ChecklistItem> checklistItems
    ) {
    }

    private static final RichGuide TUTORIAL_02_GUIDE = buildTutorial02Guide();

    private TutorialGuideCatalog() {
    }

    public static RichGuide forTutorial(Tutorial tutorial) {
        if (tutorial == null || tutorial.getTitle() == null) {
            return null;
        }
        if (Tutorial02Catalog.TITLE.equals(tutorial.getTitle())) {
            return TUTORIAL_02_GUIDE;
        }
        return null;
    }

    private static RichGuide buildTutorial02Guide() {
        List<PlanInfo> plans = List.of(
                new PlanInfo(
                        "ChatGPT",
                        "Free ($0/mo): Core chat, web browsing, and everyday text generation limits.",
                        "Go (~$8/mo regional) · Plus ($20/mo): Higher usage caps, deeper memory, and advanced models.",
                        "https://chatgpt.com/",
                        "Free tier is all you need to draft poetic Chinese lyrics, Pinyin, English translations, and Suno tags."
                ),
                new PlanInfo(
                        "Google Antigravity Web",
                        "Web workspace access with signed-in Google account to start conversations and coordinate AI prompts.",
                        "Included with supported Antigravity / Google workspace access.",
                        "https://antigravity.google.com/remote",
                        "Organizes your ChatGPT ideas into clean production kits ready for Suno AI and Google Flow."
                ),
                new PlanInfo(
                        "Suno AI",
                        "Free ($0/mo): 50 credits/day (non-rollover), non-commercial listening only, no WAV downloads.",
                        "Pro ($10/mo monthly · $8/mo billed annually at $96): 2,500 credits/mo, WAV downloads, commercial rights.",
                        "https://suno.com/pricing",
                        "Commercial usage rights apply to tracks generated while maintaining an active Pro, Premier, or Platinum plan."
                ),
                new PlanInfo(
                        "Google Flow",
                        "Free (18+): 50 daily credits for creating short AI video clips (watermarked in selected regions).",
                        "Google AI Plus ($4.99/mo) · Google AI Pro ($19.99/mo · student discounts available via SheerID).",
                        "https://flow.google.com/",
                        "Ideal for generating consistent 16:9 Chinese fantasy scenes of Hanfu robes, lanterns, mountains, and moonlight."
                ),
                new PlanInfo(
                        "YouTube Studio",
                        "Free ($0): Create your channel, upload 1080p MP4 music videos, add custom thumbnails, and publish globally.",
                        "No paid YouTube plan needed to share your original music videos.",
                        "https://studio.youtube.com/",
                        "Always review copyright checks as Unlisted first before switching your music video to Public."
                )
        );

        List<VideoChapter> chapters = List.of(
                new VideoChapter("0:00", 0, "Chapter 1 — Introduction", "Preview of 月下相思 (Longing Under the Moon) and what you will create."),
                new VideoChapter("0:25", 25, "Chapter 2 — 5-Tool Workflow Overview", "How ChatGPT, Antigravity Web, Suno AI, Google Flow, and YouTube work together."),
                new VideoChapter("1:02", 62, "Chapter 3 — ChatGPT", "Generate Chinese lyrics, Pinyin, English meaning, and a concise 157-char Suno prompt."),
                new VideoChapter("1:26", 86, "Chapter 4 — Google Antigravity Web", "Open antigravity.google.com/remote, start a New Conversation, and organize your kit."),
                new VideoChapter("1:49", 109, "Chapter 5 — Suno AI", "Enter Custom v6 settings, compare v1 vs v2 variations, and download WAV."),
                new VideoChapter("2:12", 132, "Chapter 6 — Google Flow & Assembly", "Generate matching Chinese fantasy clips and combine them with your WAV track."),
                new VideoChapter("2:41", 161, "Chapter 7 — YouTube Publishing", "Prepare your music video title, description, 1280×720 thumbnail, and visibility."),
                new VideoChapter("2:57", 177, "Chapter 8 — Final Result & Outro", "Uninterrupted chorus showcase with synced Chinese lyrics, Pinyin, and English.")
        );

        List<WorkflowStep> steps = List.of(
                new WorkflowStep(1, "ChatGPT", "Open ChatGPT & Describe Your Song Idea",
                        "Launch ChatGPT and describe a moonlit ancient Chinese fantasy ballad with guzheng, bamboo flute (dizi), and 76 BPM pacing.",
                        "Beginner tip: Write your request in plain English—ChatGPT handles the rhyming Chinese phrasing."),
                new WorkflowStep(2, "ChatGPT", "Generate Chinese Lyrics, Pinyin & Style Tags",
                        "Have ChatGPT output [Verse 1], [Chorus], and [Outro] blocks alongside line-by-line Pinyin and English translations, plus a concise Suno style prompt.",
                        "Keep your Suno style tag under 180 characters so Suno focuses strictly on instruments and mood."),
                new WorkflowStep(3, "ChatGPT", "Copy Your Lyrics & Style Prompt",
                        "Click Copy next to both the formatted Chinese lyrics and the 157-character Suno style box.",
                        "Make sure you only copy the clean tag line—not explanatory paragraphs."),
                new WorkflowStep(4, "Google Antigravity", "Coordinate Prompts in Antigravity Web",
                        "Open https://antigravity.google.com/remote, click + New Conversation, paste your song concept and chorus, and send it to organize a full production kit.",
                        "Antigravity Web keeps your Suno v6 and Google Flow prompts structured together in one workspace."),
                new WorkflowStep(5, "Suno AI", "Configure Suno AI Custom / Advanced v6 Mode",
                        "Open Suno Create, toggle Custom / Advanced v6 mode, and paste your Chinese lyrics, concise style prompt, and song title (月下相思).",
                        "Clean section brackets like [Verse 1] and [Chorus] help shape dynamic musical builds."),
                new WorkflowStep(6, "Suno AI", "Compare Variations & Download WAV",
                        "Click Create to generate two distinct versions, compare vocal pronunciation in the chorus, pick the winner (v1 · 3:44), and download WAV.",
                        "Check your Suno plan level before downloading lossless WAV masters for video editing."),
                new WorkflowStep(7, "Google Flow", "Generate Matching Chinese Fantasy Scenes",
                        "Open Google Flow and generate multiple 16:9 clips featuring white-and-blue Hanfu silk, moonlit stone pavilions, flowing rivers, and floating golden lanterns.",
                        "Reuse consistent color palette keywords (midnight blue, silver moonlight, lantern gold) in every shot prompt."),
                new WorkflowStep(8, "Video Editor", "Combine Flow Clips & Suno WAV Audio",
                        "Place your Google Flow clips in sequence on your video timeline, align cuts to the musical phrases of your WAV file, add synced lyrics/subtitles, and export a 1080p MP4.",
                        "Let gentle transitions carry between scenes while fading cleanly at the end of the chorus."),
                new WorkflowStep(9, "YouTube", "Share Your Music Video on YouTube",
                        "Open YouTube Studio, upload your exported 1080p MP4 music video, write a descriptive title and lyric credits, upload a custom 1280×720 thumbnail, and review as Unlisted before setting Public.",
                        "Always verify your video title and custom thumbnail look crisp on small mobile screens.")
        );

        List<PromptSection> prompts = List.of(
                new PromptSection(
                        "prompt-chatgpt",
                        "Prompt 1 — ChatGPT Chinese Lyrics & Suno v6 Generator",
                        "ChatGPT",
                        "Primary Prompt",
                        Tutorial02Catalog.MAIN_CHATGPT_PROMPT,
                        true
                ),
                new PromptSection(
                        "prompt-antigravity",
                        "Prompt 2 — Google Antigravity Web Prompt (antigravity.google.com/remote)",
                        "Google Antigravity",
                        "Web Workspace",
                        Tutorial02Catalog.ANTIGRAVITY_AUTOMATION_PROMPT,
                        false
                ),
                new PromptSection(
                        "prompt-suno-style",
                        "Prompt 3 — Suno AI v6 Style of Music Tag",
                        "Suno AI",
                        "157 / 200 chars",
                        Tutorial02Catalog.SUNO_STYLE_PROMPT,
                        false
                ),
                new PromptSection(
                        "prompt-flow",
                        "Prompt 4 — Google Flow Hanfu Moonlight Visual Prompt",
                        "Google Flow",
                        "16:9 Cinematic",
                        Tutorial02Catalog.GOOGLE_FLOW_VISUAL_PROMPT,
                        false
                )
        );

        List<LyricStanza> stanzas = List.of(
                new LyricStanza("Verse 1 — Part A", List.of(
                        new LyricLine("白衣如雪映月光", "Bái yī rú xuě yìng yuè guāng", "White robes like snow reflect the moonlight."),
                        new LyricLine("浅蓝罗袖染清霜", "Qiǎn lán luó xiù rǎn qīng shuāng", "Pale blue silk sleeves are tinged with clear frost."),
                        new LyricLine("远山如画入苍茫", "Yuǎn shān rú huà rù cāng máng", "Distant mountains melt like a painting into boundless mist."),
                        new LyricLine("一盏花灯寄情长", "Yī zhǎn huā dēng jì qíng cháng", "A single lotus lantern carries enduring devotion.")
                )),
                new LyricStanza("Verse 1 — Part B", List.of(
                        new LyricLine("晚风轻拂青丝扬", "Wǎn fēng qīng fú qīng sī yáng", "The evening breeze gently lifts dark strands of hair."),
                        new LyricLine("独倚长亭望远方", "Dú yǐ cháng tíng wàng yuǎn fāng", "Leaning alone against the pavilion, gazing far away."),
                        new LyricLine("玉笛悠悠诉离殇", "Yù dí yōu yōu sù lí shāng", "A jade flute lingers, voicing the sorrow of parting."),
                        new LyricLine("谁知相思落心上", "Shuí zhī xiāng sī luò xīn shàng", "Who knows how longing settles deep upon the heart?")
                )),
                new LyricStanza("Chorus (Peak Section · Featured Preview)", List.of(
                        new LyricLine("月下相思夜未央", "Yuè xià xiāng sī yè wèi yāng", "Longing beneath the moon, the night is far from over."),
                        new LyricLine("千山万水念君郎", "Qiān shān wàn shuǐ niàn jūn láng", "Across a thousand mountains and rivers, I long for my beloved."),
                        new LyricLine("愿随明月到君旁", "Yuàn suí míng yuè dào jūn páng", "I wish to follow the bright moon to your side."),
                        new LyricLine("一生一世不相忘", "Yī shēng yī shì bù xiāng wàng", "For all our lives, we shall never forget each other.")
                )),
                new LyricStanza("Outro", List.of(
                        new LyricLine("月如初见照山岗", "Yuè rú chū jiàn zhào shān gǎng", "The moon, as when we first met, shines over the mountain ridge."),
                        new LyricLine("风送花灯过水乡", "Fēng sòng huā dēng guò shuǐ xiāng", "The wind carries flower lanterns across the water town."),
                        new LyricLine("若有来生再相望", "Ruò yǒu lái shēng zài xiāng wàng", "If there is a next life to gaze upon each other again,"),
                        new LyricLine("愿与君共守月光", "Yuàn yǔ jūn gòng shǒu yuè guāng", "I wish to keep watch over the moonlight with you forever.")
                ))
        );

        StringBuilder lyricsCopy = new StringBuilder();
        lyricsCopy.append("月下相思 (Longing Under the Moon)\n")
                .append("Style: ").append(Tutorial02Catalog.SUNO_STYLE_PROMPT).append("\n\n");
        for (LyricStanza stanza : stanzas) {
            lyricsCopy.append("[").append(stanza.label()).append("]\n");
            for (LyricLine line : stanza.lines()) {
                lyricsCopy.append(line.zh()).append("  (").append(line.pinyin()).append(")\n")
                        .append("  → ").append(line.en()).append("\n");
            }
            lyricsCopy.append("\n");
        }

        List<ToolAction> toolLinks = List.of(
                new ToolAction("Open ChatGPT", "https://chatgpt.com/", "Lyrics & Prompts"),
                new ToolAction("Open Antigravity Web", "https://antigravity.google.com/remote", "Workflow Workspace"),
                new ToolAction("Open Suno AI", "https://suno.com/create", "Music Generation"),
                new ToolAction("Open Google Flow", "https://flow.google.com/", "Cinematic Visuals"),
                new ToolAction("Open YouTube Studio", "https://studio.youtube.com/", "Share Music Video")
        );

        List<FaqItem> faqs = List.of(
                new FaqItem("Do I need to speak or read Mandarin Chinese to follow this tutorial?",
                        "No. ChatGPT writes grammatical, rhyming Chinese lyrics together with Pinyin phonetics and English translations so you always understand every line."),
                new FaqItem("Can I download WAV files and publish my music video on Suno's Free plan?",
                        "No. Suno's Free plan (50 credits/day) is limited to personal, non-commercial listening and does not include offline WAV downloads. Generating while subscribed to an active Pro, Premier, or Platinum plan provides commercial rights and WAV downloads."),
                new FaqItem("Why compare two Suno variations before downloading?",
                        "Every Suno generation produces two independent musical takes. Comparing both helps you pick the clearer Mandarin pronunciation and richer guzheng/dizi accompaniment."),
                new FaqItem("How do I turn my Google Flow clips and Suno WAV into one finished music video?",
                        "Place your 16:9 Google Flow video clips in order on track V1 in a video editor (such as CapCut or a local editor), lay your downloaded Suno WAV audio underneath on track A1, optionally add synchronized lyrics, and export as 1080p MP4.")
        );

        List<MistakeItem> mistakes = List.of(
                new MistakeItem(
                        "Pasting a long paragraph into Suno's Style box.",
                        "Suno v6 style boxes perform best under 200 characters. Keep ONLY concise musical tags: genre, lead instruments, vocal style, mood, and tempo (157 characters here)."
                ),
                new MistakeItem(
                        "Expecting retroactive commercial rights after generating on Suno Free.",
                        "If you plan to publish your music video publicly or monetize on YouTube, make sure you generate and download the track under an active paid Suno subscription."
                ),
                new MistakeItem(
                        "Changing lighting, colors, or outfits wildly between Google Flow shots.",
                        "Reuse core wardrobe and lighting phrases across every Flow prompt (e.g., white and pale-blue Hanfu, silver moonlight, warm golden lanterns) for smooth continuity."
                ),
                new MistakeItem(
                        "Placing subtitles at the very bottom pixel edge of the screen.",
                        "Keep subtitles raised safely above player controls (bottom ~90px) and render Chinese lyrics with a CJK-compatible font so characters and Pinyin stay readable."
                )
        );

        List<ChecklistItem> checklist = List.of(
                new ChecklistItem("chatgpt-lyrics", "Generate Chinese lyrics & style prompt in ChatGPT"),
                new ChecklistItem("antigravity-web", "Prepare prompts in Google Antigravity Web"),
                new ChecklistItem("open-suno", "Configure Suno AI Custom Advanced v6 mode"),
                new ChecklistItem("compare-suno", "Generate music & compare both variations"),
                new ChecklistItem("download-wav", "Download the selected WAV file"),
                new ChecklistItem("google-flow", "Create consistent Hanfu & lantern scenes in Google Flow"),
                new ChecklistItem("assemble-video", "Combine Flow visuals and WAV audio into a 1080p MP4"),
                new ChecklistItem("upload-youtube", "Prepare title, thumbnail & publish your music video on YouTube")
        );

        return new RichGuide(
                "月下相思",
                "Longing Under the Moon",
                "Suno v6 Pro · 76 BPM · Guofeng Ballad · Guzheng & Bamboo Flute (Dizi) · 3:44 Master",
                "https://suno.com/song/92b80123-10ab-401e-996d-e9d79a729204",
                lyricsCopy.toString().strip(),
                stanzas,
                plans,
                chapters,
                steps,
                prompts,
                toolLinks,
                faqs,
                mistakes,
                checklist
        );
    }
}
