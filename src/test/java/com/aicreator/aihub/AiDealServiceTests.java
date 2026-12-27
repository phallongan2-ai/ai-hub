package com.aicreator.aihub;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.aicreator.aihub.model.AiDeal;
import com.aicreator.aihub.repository.AiDealRepository;
import com.aicreator.aihub.service.AiDealService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AiDealServiceTests {

    @Test
    void featuredSelectsFreeToolsAcrossDistinctCategoriesFirst() {
        AiDealRepository repo = mock(AiDealRepository.class);
        AiDealService service = new AiDealService(repo);

        AiDeal video1 = deal("CapCut", "Video", "FREE_FOREVER");
        AiDeal video2 = deal("Runway", "Video", "FREE_CREDITS");
        AiDeal music = deal("Moises", "Music", "FREE_FOREVER");
        AiDeal voice = deal("ElevenLabs", "Voice", "FREE_CREDITS");
        AiDeal paid = deal("Pika", "Video", "PAID_ONLY");

        when(repo.findFeaturedPrioritizingFree()).thenReturn(List.of(video1, video2, music, voice, paid));
        assertThat(service.featured()).extracting(AiDeal::getToolName)
                .containsExactly("CapCut", "Moises", "ElevenLabs");

        when(repo.findFeaturedPrioritizingFree()).thenReturn(List.of(video1, paid));
        assertThat(service.featured()).extracting(AiDeal::getToolName)
                .containsExactly("CapCut", "Pika");
    }

    @Test
    void createUpdateDeleteAndNormalizationWorkAsExpected() {
        AiDealRepository repo = mock(AiDealRepository.class);
        AiDealService service = new AiDealService(repo);

        AiDeal incoming = deal("Suno", "Music AI", "FREE_CREDITS");
        incoming.setLogoUrl("   ");
        incoming.setLastVerifiedDate(null);
        service.create(incoming);
        assertThat(incoming.getCategory()).isEqualTo("Music");
        assertThat(incoming.getLogoUrl()).isNull();
        assertThat(incoming.getLastVerifiedDate()).isEqualTo(LocalDate.now());
        verify(repo).save(incoming);

        AiDeal existing = deal("OldTool", "Video", "FREE_FOREVER");
        when(repo.findById(3L)).thenReturn(Optional.of(existing));

        AiDeal edit = deal("NewTool", "Voice AI", "FREE_TRIAL");
        edit.setCheapestPrice(new BigDecimal("5.00"));
        edit.setLastVerifiedDate(LocalDate.of(2026, 12, 10));
        service.update(3L, edit);
        assertThat(existing.getToolName()).isEqualTo("NewTool");
        assertThat(existing.getCategory()).isEqualTo("Voice");
        assertThat(existing.getFreeAccessType()).isEqualTo("FREE_TRIAL");
        assertThat(existing.getLastVerifiedDate()).isEqualTo(LocalDate.of(2026, 12, 10));

        service.delete(3L);
        verify(repo).delete(existing);

        when(repo.findById(404L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.get(404L))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(ex -> ((ResponseStatusException) ex).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);

        assertThat(AiDealService.normalizeCategory("Video AI")).isEqualTo("Video");
        assertThat(AiDealService.normalizeCategory("Voice AI")).isEqualTo("Voice");
        assertThat(AiDealService.normalizeCategory("Unknown")).isEmpty();
        assertThat(AiDealService.normalizePricing("all")).isEmpty();
        assertThat(AiDealService.normalizeQuery("x".repeat(150))).hasSize(120);
    }

    private AiDeal deal(String name, String category, String freeType) {
        AiDeal d = new AiDeal();
        d.setToolName(name);
        d.setCategory(category);
        d.setFreeAccessType(freeType);
        d.setFreeMethod("Sign up free.");
        d.setDealLink("https://example.org/" + name.toLowerCase());
        return d;
    }
}
