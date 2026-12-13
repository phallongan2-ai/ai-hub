package com.aicreator.aihub.config;

import com.aicreator.aihub.model.Tutorial;
import com.aicreator.aihub.repository.TutorialRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Safely adds Tutorial #02 once on an existing populated database and synchronizes
 * stale Tutorial #02 workflow metadata in place (without creating duplicate rows or
 * altering Tutorial #01 or manual pin toggles).
 */
@Component
@Order(11)
@ConditionalOnProperty(name = "aihub.tutorial02-backfill", havingValue = "true", matchIfMissing = true)
public class Tutorial02Backfill implements ApplicationRunner {
    private final TutorialRepository tutorials;

    public Tutorial02Backfill(TutorialRepository tutorials) {
        this.tutorials = tutorials;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (tutorials.count() == 0) {
            return;
        }
        var existingOpt = tutorials.findByTitle(Tutorial02Catalog.TITLE);
        if (existingOpt.isPresent()) {
            Tutorial existing = existingOpt.get();
            String tools = existing.getToolsUsed() == null ? "" : existing.getToolsUsed();
            String desc = existing.getDescription() == null ? "" : existing.getDescription();
            if (tools.contains("AI Hub") || desc.startsWith("Create a complete original Chinese song")
                    || !Tutorial02Catalog.DURATION.equals(existing.getDuration())) {
                existing.setDescription(Tutorial02Catalog.DESCRIPTION);
                existing.setToolsUsed(Tutorial02Catalog.TOOLS_USED);
                existing.setDuration(Tutorial02Catalog.DURATION);
                existing.setStepsContent(Tutorial02Catalog.STEPS_CONTENT);
                existing.setPromptText(Tutorial02Catalog.MAIN_CHATGPT_PROMPT);
                tutorials.save(existing);
            }
            return;
        }
        tutorials.findByTitle(FeaturedTutorialCatalog.TITLE).ifPresent(first -> {
            if (first.getPinOrder() == null) {
                first.setPinOrder(1);
                tutorials.save(first);
            }
        });
        tutorials.save(Tutorial02Catalog.create());
    }
}
