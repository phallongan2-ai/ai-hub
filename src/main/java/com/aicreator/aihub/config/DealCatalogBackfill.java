package com.aicreator.aihub.config;

import java.util.List;

import com.aicreator.aihub.model.AiDeal;
import com.aicreator.aihub.repository.AiDealRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * One-time safe upgrade for existing legacy ai_deals rows that were created before
 * free-access metadata, logos, student offers, and verification dates were added.
 * Runs only while no row has a lastVerifiedDate, so later admin edits and deletions stay intact.
 */
@Component
@ConditionalOnProperty(name = "aihub.deal-backfill", havingValue = "true", matchIfMissing = true)
public class DealCatalogBackfill implements ApplicationRunner {
    private final AiDealRepository deals;

    public DealCatalogBackfill(AiDealRepository deals) {
        this.deals = deals;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (deals.count() == 0 || deals.countByLastVerifiedDateIsNotNull() > 0) {
            return;
        }
        List<AiDeal> catalog = VerifiedDealCatalog.all();
        for (AiDeal reference : catalog) {
            AiDeal existing = deals.findByToolNameIgnoreCase(reference.getToolName()).orElse(null);
            if (existing != null) {
                existing.setLogoUrl(reference.getLogoUrl());
                existing.setFreeAccessType(reference.getEffectiveFreeAccessType());
                existing.setHasFreeTrial(reference.getHasFreeTrial());
                existing.setHasStudentOffer(reference.getHasStudentOffer());
                existing.setStudentOfferDetails(reference.getStudentOfferDetails());
                existing.setFreeLimitations(reference.getFreeLimitations());
                existing.setFreeMethod(reference.getFreeMethod());
                existing.setCheapestPrice(reference.getCheapestPrice());
                existing.setOptionalPaidPrice(reference.getOptionalPaidPrice());
                existing.setDealLink(reference.getDealLink());
                existing.setLastVerifiedDate(reference.getLastVerifiedDate());
                deals.save(existing);
            } else {
                deals.save(reference);
            }
        }
    }
}
