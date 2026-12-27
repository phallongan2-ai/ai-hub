package com.aicreator.aihub;

import java.time.LocalDateTime;
import java.util.List;

import com.aicreator.aihub.model.Tutorial;
import com.aicreator.aihub.repository.TutorialRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:aihub_tutorial_repo;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TutorialRepositoryTests {

    @Autowired
    private TutorialRepository repository;

    @BeforeEach
    void seedTutorials() {
        repository.deleteAll();

        Tutorial pinnedTwo = buildTutorial("Chinese Ballad Workflow", "Music AI / Video AI",
                "ChatGPT, Suno AI, Google Flow", "Create an ancient moonlit ballad.", true, 2,
                LocalDateTime.of(2026, 12, 13, 10, 0));
        Tutorial pinnedOne = buildTutorial("Beginner Music Video", "Music AI / Video AI",
                "ChatGPT, Google Antigravity, Google Flow", "Full beginner walkthrough.", true, 1,
                LocalDateTime.of(2026, 12, 8, 10, 0));
        Tutorial videoOnly = buildTutorial("Animate Cafe Photo", "Video AI",
                "ChatGPT, Runway, CapCut", "Turn a still photo into motion.", false, null,
                LocalDateTime.of(2026, 12, 5, 10, 0));
        Tutorial musicOnly = buildTutorial("Zither and Flute Duet", "Music AI",
                "ChatGPT, Suno", "Compose traditional instrumental phrases.", false, null,
                LocalDateTime.of(2026, 12, 6, 10, 0));

        repository.saveAllAndFlush(List.of(pinnedTwo, pinnedOne, videoOnly, musicOnly));
    }

    @Test
    void searchPrioritizesFeaturedPinOrderAndMatchesDualCategoryTutorials() {
        List<Tutorial> all = repository.search("", "");
        assertThat(all).extracting(Tutorial::getTitle)
                .containsExactly("Beginner Music Video", "Chinese Ballad Workflow",
                        "Zither and Flute Duet", "Animate Cafe Photo");

        List<Tutorial> musicMatched = repository.search("", "Music AI");
        assertThat(musicMatched).extracting(Tutorial::getTitle)
                .containsExactly("Beginner Music Video", "Chinese Ballad Workflow", "Zither and Flute Duet");

        List<Tutorial> videoMatched = repository.search("", "Video AI");
        assertThat(videoMatched).extracting(Tutorial::getTitle)
                .containsExactly("Beginner Music Video", "Chinese Ballad Workflow", "Animate Cafe Photo");

        List<Tutorial> descSearch = repository.search("moonlit", "");
        assertThat(descSearch).extracting(Tutorial::getTitle)
                .containsExactly("Chinese Ballad Workflow");
    }

    @Test
    void filteredPaginationSupportsToolFilterAndAllSortDirections() {
        Page<Tutorial> oldest = repository.findFilteredOldest("", "", "", PageRequest.of(0, 2));
        assertThat(oldest.getTotalElements()).isEqualTo(4L);
        assertThat(oldest.getContent()).extracting(Tutorial::getTitle)
                .containsExactly("Animate Cafe Photo", "Zither and Flute Duet");

        Page<Tutorial> titleAsc = repository.findFilteredByTitleAsc("", "", "", PageRequest.of(0, 10));
        assertThat(titleAsc.getContent()).extracting(Tutorial::getTitle)
                .containsExactly("Animate Cafe Photo", "Beginner Music Video",
                        "Chinese Ballad Workflow", "Zither and Flute Duet");

        Page<Tutorial> titleDesc = repository.findFilteredByTitleDesc("", "", "", PageRequest.of(0, 10));
        assertThat(titleDesc.getContent()).extracting(Tutorial::getTitle)
                .containsExactly("Zither and Flute Duet", "Chinese Ballad Workflow",
                        "Beginner Music Video", "Animate Cafe Photo");

        Page<Tutorial> byTool = repository.findFilteredNewest("", "", "suno", PageRequest.of(0, 10));
        assertThat(byTool.getContent()).extracting(Tutorial::getTitle)
                .containsExactly("Chinese Ballad Workflow", "Zither and Flute Duet");
    }

    @Test
    void metadataQueriesCountFeaturedAndReturnToolsUsed() {
        assertThat(repository.countByFeaturedTrue()).isEqualTo(2L);
        assertThat(repository.existsByTitle("Beginner Music Video")).isTrue();
        assertThat(repository.findByTitle("Animate Cafe Photo")).isPresent();
        assertThat(repository.findAllToolsUsed()).hasSize(4);
    }

    private Tutorial buildTutorial(String title, String category, String tools, String description,
                                   boolean featured, Integer pinOrder, LocalDateTime createdAt) {
        Tutorial t = new Tutorial();
        t.setTitle(title);
        t.setCategory(category);
        t.setToolsUsed(tools);
        t.setDescription(description);
        t.setVideoEmbedUrl("https://www.youtube.com/embed/Vfai49qhluA");
        t.setPromptText("Prompt for " + title);
        t.setStepsContent("Step 1\nStep 2");
        t.setFeatured(featured);
        t.setPinOrder(pinOrder);
        t.setPinnedAt(featured ? createdAt : null);
        t.setCreatedAt(createdAt);
        return t;
    }
}
