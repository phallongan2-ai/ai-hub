package com.aicreator.aihub;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.aicreator.aihub.model.AiDeal;
import com.aicreator.aihub.repository.AiDealRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:aihub_deal_repo;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class AiDealRepositoryTests {

    @Autowired
    private AiDealRepository repository;

    @BeforeEach
    void seedDeals() {
        repository.deleteAll();
        repository.saveAllAndFlush(List.of(
                buildDeal("Pika", "Video", "PAID_ONLY", false, false, "8.00"),
                buildDeal("CapCut", "Video", "FREE_FOREVER", false, false, "15.00"),
                buildDeal("Runway", "Video", "FREE_CREDITS", false, true, "12.00"),
                buildDeal("Adobe Firefly", "Video", "FREE_CREDITS", true, true, "9.99"),
                buildDeal("Moises", "Music", "FREE_FOREVER", false, false, "3.33"),
                buildDeal("ElevenLabs", "Voice", "FREE_CREDITS", false, true, "5.00")
        ));
    }

    @Test
    void pricingAndCategoryFiltersReturnAccurateMatchesAndCounts() {
        assertThat(repository.countFreeAccessDeals()).isEqualTo(5L);
        assertThat(repository.countByHasStudentOfferTrue()).isEqualTo(3L);
        assertThat(repository.countByLastVerifiedDateIsNotNull()).isEqualTo(6L);
        assertThat(repository.findByToolNameIgnoreCase("capcut")).isPresent();

        assertThat(repository.searchByPricing("", "", "free-forever"))
                .extracting(AiDeal::getToolName).containsExactly("CapCut", "Moises");

        assertThat(repository.searchByPricing("", "Video", "free-trial"))
                .extracting(AiDeal::getToolName).containsExactly("Adobe Firefly");

        assertThat(repository.searchByPricing("", "", "student-offers"))
                .extracting(AiDeal::getToolName).containsExactly("Adobe Firefly", "ElevenLabs", "Runway");

        assertThat(repository.searchCheapest("", ""))
                .extracting(AiDeal::getToolName)
                .containsExactly("Moises", "ElevenLabs", "Pika", "Adobe Firefly", "Runway", "CapCut");
    }

    @Test
    void paginatedQueriesSupportRecommendedPriceAndNameSorting() {
        Page<AiDeal> recommended = repository.findFilteredRecommended("", "", "", PageRequest.of(0, 10));
        // FREE_FOREVER first, then FREE_CREDITS, then PAID_ONLY last
        assertThat(recommended.getContent()).extracting(AiDeal::getToolName)
                .containsExactly("CapCut", "Moises", "Adobe Firefly", "ElevenLabs", "Runway", "Pika");

        Page<AiDeal> priceAsc = repository.findFilteredByPriceAsc("", "", "", PageRequest.of(0, 10));
        assertThat(priceAsc.getContent().get(0).getToolName()).isEqualTo("Moises");
        assertThat(priceAsc.getContent().get(priceAsc.getContent().size() - 1).getToolName()).isEqualTo("Pika");

        Page<AiDeal> priceDesc = repository.findFilteredByPriceDesc("", "", "", PageRequest.of(0, 10));
        assertThat(priceDesc.getContent().get(0).getToolName()).isEqualTo("Pika");

        Page<AiDeal> nameAsc = repository.findFilteredByNameAsc("", "", "", PageRequest.of(0, 3));
        assertThat(nameAsc.getTotalPages()).isEqualTo(2);
        assertThat(nameAsc.getContent()).extracting(AiDeal::getToolName)
                .containsExactly("Adobe Firefly", "CapCut", "ElevenLabs");

        Page<AiDeal> nameDesc = repository.findFilteredByNameDesc("", "Video", "", PageRequest.of(0, 10));
        assertThat(nameDesc.getContent()).extracting(AiDeal::getToolName)
                .containsExactly("Runway", "Pika", "CapCut", "Adobe Firefly");

        List<AiDeal> featured = repository.findFeaturedPrioritizingFree();
        assertThat(featured.get(featured.size() - 1).getToolName()).isEqualTo("Pika");
    }

    private AiDeal buildDeal(String name, String category, String freeType,
                             boolean freeTrial, boolean studentOffer, String price) {
        AiDeal d = new AiDeal();
        d.setToolName(name);
        d.setCategory(category);
        d.setFreeAccessType(freeType);
        d.setHasFreeTrial(freeTrial);
        d.setHasStudentOffer(studentOffer);
        d.setFreeMethod("Use official free access path.");
        d.setCheapestPrice(new BigDecimal(price));
        d.setDealLink("https://example.org/" + name.toLowerCase().replace(" ", "-"));
        d.setLastVerifiedDate(LocalDate.of(2026, 12, 8));
        return d;
    }
}
