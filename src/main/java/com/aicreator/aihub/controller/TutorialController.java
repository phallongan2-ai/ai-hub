package com.aicreator.aihub.controller;

import com.aicreator.aihub.model.Tutorial;
import com.aicreator.aihub.service.MediaLinks;
import com.aicreator.aihub.service.TutorialService;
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
                       @RequestParam(defaultValue = "") String category, Model model) {
        model.addAttribute("tutorials", tutorials.search(search, category));
        model.addAttribute("categories", Tutorial.CATEGORIES);
        model.addAttribute("search", search);
        model.addAttribute("category", category);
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
