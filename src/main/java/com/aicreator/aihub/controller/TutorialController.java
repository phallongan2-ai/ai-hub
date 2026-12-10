package com.aicreator.aihub.controller;

import java.util.List;

import com.aicreator.aihub.model.Tutorial;
import com.aicreator.aihub.service.MediaLinks;
import com.aicreator.aihub.service.TutorialService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class TutorialController {
    private final TutorialService tutorials;

    public TutorialController(TutorialService tutorials) {
        this.tutorials = tutorials;
    }

    @GetMapping("/tutorials")
    public String list(@RequestParam(defaultValue = "") String search,
                       @RequestParam(defaultValue = "") String category,
                       @RequestParam(defaultValue = "") String tool,
                       @RequestParam(defaultValue = "newest") String sort,
                       @RequestParam(defaultValue = "1") int page,
                       Model model) {
        String normalizedSearch = TutorialService.normalizeQuery(search);
        String normalizedCategory = TutorialService.normalizeCategory(category);
        String normalizedTool = TutorialService.normalizeQuery(tool);
        String normalizedSort = TutorialService.normalizeSort(sort);

        Page<Tutorial> result = tutorials.findPage(
                normalizedSearch, normalizedCategory, normalizedTool, normalizedSort,
                page, TutorialService.DEFAULT_PAGE_SIZE);
        if (result == null) {
            result = Page.empty();
        }
        List<String> availableTools = tutorials.listAvailableTools();
        if (availableTools == null) {
            availableTools = List.of();
        }

        int totalPages = result.getTotalPages();
        int currentPage = totalPages == 0 ? 1 : result.getNumber() + 1;
        long totalTutorials = result.getTotalElements();
        long startItem = totalTutorials == 0 ? 0 : (long) result.getNumber() * result.getSize() + 1;
        long endItem = totalTutorials == 0 ? 0 : startItem + result.getNumberOfElements() - 1;
        boolean hasActiveFilters = !normalizedSearch.isEmpty()
                || !normalizedCategory.isEmpty()
                || !normalizedTool.isEmpty()
                || !"newest".equals(normalizedSort);

        model.addAttribute("tutorials", result.getContent());
        model.addAttribute("tutorialPage", result);
        model.addAttribute("totalTutorials", totalTutorials);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("startItem", startItem);
        model.addAttribute("endItem", endItem);
        model.addAttribute("categories", Tutorial.CATEGORIES);
        model.addAttribute("availableTools", availableTools);
        model.addAttribute("sortOptions", TutorialService.ORDERED_SORT_OPTIONS);
        model.addAttribute("search", normalizedSearch);
        model.addAttribute("category", normalizedCategory);
        model.addAttribute("tool", normalizedTool);
        model.addAttribute("sort", normalizedSort);
        model.addAttribute("hasActiveFilters", hasActiveFilters);
        return "tutorials";
    }

    @GetMapping("/tutorials/{id}")
    public String detail(@PathVariable long id, Model model) {
        Tutorial tutorial = tutorials.get(id);
        model.addAttribute("tutorial", tutorial);
        model.addAttribute("steps", tutorial.getStepsContent().lines()
                .map(String::strip).filter(line -> !line.isEmpty()).toList());
        model.addAttribute("localVideoUrl", tutorial.getSafeLocalVideoUrl());
        model.addAttribute("embedUrl", MediaLinks.embed(tutorial.getVideoEmbedUrl()));
        model.addAttribute("videoLink", MediaLinks.watch(tutorial.getVideoEmbedUrl()));
        model.addAttribute("thumbnailUrl", tutorial.getSafeThumbnailUrl());
        return "detail";
    }
}
