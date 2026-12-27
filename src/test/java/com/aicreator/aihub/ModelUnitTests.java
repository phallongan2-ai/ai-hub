package com.aicreator.aihub;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.aicreator.aihub.model.AiDeal;
import com.aicreator.aihub.model.Tutorial;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ModelUnitTests {

    @Test
    void aiDealPricingAndAccessHelpersFormatUsdAndBadgesAccurately() {
        assertThat(AiDeal.formatUsd(new BigDecimal("9.99"))).isEqualTo("$9.99");
        assertThat(AiDeal.formatUsd(new BigDecimal("1200.5"))).isEqualTo("$1,200.50");

        AiDeal freeDeal = new AiDeal();
        freeDeal.setCategory("Music");
        freeDeal.setFreeAccessType("FREE_CREDITS");
        freeDeal.setHasFreeTrial(false);
        freeDeal.setCheapestPrice(new BigDecimal("8.00"));
        assertThat(freeDeal.getCategoryLabel()).isEqualTo("Music AI");
        assertThat(freeDeal.hasFreeAccess()).isTrue();
        assertThat(freeDeal.isFreeTrialAvailable()).isFalse();
        assertThat(freeDeal.getFreeAccessBadgeClass()).isEqualTo("badge-free");
        assertThat(freeDeal.getStartingPriceDisplay()).isEqualTo("Free · $0.00");
        assertThat(freeDeal.getOptionalPaidDisplay()).isEqualTo("From $8.00/month");
        assertThat(freeDeal.getFormattedUsdPrice()).isEqualTo("$8.00");

        AiDeal paidOnly = new AiDeal();
        paidOnly.setFreeAccessType("PAID_ONLY");
        paidOnly.setCheapestPrice(new BigDecimal("10.00"));
        assertThat(paidOnly.hasFreeAccess()).isFalse();
        assertThat(paidOnly.getFreeAccessBadgeClass()).isEqualTo("badge-paid");
        assertThat(paidOnly.getStartingPriceDisplay()).isEqualTo("From $10.00/month");

        paidOnly.setOptionalPaidPrice("$10/mo Starter");
        assertThat(paidOnly.getStartingPriceDisplay()).isEqualTo("$10/mo Starter");

        AiDeal zeroOrUnknown = new AiDeal();
        zeroOrUnknown.setFreeAccessType("FREE_TRIAL");
        assertThat(zeroOrUnknown.isFreeTrialAvailable()).isTrue();
        assertThat(zeroOrUnknown.getFreeAccessBadgeClass()).isEqualTo("badge-trial");
        assertThat(zeroOrUnknown.getFormattedUsdPrice()).isEqualTo("Check official pricing");

        zeroOrUnknown.setCheapestPrice(BigDecimal.ZERO);
        assertThat(zeroOrUnknown.getFormattedUsdPrice()).isEqualTo("Free · $0.00");
    }

    @Test
    void tutorialNewReleaseWindowAndToolParsingHandleBoundaries() {
        Tutorial tutorial = new Tutorial();
        assertThat(tutorial.isNewRelease()).isFalse();
        assertThat(tutorial.getToolList()).isEmpty();

        tutorial.setPublishedAt(LocalDateTime.now().minusDays(3));
        assertThat(tutorial.isNewRelease()).isTrue();

        tutorial.setPublishedAt(LocalDateTime.now().minusDays(15));
        assertThat(tutorial.isNewRelease()).isFalse();

        tutorial.setPublishedAt(LocalDateTime.now().plusDays(1));
        assertThat(tutorial.isNewRelease()).isFalse();

        tutorial.setToolsUsed(" ChatGPT , , Suno AI , Google Flow ");
        assertThat(tutorial.getToolList()).containsExactly("ChatGPT", "Suno AI", "Google Flow");
    }
}
