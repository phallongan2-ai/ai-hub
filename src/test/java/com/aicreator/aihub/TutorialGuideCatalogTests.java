package com.aicreator.aihub;

import com.aicreator.aihub.config.FeaturedTutorialCatalog;
import com.aicreator.aihub.config.Tutorial02Catalog;
import com.aicreator.aihub.config.TutorialGuideCatalog;
import com.aicreator.aihub.model.Tutorial;
import com.aicreator.aihub.service.MediaLinks;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TutorialGuideCatalogTests {

    @Test
    void returnsNullForNullOrStandardTutorials() {
        assertThat(TutorialGuideCatalog.forTutorial(null)).isNull();
        assertThat(TutorialGuideCatalog.forTutorial(new Tutorial())).isNull();
        assertThat(TutorialGuideCatalog.forTutorial(FeaturedTutorialCatalog.create())).isNull();
    }

    @Test
    void returnsCompleteVerifiedRichGuideForTutorial02() {
        Tutorial tutorial02 = Tutorial02Catalog.create();
        TutorialGuideCatalog.RichGuide guide = TutorialGuideCatalog.forTutorial(tutorial02);

        assertThat(guide).isNotNull();
        assertThat(guide.songTitle()).isEqualTo("月下相思");
        assertThat(guide.songEnglishTitle()).contains("Longing Under the Moon");
        assertThat(MediaLinks.external(guide.sunoSongUrl())).isNotNull();
        assertThat(guide.workflowSteps()).hasSize(9);
        for (int i = 0; i < guide.workflowSteps().size(); i++) {
            assertThat(guide.workflowSteps().get(i).stepNumber()).isEqualTo(i + 1);
        }

        int previousSeconds = -1;
        for (TutorialGuideCatalog.VideoChapter chapter : guide.chapters()) {
            assertThat(chapter.seconds()).isGreaterThan(previousSeconds);
            previousSeconds = chapter.seconds();
        }

        assertThat(guide.verifiedPlans()).allSatisfy(plan ->
                assertThat(MediaLinks.external(plan.officialUrl())).isNotNull());
        assertThat(guide.toolLinks()).allSatisfy(link ->
                assertThat(MediaLinks.external(link.url())).isNotNull());
        assertThat(guide.lyricsStanzas()).isNotEmpty();
        assertThat(guide.promptSections()).isNotEmpty();
        assertThat(guide.faqs()).isNotEmpty();
        assertThat(guide.commonMistakes()).isNotEmpty();
        assertThat(guide.checklistItems()).isNotEmpty();
    }
}
