package com.aicreator.aihub.controller;

import com.aicreator.aihub.model.AiDeal;
import com.aicreator.aihub.service.AiDealService;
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
                        Model model) {
        String normalizedCategory = AiDealService.normalizeCategory(category);
        String normalizedPricing = AiDealService.normalizePricing(pricing);
        model.addAttribute("deals", deals.search(search, normalizedCategory, normalizedPricing));
        model.addAttribute("categories", AiDeal.CATEGORY_LABELS);
        model.addAttribute("pricingFilters", AiDeal.PRICING_FILTERS);
        model.addAttribute("search", search);
        model.addAttribute("category", normalizedCategory);
        model.addAttribute("pricing", normalizedPricing);
        return "deals";
    }
}
