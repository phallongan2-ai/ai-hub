package com.aicreator.aihub;

import java.util.Optional;

import com.aicreator.aihub.config.DealCatalogBackfill;
import com.aicreator.aihub.config.FeaturedTutorialBackfill;
import com.aicreator.aihub.config.FeaturedTutorialCatalog;
import com.aicreator.aihub.config.Tutorial02Backfill;
import com.aicreator.aihub.config.Tutorial02Catalog;
import com.aicreator.aihub.model.AiDeal;
import com.aicreator.aihub.model.Tutorial;
import com.aicreator.aihub.repository.AiDealRepository;
import com.aicreator.aihub.repository.TutorialRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CatalogBackfillTests {

    @Test
    void featuredTutorialBackfillIsIdempotentAndSkipsEmptyDatabase() {
        TutorialRepository repo = mock(TutorialRepository.class);
        FeaturedTutorialBackfill backfill = new FeaturedTutorialBackfill(repo);

        when(repo.count()).thenReturn(0L);
        backfill.run(new DefaultApplicationArguments());
        verify(repo, never()).save(any());

        when(repo.count()).thenReturn(5L);
        when(repo.existsByTitle(FeaturedTutorialCatalog.TITLE)).thenReturn(true);
        backfill.run(new DefaultApplicationArguments());
        verify(repo, never()).save(any());

        when(repo.existsByTitle(FeaturedTutorialCatalog.TITLE)).thenReturn(false);
        backfill.run(new DefaultApplicationArguments());
        verify(repo).save(any(Tutorial.class));
    }

    @Test
    void tutorial02BackfillSkipsEmptyRefreshesStaleAndSetsPinOrderOnFirst() {
        TutorialRepository repo = mock(TutorialRepository.class);
        Tutorial02Backfill backfill = new Tutorial02Backfill(repo);

        when(repo.count()).thenReturn(0L);
        backfill.run(new DefaultApplicationArguments());
        verify(repo, never()).save(any());

        // Stale duration triggers in-place update without inserting a second row
        Tutorial stale = Tutorial02Catalog.createWithDuration("1:00");
        when(repo.count()).thenReturn(6L);
        when(repo.findByTitle(Tutorial02Catalog.TITLE)).thenReturn(Optional.of(stale));
        backfill.run(new DefaultApplicationArguments());
        assertThat(stale.getDuration()).isEqualTo(Tutorial02Catalog.DURATION);
        verify(repo).save(stale);

        // Fresh insert also backfills pinOrder=1 on Tutorial #01 if missing
        TutorialRepository freshRepo = mock(TutorialRepository.class);
        Tutorial first = FeaturedTutorialCatalog.create();
        first.setPinOrder(null);
        when(freshRepo.count()).thenReturn(6L);
        when(freshRepo.findByTitle(Tutorial02Catalog.TITLE)).thenReturn(Optional.empty());
        when(freshRepo.findByTitle(FeaturedTutorialCatalog.TITLE)).thenReturn(Optional.of(first));
        new Tutorial02Backfill(freshRepo).run(new DefaultApplicationArguments());
        assertThat(first.getPinOrder()).isEqualTo(1);
        verify(freshRepo, atLeastOnce()).save(any(Tutorial.class));
    }

    @Test
    void dealCatalogBackfillSkipsEmptyOrAlreadyVerifiedDatabases() {
        AiDealRepository repo = mock(AiDealRepository.class);
        DealCatalogBackfill backfill = new DealCatalogBackfill(repo);

        when(repo.count()).thenReturn(0L);
        backfill.run(new DefaultApplicationArguments());
        verify(repo, never()).save(any(AiDeal.class));

        when(repo.count()).thenReturn(12L);
        when(repo.countByLastVerifiedDateIsNotNull()).thenReturn(12L);
        backfill.run(new DefaultApplicationArguments());
        verify(repo, never()).save(any(AiDeal.class));

        when(repo.countByLastVerifiedDateIsNotNull()).thenReturn(0L);
        when(repo.findByToolNameIgnoreCase(any())).thenReturn(Optional.empty());
        backfill.run(new DefaultApplicationArguments());
        verify(repo, atLeastOnce()).save(any(AiDeal.class));
    }
}
