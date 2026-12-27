package com.aicreator.aihub.controller;

import java.util.List;

import com.aicreator.aihub.model.Tutorial;
import com.aicreator.aihub.service.AiDealService;
import com.aicreator.aihub.service.TutorialService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Spring MVC controller for the homepage ({@code /}), partitioning pinned featured tutorials
 * from the standard library grid alongside free-first featured AI deals.
 */
@Controller
public class HomeController {
    private final TutorialService tutorials;
    private final AiDealService deals;

    public HomeController(TutorialService tutorials, AiDealService deals) {
        this.tutorials = tutorials;
        this.deals = deals;
    }

    @GetMapping("/")
    public String home(@RequestParam(defaultValue = "") String search,
                       @RequestParam(defaultValue = "") String category, Model model) {
        String normalizedSearch = TutorialService.normalizeQuery(search);
        String normalizedCategory = TutorialService.normalizeCategory(category);
        List<Tutorial> matched = tutorials.search(normalizedSearch, normalizedCategory);
        if (matched == null) {
            matched = List.of();
        }
        List<Tutorial> featuredTutorials = matched.stream()
                .filter(Tutorial::isFeaturedTutorial)
                .toList();
        Tutorial featuredTutorial = featuredTutorials.isEmpty() ? null : featuredTutorials.get(0);
        List<Tutorial> gridTutorials = featuredTutorials.isEmpty()
                ? matched
                : matched.stream()
                        .filter(t -> !t.isFeaturedTutorial())
                        .toList();
        model.addAttribute("tutorials", matched);
        model.addAttribute("featuredTutorial", featuredTutorial);
        model.addAttribute("featuredTutorials", featuredTutorials);
        model.addAttribute("gridTutorials", gridTutorials);
        model.addAttribute("featuredDeals", deals.featured());
        model.addAttribute("categories", Tutorial.CATEGORIES);
        model.addAttribute("search", normalizedSearch);
        model.addAttribute("category", normalizedCategory);
        return "index";
    }
}
