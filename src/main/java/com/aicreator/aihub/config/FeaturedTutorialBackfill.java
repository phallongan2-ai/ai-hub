package com.aicreator.aihub.config;

import com.aicreator.aihub.repository.TutorialRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Safely adds the featured AI Combo music video tutorial once on an existing populated
 * database without overwriting subsequent admin edits or unpin actions across restarts.
 */
@Component
@Order(10)
@ConditionalOnProperty(name = "aihub.featured-backfill", havingValue = "true", matchIfMissing = true)
public class FeaturedTutorialBackfill implements ApplicationRunner {
    private final TutorialRepository tutorials;

    public FeaturedTutorialBackfill(TutorialRepository tutorials) {
        this.tutorials = tutorials;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (tutorials.count() == 0 || tutorials.existsByTitle(FeaturedTutorialCatalog.TITLE)) {
            return;
        }
        tutorials.save(FeaturedTutorialCatalog.create());
    }
}
