package com.aicreator.aihub.config;

import java.util.List;

import com.aicreator.aihub.model.AiDeal;
import com.aicreator.aihub.model.Tutorial;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.resource.jdbc.spi.PhysicalConnectionHandlingMode;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Opt-in startup seeder ({@code aihub.seed-samples=true}) that populates empty {@code tutorials}
 * and {@code ai_deals} tables inside a transaction coordinated by a MySQL named lock to prevent
 * duplicate rows during concurrent application starts.
 */
@Component
@ConditionalOnProperty(name = "aihub.seed-samples", havingValue = "true")
public class SampleDataInitializer implements ApplicationRunner {

    private final SessionFactory sessions;

    public SampleDataInitializer(EntityManagerFactory entityManagerFactory) {
        sessions = entityManagerFactory.unwrap(SessionFactory.class);
    }

    @Override
    public void run(ApplicationArguments arguments) {
        // A MySQL named lock belongs to one connection and must cover the commit.
        try (Session session = sessions.withOptions()
                .connectionHandlingMode(PhysicalConnectionHandlingMode.DELAYED_ACQUISITION_AND_HOLD)
                .openSession()) {
            Integer acquired = session.createNativeQuery(
                    "SELECT GET_LOCK(CONCAT(DATABASE(), '.aihub_samples'), 30)", Integer.class)
                    .getSingleResult();
            if (!Integer.valueOf(1).equals(acquired)) {
                throw new IllegalStateException("Could not acquire the sample data lock.");
            }
            try {
                seedEmptyTables(session);
            } finally {
                session.createNativeQuery(
                        "SELECT RELEASE_LOCK(CONCAT(DATABASE(), '.aihub_samples'))", Integer.class)
                        .getSingleResult();
            }
        }
    }

    private void seedEmptyTables(Session session) {
        Transaction transaction = session.beginTransaction();
        try {
            if (session.createSelectionQuery("select count(t) from Tutorial t", Long.class).getSingleResult() == 0) {
                tutorials().forEach(session::persist);
            }
            if (session.createSelectionQuery("select count(d) from AiDeal d", Long.class).getSingleResult() == 0) {
                deals().forEach(session::persist);
            }
            transaction.commit();
        } catch (RuntimeException exception) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw exception;
        }
    }

    private List<Tutorial> tutorials() {
        return List.of(
                FeaturedTutorialCatalog.create(),
                Tutorial02Catalog.create(),
                tutorial("Make a music video from a chorus", "Video AI", "bUXcEHiaJ6M",
                        "/images/tutorials/music-video-chorus.webp",
                        "ChatGPT, Suno, CapCut",
                        "Write two chorus options in English about the last bus ride of the day. Each option should have four lines, with at most eight syllables per line. Include the detail of rain condensation on the window glass. Suggest a scene change cue for each line.",
                        "Paste the prompt into ChatGPT. Read both choruses aloud, pick one, and revise any lines that are hard to sing.",
                        "Enter the revised lyrics in Suno and listen to two arrangements. Choose a tempo and mark where each line starts.",
                        "Prepare four clips you filmed and a recording you have permission to use. If your Suno plan allows downloads and your intended use, you can use that recording. You can also sing and record your own lyrics.",
                        "Place the audio on the CapCut timeline first. Cut your four clips at the line markers. Watch the CapCut demo if you’re new to the timeline.",
                        "Export an MP4 and listen with headphones. Watch it once more with the sound off to see whether the four shots still tell the story."),
                tutorial("Animate a café photograph", "Video AI", "OLWd5O1O66s",
                        "/images/tutorials/morning-cafe-window.webp",
                        "ChatGPT, Runway, CapCut",
                        "Write three one-sentence motion descriptions in English for the same morning café photo. Keep the composition and colors. In the first, only steam moves. In the second, add a slow camera move. In the third, only the curtain stirs.",
                        "Photograph a coffee cup by a window. Choose a sharp image with room above the cup for steam.",
                        "Paste the prompt into ChatGPT. Try the steam description first so you can isolate the movement of the subject.",
                        "Open an image-to-video tool available in your Runway account. Upload the photo and paste the description. The Runway demo shows how to add motion to a still.",
                        "Compare the first clip with the camera-movement version. In CapCut, trim any frames where the rim warps, then join the stable footage to the opening still."),
                tutorial("Tell a three-shot story with Google Flow", "Video AI", "9nVEfjmDlVk",
                        "/images/tutorials/cinema-camera-story.webp",
                        "ChatGPT, Google Flow, CapCut",
                        "Storyboard a silent short about a yellow umbrella left at a bus stop. Use a wide shot, a medium shot, and a close-up. For each, write an English prompt describing the subject, action, and light. Keep the umbrella color and dusk setting consistent.",
                        "Generate three prompts with ChatGPT. Read them in sequence to check the umbrella’s position, light direction, and order of events.",
                        "Create a Flow project and start with the wide shot. Reuse the umbrella description for the next two shots. Check your available credits before each generation.",
                        "Review the cut between each pair of shots. If the umbrella changes color, revise that shot’s description before editing.",
                        "Assemble the clips in CapCut, cutting when the action changes direction. Export a preview and ask someone to retell the story after watching it muted."),
                tutorial("Compose a duet for Vietnamese zither and bamboo flute", "Music AI", "Vfai49qhluA",
                        "/images/tutorials/vietnamese-zither-duet.webp",
                        "ChatGPT, Suno",
                        "Write two English descriptions of a one-minute instrumental inspired by a garden after rain. Have a plucked Vietnamese zither and a bamboo flute trade phrases at a slow tempo. Change only which instrument enters first.",
                        "Run the prompt in ChatGPT and note the opening instrument in each version. Remove details that would be hard to hear in one minute.",
                        "Enter the two descriptions separately in Suno and select instrumental mode if available. The Suno demo introduces its music generation modes.",
                        "Listen to the first 15 seconds of each version. Mark where the flute answers the zither most clearly. Adjust the prompt if the instruments compete.",
                        "Save the link to your chosen version with one sentence explaining your choice. Use the Free plan for personal, noncommercial practice."),
                tutorial("Isolate a backing track to practice singing in time", "Music AI", "nxri8JwkJtk",
                        "/images/tutorials/vocal-studio-practice.webp",
                        "Moises, ChatGPT",
                        "Create a five-minute practice plan for four bars of a chorus at [BPM] BPM. I tend to come in late at [position]. Divide practice into three rounds: count aloud, hum the melody, then sing the full line. Give a target BPM for each round.",
                        "Choose a vocal and instrumental recording you own or have permission to process. Mark the four bars you want to practice.",
                        "Upload it to Moises and separate the vocals and backing. Turn the vocals down to hear the entry clearly and note the tempo.",
                        "Insert the tempo and your late entry point into the prompt and send it to ChatGPT. Start slowly and raise the tempo across the three rounds.",
                        "Record the final round on your phone. Compare your first syllable with the backing beat and note one change for next time."));
    }

    private Tutorial tutorial(String title, String category, String videoId, String thumbnailUrl,
                              String tools, String prompt, String... steps) {
        Tutorial tutorial = new Tutorial();
        tutorial.setTitle(title);
        tutorial.setCategory(category);
        tutorial.setThumbnailUrl(thumbnailUrl);
        tutorial.setVideoEmbedUrl("https://www.youtube.com/embed/" + videoId);
        tutorial.setToolsUsed(tools);
        tutorial.setPromptText(prompt);
        tutorial.setStepsContent(String.join("\n", steps));
        return tutorial;
    }

    private List<AiDeal> deals() {
        return VerifiedDealCatalog.all();
    }
}
