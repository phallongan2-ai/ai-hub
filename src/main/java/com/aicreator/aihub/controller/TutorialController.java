package com.aicreator.aihub.controller;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.aicreator.aihub.config.TutorialGuideCatalog;
import com.aicreator.aihub.model.Tutorial;
import com.aicreator.aihub.service.MediaLinks;
import com.aicreator.aihub.service.TutorialService;
import org.springframework.core.io.ClassPathResource;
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
                .map(String::strip)
                .filter(line -> !line.isEmpty())
                .map(line -> line.replaceFirst("^\\d+[.)]\\s+", ""))
                .toList());
        String safeLocalVideoUrl = tutorial.getSafeLocalVideoUrl();
        boolean localVideoAvailable = safeLocalVideoUrl != null
                && new ClassPathResource("static" + safeLocalVideoUrl).exists();
        model.addAttribute("localVideoUrl", localVideoAvailable ? safeLocalVideoUrl : null);
        model.addAttribute("localVideoMissing", safeLocalVideoUrl != null && !localVideoAvailable);
        model.addAttribute("missingLocalVideoPath", safeLocalVideoUrl != null && !localVideoAvailable ? safeLocalVideoUrl : null);
        model.addAttribute("embedUrl", MediaLinks.embed(tutorial.getVideoEmbedUrl()));
        model.addAttribute("videoLink", MediaLinks.watch(tutorial.getVideoEmbedUrl()));
        model.addAttribute("thumbnailUrl", tutorial.getSafeThumbnailUrl());
        model.addAttribute("audioPreviewUrl", tutorial.getSafeAudioPreviewUrl());
        model.addAttribute("guide", TutorialGuideCatalog.forTutorial(tutorial));

        List<Tutorial> library = tutorials.search("", "");
        if (library == null) {
            library = List.of();
        }
        int currentIndex = -1;
        for (int i = 0; i < library.size(); i++) {
            Tutorial candidate = library.get(i);
            if (candidate.getId() != null && candidate.getId().equals(tutorial.getId())) {
                currentIndex = i;
                break;
            }
        }
        Tutorial prevTutorial = currentIndex > 0 ? library.get(currentIndex - 1) : null;
        Tutorial nextTutorial = (currentIndex >= 0 && currentIndex + 1 < library.size())
                ? library.get(currentIndex + 1) : null;

        Set<String> targetTools = tutorial.getToolList().stream()
                .map(s -> s.toLowerCase(java.util.Locale.ROOT))
                .collect(Collectors.toSet());
        List<Tutorial> relatedTutorials = library.stream()
                .filter(candidate -> candidate.getId() != null && !candidate.getId().equals(tutorial.getId()))
                .sorted(Comparator.<Tutorial>comparingInt(candidate -> {
                    int score = 0;
                    if (tutorial.getCategory() != null && candidate.getCategory() != null
                            && (candidate.getCategory().equals(tutorial.getCategory())
                            || tutorial.getCategory().contains(candidate.getCategory())
                            || candidate.getCategory().contains(tutorial.getCategory()))) {
                        score += 3;
                    }
                    for (String tool : candidate.getToolList()) {
                        if (targetTools.contains(tool.toLowerCase(java.util.Locale.ROOT))) {
                            score += 1;
                        }
                    }
                    return -score;
                }))
                .limit(3)
                .toList();

        model.addAttribute("prevTutorial", prevTutorial);
        model.addAttribute("nextTutorial", nextTutorial);
        model.addAttribute("relatedTutorials", relatedTutorials);
        return "detail";
    }
}
