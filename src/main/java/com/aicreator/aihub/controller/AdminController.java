package com.aicreator.aihub.controller;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.aicreator.aihub.model.AiDeal;
import com.aicreator.aihub.model.Tutorial;
import com.aicreator.aihub.model.User;
import com.aicreator.aihub.service.AiDealService;
import com.aicreator.aihub.service.FavoriteTutorialService;
import com.aicreator.aihub.service.MediaLinks;
import com.aicreator.aihub.service.TutorialService;
import com.aicreator.aihub.service.UserService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private static final Map<String, String> MEMBER_SORT_OPTIONS;

    static {
        Map<String, String> sorts = new LinkedHashMap<>();
        sorts.put("newest", "Newest members");
        sorts.put("oldest", "Oldest members");
        sorts.put("name-asc", "Full name (A–Z)");
        sorts.put("username-asc", "Username (A–Z)");
        MEMBER_SORT_OPTIONS = Map.copyOf(sorts);
    }

    private final TutorialService tutorials;
    private final AiDealService deals;
    private final UserService users;
    private final FavoriteTutorialService favorites;

    public AdminController(TutorialService tutorials,
                           AiDealService deals,
                           UserService users,
                           FavoriteTutorialService favorites) {
        this.tutorials = tutorials;
        this.deals = deals;
        this.users = users;
        this.favorites = favorites;
    }

    @InitBinder("tutorial")
    public void bindTutorial(WebDataBinder binder) {
        binder.setAllowedFields(
                "title", "category", "description", "difficulty", "duration", "estimatedTime",
                "thumbnailUrl", "videoEmbedUrl", "audioPreviewUrl", "toolsUsed", "promptText",
                "stepsContent", "featured", "pinOrder"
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
        Map<Long, Long> savedCounts = safeSavedCounts();
        List<User> recent = users.findRecentMembers();
        List<UserService.MemberSummary> recentMembers = (recent == null ? List.<User>of() : recent).stream()
                .map(u -> UserService.MemberSummary.from(u, savedCounts.getOrDefault(u.getId(), 0L)))
                .toList();

        model.addAttribute("tutorialCount", tutorials.count());
        model.addAttribute("featuredTutorialCount", tutorials.countFeatured());
        model.addAttribute("dealCount", deals.count());
        model.addAttribute("freeDealCount", deals.countFreeAccessDeals());
        model.addAttribute("studentOfferCount", deals.countStudentOfferDeals());
        model.addAttribute("memberCount", users.countMembers());
        model.addAttribute("favoriteCount", favorites.countAll());
        model.addAttribute("toolDeals", deals.search("", ""));
        model.addAttribute("recentMembers", recentMembers);
        return "admin/dashboard";
    }

    @GetMapping("/tutorials")
    public String listTutorial(@RequestParam(defaultValue = "") String search,
                               @RequestParam(defaultValue = "") String category,
                               Model model) {
        String normalizedSearch = TutorialService.normalizeQuery(search);
        String normalizedCategory = TutorialService.normalizeCategory(category);
        List<Tutorial> matched = tutorials.search(normalizedSearch, normalizedCategory);
        if (matched == null) {
            matched = List.of();
        }
        model.addAttribute("tutorials", matched);
        model.addAttribute("totalTutorials", tutorials.count());
        model.addAttribute("categories", Tutorial.CATEGORIES);
        model.addAttribute("search", normalizedSearch);
        model.addAttribute("category", normalizedCategory);
        model.addAttribute("hasActiveFilters", !normalizedSearch.isEmpty() || !normalizedCategory.isEmpty());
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
        validateTutorialAudio(form, errors);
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
        validateTutorialAudio(form, errors);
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
    public String listAiDeal(@RequestParam(defaultValue = "") String search,
                             @RequestParam(defaultValue = "") String category,
                             @RequestParam(defaultValue = "") String pricing,
                             Model model) {
        String normalizedSearch = AiDealService.normalizeQuery(search);
        String normalizedCategory = AiDealService.normalizeCategory(category);
        String normalizedPricing = AiDealService.normalizePricing(pricing);
        List<AiDeal> matched = deals.search(normalizedSearch, normalizedCategory, normalizedPricing);
        if (matched == null) {
            matched = List.of();
        }
        model.addAttribute("deals", matched);
        model.addAttribute("totalDeals", deals.count());
        model.addAttribute("categories", AiDeal.CATEGORY_LABELS);
        model.addAttribute("pricingFilters", AiDeal.PRICING_FILTERS);
        model.addAttribute("search", normalizedSearch);
        model.addAttribute("category", normalizedCategory);
        model.addAttribute("pricing", normalizedPricing);
        model.addAttribute("hasActiveFilters",
                !normalizedSearch.isEmpty() || !normalizedCategory.isEmpty() || !normalizedPricing.isEmpty());
        return "admin/deals";
    }

    @GetMapping("/users")
    public String listMembers(@RequestParam(defaultValue = "") String search,
                              @RequestParam(defaultValue = "") String filter,
                              @RequestParam(defaultValue = "newest") String sort,
                              Model model) {
        String normalizedSearch = TutorialService.normalizeQuery(search);
        String normalizedFilter = "with-favorites".equalsIgnoreCase(filter == null ? "" : filter.strip())
                ? "with-favorites"
                : "";
        String normalizedSort = normalizeMemberSort(sort);

        Map<Long, Long> savedCounts = safeSavedCounts();
        List<User> rawMembers = users.searchMembers(normalizedSearch);
        List<UserService.MemberSummary> members = (rawMembers == null ? List.<User>of() : rawMembers).stream()
                .map(u -> UserService.MemberSummary.from(u, savedCounts.getOrDefault(u.getId(), 0L)))
                .filter(m -> normalizedFilter.isEmpty() || m.savedCount() > 0)
                .sorted(memberComparator(normalizedSort))
                .toList();

        model.addAttribute("members", members);
        model.addAttribute("totalMembers", users.countMembers());
        model.addAttribute("totalFavorites", favorites.countAll());
        model.addAttribute("sortOptions", MEMBER_SORT_OPTIONS);
        model.addAttribute("search", normalizedSearch);
        model.addAttribute("filter", normalizedFilter);
        model.addAttribute("sort", normalizedSort);
        model.addAttribute("hasActiveFilters",
                !normalizedSearch.isEmpty() || !normalizedFilter.isEmpty() || !"newest".equals(normalizedSort));
        return "admin/users";
    }

    private Map<Long, Long> safeSavedCounts() {
        Map<Long, Long> counts = favorites.countSavedByUserId();
        return counts == null ? Map.of() : counts;
    }

    private static String normalizeMemberSort(String sort) {
        if (sort == null) {
            return "newest";
        }
        String key = sort.strip().toLowerCase(Locale.ROOT);
        return MEMBER_SORT_OPTIONS.containsKey(key) ? key : "newest";
    }

    private static Comparator<UserService.MemberSummary> memberComparator(String sort) {
        return switch (sort) {
            case "oldest" -> Comparator.comparing(
                    UserService.MemberSummary::createdAt, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(UserService.MemberSummary::id, Comparator.nullsLast(Comparator.naturalOrder()));
            case "name-asc" -> Comparator.comparing(
                    m -> m.fullName() == null ? "" : m.fullName().toLowerCase(Locale.ROOT));
            case "username-asc" -> Comparator.comparing(
                    m -> m.username() == null ? "" : m.username().toLowerCase(Locale.ROOT));
            default -> Comparator.comparing(
                    UserService.MemberSummary::createdAt, Comparator.nullsFirst(Comparator.reverseOrder()))
                    .thenComparing(UserService.MemberSummary::id, Comparator.nullsFirst(Comparator.reverseOrder()));
        };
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

    private void validateTutorialAudio(Tutorial form, BindingResult errors) {
        if (!errors.hasFieldErrors("audioPreviewUrl") && form.getAudioPreviewUrl() != null
                && !form.getAudioPreviewUrl().isBlank()
                && MediaLinks.localAudio(form.getAudioPreviewUrl()) == null) {
            errors.rejectValue("audioPreviewUrl", "audio",
                    "Enter a valid /audio/*.mp3, .wav, or .ogg asset path.");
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
