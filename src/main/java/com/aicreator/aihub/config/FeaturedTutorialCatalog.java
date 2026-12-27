package com.aicreator.aihub.config;

import java.time.LocalDateTime;

import com.aicreator.aihub.model.Tutorial;

/**
 * Curated factory for Featured Tutorial #01 (pinned beginner AI music video workflow).
 */
public final class FeaturedTutorialCatalog {

    public static final String TITLE = "How to Create a Music Video Using AI — Complete Beginner's Guide";

    private FeaturedTutorialCatalog() {
    }

    public static Tutorial create() {
        Tutorial tutorial = new Tutorial();
        tutorial.setTitle(TITLE);
        tutorial.setDescription(
                "Learn how to combine ChatGPT, Google Antigravity, and Google Flow to create professional AI-generated music videos from scratch.");
        tutorial.setCategory("Music AI / Video AI");
        tutorial.setDifficulty("Beginner");
        tutorial.setDuration("3:32");
        tutorial.setThumbnailUrl("/images/tutorials/ai-combo-music-video-thumbnail.png");
        tutorial.setVideoEmbedUrl("/videos/AI_Combo_Music_Video_Beginners_Guide.mp4");
        tutorial.setToolsUsed("ChatGPT, Google Antigravity, Google Flow, YouTube, DistroKid");
        tutorial.setFeatured(true);
        tutorial.setPinOrder(1);
        tutorial.setPinnedAt(LocalDateTime.now());
        tutorial.setStepsContent(String.join("\n",
                "Create your prompt using ChatGPT.",
                "Copy and paste the prompt into Antigravity.",
                "Use Antigravity to control Google Flow.",
                "Generate cinematic video clips.",
                "Assemble the final music video.",
                "Prepare the video for YouTube or the original audio for music distribution."));
        tutorial.setPromptText("""
                Create an original, breathtaking cinematic music video set in an ancient Chinese fantasy world, inspired by the timeless beauty of Xianxia and Wuxia mythology.

                SUBJECT:
                Feature an elegant young adult Chinese woman wearing exquisite flowing traditional Hanfu, with long black hair, delicate jade ornaments, graceful movements, expressive eyes, and natural emotional facial expressions. Maintain identical facial features, hairstyle, costume, accessories, and body proportions throughout every scene.

                ENVIRONMENT:
                Create a majestic ancient Chinese fantasy landscape featuring towering mountains, drifting clouds, cascading waterfalls, flowing rivers reflecting moonlight, ancient stone bridges, traditional Chinese pavilions, bamboo forests, floating golden lanterns, and gently falling flower petals. Build an immersive world with realistic environmental motion, atmospheric depth, and extraordinary natural beauty.

                VISUAL STYLE:
                Use premium photorealistic cinematic Chinese fantasy aesthetics, highly detailed textures, realistic silk fabric physics, elegant composition, cinematic depth of field, atmospheric perspective, and professional film color grading. Maintain a consistent color palette of midnight blue, silver moonlight, jade green, and warm lantern gold. Deliver film-quality visuals with exceptional detail and visual continuity.

                CAMERA MOVEMENT:
                Use smooth cinematic aerial establishing shots, slow dolly movements, graceful tracking shots, gentle orbital camera movements, emotional close-ups, and dramatic wide-angle landscape reveals. Follow the character naturally through the environment. Use controlled camera acceleration, realistic parallax, seamless transitions, and stable cinematic framing. Avoid sudden or unnatural camera movements.

                LIGHTING:
                Illuminate the environment with soft silver moonlight, warm golden lantern light, volumetric lighting through mountain mist, delicate rim lighting, realistic water reflections, natural shadows, and subtle cinematic highlights. Maintain consistent lighting direction and color temperature throughout the video.

                ATMOSPHERE AND STORYTELLING:
                Create a poetic, dreamlike, romantic, mysterious, and emotionally powerful atmosphere. Tell a visual story of longing, solitude, hope, and emotional transformation without dialogue. Begin with a peaceful moonlit landscape, gradually introduce the elegant character, develop her emotional journey through the fantasy world, and build toward a breathtaking climax featuring thousands of floating lanterns illuminating the mountains and rivers. End with a graceful cinematic pullback beneath the moon.

                NEGATIVE PROMPT:
                No facial distortion, inconsistent character appearance, deformed hands, extra fingers, unnatural anatomy, costume changes, flickering, jitter, abrupt transitions, unstable camera movements, artificial expressions, modern objects, oversaturated colors, excessive motion blur, low-resolution textures, text overlays, logos, or watermarks.""");
        return tutorial;
    }
}
