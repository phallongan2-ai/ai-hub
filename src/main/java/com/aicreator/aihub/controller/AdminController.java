package com.aicreator.aihub.controller;

import com.aicreator.aihub.model.AiDeal;
import com.aicreator.aihub.model.Tutorial;
import com.aicreator.aihub.service.AiDealService;
import com.aicreator.aihub.service.MediaLinks;
import com.aicreator.aihub.service.TutorialService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final TutorialService tutorials;
    private final AiDealService deals;

    public AdminController(TutorialService tutorials, AiDealService deals) {
        this.tutorials = tutorials;
        this.deals = deals;
    }

    @InitBinder("tutorial")
    public void bindTutorial(WebDataBinder binder) {
        binder.setAllowedFields(
                "title", "category", "description", "difficulty", "duration",
                "thumbnailUrl", "videoEmbedUrl", "toolsUsed", "promptText", "stepsContent", "featured"
        );
    }

    @InitBinder("deal")
    public void bindDeal(WebDataBinder binder) {
        binder.setAllowedFields(
                "toolName", "category", "logoUrl", "freeAccessType", "hasFreeTrial",
                "hasStudentOffer", "studentOfferDetails", "freeLimitations", "freeMethod",
                "cheapestPrice", "optionalPaidPrice", "dealLink", "lastVerifiedDate"
        );
    }

    @GetMapping("/login")
    public String login() {
        return "admin/login";
    }

    @GetMapping({"", "/"})
    public String dashboard(Model model) {
        model.addAttribute("tutorialCount", tutorials.count());
        model.addAttribute("dealCount", deals.count());
        model.addAttribute("toolDeals", deals.search("", ""));
        return "admin/dashboard";
    }

    @GetMapping("/tutorials")
    public String listTutorial(Model model) {
        model.addAttribute("tutorials", tutorials.search("", ""));
        return "admin/tutorials";
    }

    @GetMapping("/tutorials/new")
    public String newTutorial(Model model) {
        model.addAttribute("tutorial", new Tutorial());
        return tutorialForm(model, null);
    }

    @PostMapping("/tutorials/new")
    public String createTutorial(@Valid @ModelAttribute("tutorial") Tutorial form, BindingResult errors,
                                 Model model, RedirectAttributes flash) {
        validateTutorialLink(form, errors);
        validateTutorialThumbnail(form, errors);
        if (errors.hasErrors()) {
            return tutorialForm(model, null);
        }
        tutorials.create(form);
        flash.addFlashAttribute("success", "Tutorial added.");
        return "redirect:/admin/tutorials";
    }

    @GetMapping("/tutorials/{id}/edit")
    public String editTutorial(@PathVariable long id, Model model) {
        model.addAttribute("tutorial", tutorials.get(id));
        return tutorialForm(model, id);
    }

    @PostMapping("/tutorials/{id}/edit")
    public String updateTutorial(@PathVariable long id, @Valid @ModelAttribute("tutorial") Tutorial form,
                                 BindingResult errors, Model model, RedirectAttributes flash) {
        validateTutorialLink(form, errors);
        validateTutorialThumbnail(form, errors);
        if (errors.hasErrors()) {
            tutorials.get(id);
            return tutorialForm(model, id);
        }
        tutorials.update(id, form);
        flash.addFlashAttribute("success", "Tutorial updated.");
        return "redirect:/admin/tutorials";
    }

    @PostMapping("/tutorials/{id}/pin")
    public String togglePinTutorial(@PathVariable long id, RedirectAttributes flash) {
        boolean pinned = tutorials.toggleFeatured(id);
        flash.addFlashAttribute("success", pinned
                ? "Tutorial pinned as featured."
                : "Tutorial unpinned from featured.");
        return "redirect:/admin/tutorials";
    }

    @PostMapping("/tutorials/{id}/delete")
    public String deleteTutorial(@PathVariable long id, RedirectAttributes flash) {
        tutorials.delete(id);
        flash.addFlashAttribute("success", "Tutorial deleted.");
        return "redirect:/admin/tutorials";
    }

    private String tutorialForm(Model model, Long id) {
        model.addAttribute("categories", Tutorial.CATEGORIES);
        model.addAttribute("difficulties", Tutorial.DIFFICULTIES);
        model.addAttribute("editing", id != null);
        model.addAttribute("formId", id);
        return "admin/tutorial-form";
    }

    @GetMapping("/deals")
    public String listAiDeal(Model model) {
        model.addAttribute("deals", deals.search("", ""));
        return "admin/deals";
    }

    @GetMapping("/deals/new")
    public String newAiDeal(Model model) {
        model.addAttribute("deal", new AiDeal());
        return dealForm(model, null);
    }

    @PostMapping("/deals/new")
    public String createAiDeal(@Valid @ModelAttribute("deal") AiDeal form, BindingResult errors,
                                 Model model, RedirectAttributes flash) {
        validateAiDealLink(form, errors);
        validateAiDealLogo(form, errors);
        if (errors.hasErrors()) {
            return dealForm(model, null);
        }
        deals.create(form);
        flash.addFlashAttribute("success", "Deal guide added.");
        return "redirect:/admin/deals";
    }

    @GetMapping("/deals/{id}/edit")
    public String editAiDeal(@PathVariable long id, Model model) {
        model.addAttribute("deal", deals.get(id));
        return dealForm(model, id);
    }

    @PostMapping("/deals/{id}/edit")
    public String updateAiDeal(@PathVariable long id, @Valid @ModelAttribute("deal") AiDeal form,
                                 BindingResult errors, Model model, RedirectAttributes flash) {
        validateAiDealLink(form, errors);
        validateAiDealLogo(form, errors);
        if (errors.hasErrors()) {
            deals.get(id);
            return dealForm(model, id);
        }
        deals.update(id, form);
        flash.addFlashAttribute("success", "Deal guide updated.");
        return "redirect:/admin/deals";
    }

    @PostMapping("/deals/{id}/delete")
    public String deleteAiDeal(@PathVariable long id, RedirectAttributes flash) {
        deals.delete(id);
        flash.addFlashAttribute("success", "Deal guide deleted.");
        return "redirect:/admin/deals";
    }

    private String dealForm(Model model, Long id) {
        model.addAttribute("categories", AiDeal.CATEGORY_LABELS);
        model.addAttribute("freeAccessTypes", AiDeal.FREE_ACCESS_LABELS);
        model.addAttribute("editing", id != null);
        model.addAttribute("formId", id);
        return "admin/deal-form";
    }

    private void validateTutorialLink(Tutorial form, BindingResult errors) {
        if (!errors.hasFieldErrors("videoEmbedUrl") && !MediaLinks.isValidTutorialVideo(form.getVideoEmbedUrl())) {
            errors.rejectValue("videoEmbedUrl", "embed",
                    "Enter an HTTPS YouTube/TikTok embed URL or a /videos/*.mp4 asset path.");
        }
    }

    private void validateTutorialThumbnail(Tutorial form, BindingResult errors) {
        if (!errors.hasFieldErrors("thumbnailUrl") && form.getThumbnailUrl() != null
                && !form.getThumbnailUrl().isBlank()
                && MediaLinks.thumbnail(form.getThumbnailUrl()) == null) {
            errors.rejectValue("thumbnailUrl", "thumbnail",
                    "Enter an HTTPS image URL or a /images/... asset path.");
        }
    }

    private void validateAiDealLink(AiDeal form, BindingResult errors) {
        if (!errors.hasFieldErrors("dealLink") && form.getSafeDealLink() == null) {
            errors.rejectValue("dealLink", "link", "Enter a valid HTTPS reference URL.");
        }
    }

    private void validateAiDealLogo(AiDeal form, BindingResult errors) {
        if (!errors.hasFieldErrors("logoUrl") && form.getLogoUrl() != null && !form.getLogoUrl().isBlank()
                && form.getSafeLogoUrl() == null) {
            errors.rejectValue("logoUrl", "logo", "Enter an HTTPS logo URL or a /images/logos/ asset path.");
        }
    }
}
