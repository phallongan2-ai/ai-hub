package com.aicreator.aihub;

import java.time.LocalDateTime;
import java.util.Optional;

import com.aicreator.aihub.model.Tutorial;
import com.aicreator.aihub.repository.FavoriteTutorialRepository;
import com.aicreator.aihub.repository.TutorialRepository;
import com.aicreator.aihub.service.TutorialService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TutorialServiceTests {

    @Test
    void createAndUpdateManageFeaturedTimestampsAndOptionalFieldsSafely() {
        TutorialRepository repo = mock(TutorialRepository.class);
        FavoriteTutorialRepository favRepo = mock(FavoriteTutorialRepository.class);
        TutorialService service = new TutorialService(repo, favRepo);

        Tutorial featured = new Tutorial();
        featured.setTitle("Featured Guide");
        featured.setFeatured(true);
        service.create(featured);
        assertThat(featured.getPinnedAt()).isNotNull();
        verify(repo).save(featured);

        Tutorial standard = new Tutorial();
        standard.setTitle("Standard Guide");
        standard.setFeatured(false);
        standard.setPinnedAt(LocalDateTime.now());
        service.create(standard);
        assertThat(standard.getPinnedAt()).isNull();

        Tutorial existing = new Tutorial();
        existing.setTitle("Old Title");
        existing.setEstimatedTime("30 minutes");
        existing.setAudioPreviewUrl("/audio/yue_xia_xiang_si.mp3");
        existing.setPinOrder(2);
        existing.setFeatured(false);
        when(repo.findById(5L)).thenReturn(Optional.of(existing));

        Tutorial form = new Tutorial();
        form.setTitle("Updated Title");
        form.setCategory("Music AI");
        form.setToolsUsed("ChatGPT, Suno");
        form.setVideoEmbedUrl("https://www.youtube.com/embed/Vfai49qhluA");
        form.setPromptText("Prompt");
        form.setStepsContent("Step 1");
        form.setFeatured(true);
        service.update(5L, form);

        assertThat(existing.getTitle()).isEqualTo("Updated Title");
        assertThat(existing.getEstimatedTime()).isEqualTo("30 minutes");
        assertThat(existing.getAudioPreviewUrl()).isEqualTo("/audio/yue_xia_xiang_si.mp3");
        assertThat(existing.getPinOrder()).isEqualTo(2);
        assertThat(existing.isFeaturedTutorial()).isTrue();
        assertThat(existing.getPinnedAt()).isNotNull();
    }

    @Test
    void toggleFeaturedDeleteCleanupAndNotFoundWorkCorrectly() {
        TutorialRepository repo = mock(TutorialRepository.class);
        FavoriteTutorialRepository favRepo = mock(FavoriteTutorialRepository.class);
        TutorialService service = new TutorialService(repo, favRepo);

        Tutorial tut = new Tutorial();
        tut.setFeatured(false);
        when(repo.findById(7L)).thenReturn(Optional.of(tut));

        assertThat(service.toggleFeatured(7L)).isTrue();
        assertThat(tut.getPinnedAt()).isNotNull();
        assertThat(service.toggleFeatured(7L)).isFalse();
        assertThat(tut.getPinnedAt()).isNull();

        service.delete(7L);
        verify(favRepo).deleteByTutorialId(7L);
        verify(repo).delete(tut);

        when(repo.findById(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.get(999L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);

        String overlong = "a".repeat(200);
        assertThat(TutorialService.normalizeQuery("  " + overlong + "  ")).hasSize(120);
        assertThat(TutorialService.normalizeQuery(null)).isEmpty();
    }
}
