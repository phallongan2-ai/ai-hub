package com.aicreator.aihub;

import java.math.BigDecimal;
import java.util.List;

import com.aicreator.aihub.config.FeaturedTutorialCatalog;
import com.aicreator.aihub.config.Tutorial02Catalog;
import com.aicreator.aihub.config.TutorialSchemaMigration;
import com.aicreator.aihub.config.VerifiedDealCatalog;
import com.aicreator.aihub.model.AiDeal;
import com.aicreator.aihub.model.Tutorial;
import com.aicreator.aihub.service.MediaLinks;
import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CatalogAndMigrationTests {

    @Test
    @SuppressWarnings("unchecked")
    void tutorialSchemaMigrationWidensOnlyWhenColumnIsShorterThan32() {
        JdbcTemplate narrowJdbc = mock(JdbcTemplate.class);
        when(narrowJdbc.query(anyString(), any(ResultSetExtractor.class))).thenReturn(12L);
        new TutorialSchemaMigration(narrowJdbc).run(new DefaultApplicationArguments());
        verify(narrowJdbc).execute("ALTER TABLE tutorials MODIFY COLUMN category VARCHAR(32) NOT NULL");

        JdbcTemplate wideJdbc = mock(JdbcTemplate.class);
        when(wideJdbc.query(anyString(), any(ResultSetExtractor.class))).thenReturn(32L);
        new TutorialSchemaMigration(wideJdbc).run(new DefaultApplicationArguments());
        verify(wideJdbc, never()).execute(anyString());

        JdbcTemplate missingJdbc = mock(JdbcTemplate.class);
        when(missingJdbc.query(anyString(), any(ResultSetExtractor.class))).thenReturn(null);
        new TutorialSchemaMigration(missingJdbc).run(new DefaultApplicationArguments());
        verify(missingJdbc, never()).execute(anyString());
    }

    @Test
    void verifiedDealCatalogContains12ValidUsdDealsWithoutVndReferences() {
        List<AiDeal> deals = VerifiedDealCatalog.all();
        assertThat(deals).hasSize(12);
        assertThat(deals).allSatisfy(deal -> {
            assertThat(deal.getToolName()).isNotBlank();
            assertThat(AiDeal.CATEGORIES).contains(deal.getCategory());
            assertThat(deal.getSafeDealLink()).startsWith("https://");
            assertThat(deal.getSafeLogoUrl()).isNotNull();
            assertThat(deal.getCheapestPrice()).isGreaterThanOrEqualTo(BigDecimal.ZERO);
            assertThat(deal.getLastVerifiedDate()).isEqualTo(VerifiedDealCatalog.VERIFIED_DATE);
            assertThat(deal.getOptionalPaidDisplay()).doesNotContainIgnoringCase("VND").doesNotContain("₫");
        });
    }

    @Test
    void featuredAndTutorial02CatalogsProvideValidPinnedTutorials() {
        Tutorial first = FeaturedTutorialCatalog.create();
        assertThat(first.isFeaturedTutorial()).isTrue();
        assertThat(first.getPinOrder()).isEqualTo(1);
        assertThat(MediaLinks.isValidTutorialVideo(first.getVideoEmbedUrl())).isTrue();
        assertThat(first.getSafeThumbnailUrl()).isNotNull();

        Tutorial second = Tutorial02Catalog.create();
        assertThat(second.isFeaturedTutorial()).isTrue();
        assertThat(second.getPinOrder()).isEqualTo(2);
        assertThat(MediaLinks.isValidTutorialVideo(second.getVideoEmbedUrl())).isTrue();
        assertThat(second.getSafeAudioPreviewUrl()).isEqualTo("/audio/yue_xia_xiang_si.mp3");
    }
}
