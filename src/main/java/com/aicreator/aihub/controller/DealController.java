package com.aicreator.aihub.controller;

import com.aicreator.aihub.model.AiDeal;
import com.aicreator.aihub.service.AiDealService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class DealController {
    private final AiDealService deals;

    public DealController(AiDealService deals) {
        this.deals = deals;
    }

    @GetMapping("/deals")
    public String deals(@RequestParam(defaultValue = "") String search,
                        @RequestParam(defaultValue = "") String category,
                        @RequestParam(defaultValue = "") String pricing,
                        @RequestParam(defaultValue = "recommended") String sort,
                        @RequestParam(defaultValue = "1") int page,
                        Model model) {
        String normalizedSearch = AiDealService.normalizeQuery(search);
        String normalizedCategory = AiDealService.normalizeCategory(category);
        String normalizedPricing = AiDealService.normalizePricing(pricing);
        String normalizedSort = AiDealService.normalizeSort(sort);

        Page<AiDeal> result = deals.findPage(
                normalizedSearch, normalizedCategory, normalizedPricing, normalizedSort,
                page, AiDealService.DEFAULT_PAGE_SIZE);
        if (result == null) {
            result = Page.empty();
        }

        int totalPages = result.getTotalPages();
        int currentPage = totalPages == 0 ? 1 : result.getNumber() + 1;
        long totalDeals = result.getTotalElements();
        long startItem = totalDeals == 0 ? 0 : (long) result.getNumber() * result.getSize() + 1;
        long endItem = totalDeals == 0 ? 0 : startItem + result.getNumberOfElements() - 1;
        boolean hasActiveFilters = !normalizedSearch.isEmpty()
                || !normalizedCategory.isEmpty()
                || !normalizedPricing.isEmpty()
                || !"recommended".equals(normalizedSort);

        model.addAttribute("deals", result.getContent());
        model.addAttribute("dealPage", result);
        model.addAttribute("totalDeals", totalDeals);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("startItem", startItem);
        model.addAttribute("endItem", endItem);
        model.addAttribute("categories", AiDeal.CATEGORY_LABELS);
        model.addAttribute("pricingFilters", AiDeal.PRICING_FILTERS);
        model.addAttribute("sortOptions", AiDealService.SORT_OPTIONS);
        model.addAttribute("search", normalizedSearch);
        model.addAttribute("category", normalizedCategory);
        model.addAttribute("pricing", normalizedPricing);
        model.addAttribute("sort", normalizedSort);
        model.addAttribute("hasActiveFilters", hasActiveFilters);
        return "deals";
    }
}
