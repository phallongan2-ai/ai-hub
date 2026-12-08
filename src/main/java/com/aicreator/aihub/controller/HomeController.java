package com.aicreator.aihub.controller;

import java.util.List;

import com.aicreator.aihub.model.Tutorial;
import com.aicreator.aihub.service.AiDealService;
import com.aicreator.aihub.service.TutorialService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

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
        List<Tutorial> matched = tutorials.search(search, category);
        Tutorial featuredTutorial = matched.stream()
                .filter(Tutorial::isFeaturedTutorial)
                .findFirst()
                .orElse(null);
        List<Tutorial> gridTutorials = featuredTutorial == null
                ? matched
                : matched.stream()
                        .filter(t -> t != featuredTutorial
                                && (featuredTutorial.getId() == null || !featuredTutorial.getId().equals(t.getId())))
                        .toList();
        model.addAttribute("tutorials", matched);
        model.addAttribute("featuredTutorial", featuredTutorial);
        model.addAttribute("gridTutorials", gridTutorials);
        model.addAttribute("featuredDeals", deals.featured());
        model.addAttribute("categories", Tutorial.CATEGORIES);
        model.addAttribute("search", search);
        model.addAttribute("category", category);
        return "index";
    }
}
