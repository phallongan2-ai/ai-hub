package com.aicreator.aihub.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import com.aicreator.aihub.model.AiDeal;
import com.aicreator.aihub.repository.AiDealRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Transactional service for AI Deals browsing, input normalization, free-first featured selection,
 * paginated filtering/sorting, and administrator CRUD operations.
 */
@Service
@Transactional(readOnly = true)
public class AiDealService {
    public static final int DEFAULT_PAGE_SIZE = 6;
    public static final int MAX_PAGE_SIZE = 24;
    public static final Map<String, String> SORT_OPTIONS;

    static {
        Map<String, String> ordered = new LinkedHashMap<>();
        ordered.put("recommended", "Recommended (Free first)");
        ordered.put("price-asc", "Starting price: Low to High");
        ordered.put("price-desc", "Starting price: High to Low");
        ordered.put("name-asc", "Tool name (A–Z)");
        ordered.put("name-desc", "Tool name (Z–A)");
        SORT_OPTIONS = Map.copyOf(ordered);
    }

    private final AiDealRepository repository;

    public AiDealService(AiDealRepository repository) {
        this.repository = repository;
    }

    public List<AiDeal> search(String search, String category) {
        return search(search, category, "");
    }

    public List<AiDeal> search(String search, String category, String pricing) {
        String normalizedSearch = normalizeQuery(search);
        String normalizedCategory = normalizeCategory(category);
        String normalizedPricing = normalizePricing(pricing);
        if ("cheapest-plans".equals(normalizedPricing)) {
            return repository.searchCheapest(normalizedSearch, normalizedCategory);
        }
        return repository.searchByPricing(normalizedSearch, normalizedCategory, normalizedPricing);
    }

    public Page<AiDeal> findPage(String search, String category, String pricing, String sort, int page, int size) {
        String normalizedSearch = normalizeQuery(search);
        String normalizedCategory = normalizeCategory(category);
        String normalizedPricing = normalizePricing(pricing);
        String normalizedSort = normalizeSort(sort);
        int safeSize = Math.max(1, Math.min(size, MAX_PAGE_SIZE));
        int safePage = Math.max(1, page);

        Page<AiDeal> result = queryBySort(
                normalizedSearch, normalizedCategory, normalizedPricing, normalizedSort,
                PageRequest.of(safePage - 1, safeSize));
        if (result.getTotalPages() > 0 && safePage > result.getTotalPages()) {
            result = queryBySort(
                    normalizedSearch, normalizedCategory, normalizedPricing, normalizedSort,
                    PageRequest.of(result.getTotalPages() - 1, safeSize));
        }
        return result;
    }

    private Page<AiDeal> queryBySort(String search, String category, String pricing, String sort, Pageable pageable) {
        return switch (sort) {
            case "price-asc" -> "cheapest-plans".equals(pricing)
                    ? repository.findFilteredCheapest(search, category, pageable)
                    : repository.findFilteredByPriceAsc(search, category, pricing, pageable);
            case "price-desc" -> repository.findFilteredByPriceDesc(search, category, pricing, pageable);
            case "name-asc" -> repository.findFilteredByNameAsc(search, category, pricing, pageable);
            case "name-desc" -> repository.findFilteredByNameDesc(search, category, pricing, pageable);
            default -> "cheapest-plans".equals(pricing)
                    ? repository.findFilteredCheapest(search, category, pageable)
                    : repository.findFilteredRecommended(search, category, pricing, pageable);
        };
    }

    public static String normalizeQuery(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.strip();
        return trimmed.length() > 120 ? trimmed.substring(0, 120) : trimmed;
    }

    public static String normalizeCategory(String category) {
        if (category == null) {
            return "";
        }
        String trimmed = category.strip();
        return switch (trimmed.toLowerCase(Locale.ROOT)) {
            case "video", "video ai" -> "Video";
            case "music", "music ai" -> "Music";
            case "voice", "voice ai" -> "Voice";
            default -> "";
        };
    }

    public static String normalizePricing(String pricing) {
        if (pricing == null) {
            return "";
        }
        String key = pricing.strip().toLowerCase(Locale.ROOT);
        if ("all".equals(key)) {
            return "";
        }
        return AiDeal.PRICING_FILTERS.containsKey(key) ? key : "";
    }

    public static String normalizeSort(String sort) {
        if (sort == null) {
            return "recommended";
        }
        String key = sort.strip().toLowerCase(Locale.ROOT);
        return SORT_OPTIONS.containsKey(key) ? key : "recommended";
    }

    public long count() {
        return repository.count();
    }

    public long countFreeAccessDeals() {
        return repository.countFreeAccessDeals();
    }

    public long countStudentOfferDeals() {
        return repository.countByHasStudentOfferTrue();
    }

    public List<AiDeal> featured() {
        List<AiDeal> ordered = repository.findFeaturedPrioritizingFree();
        if (ordered.size() <= 3) {
            return ordered;
        }
        // Prioritize free-access tools across Video AI, Music AI, and Voice AI first.
        List<AiDeal> picked = new ArrayList<>(3);
        Set<String> usedCategories = new HashSet<>();
        for (AiDeal deal : ordered) {
            if (deal.hasFreeAccess() && usedCategories.add(deal.getCategory())) {
                picked.add(deal);
                if (picked.size() == 3) {
                    return picked;
                }
            }
        }
        for (AiDeal deal : ordered) {
            if (!picked.contains(deal)) {
                picked.add(deal);
                if (picked.size() == 3) {
                    break;
                }
            }
        }
        return picked;
    }

    public AiDeal get(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional
    public void create(AiDeal deal) {
        normalizeForSave(deal);
        repository.save(deal);
    }

    @Transactional
    public void update(long id, AiDeal form) {
        AiDeal deal = get(id);
        deal.setToolName(form.getToolName());
        deal.setCategory(normalizeCategory(form.getCategory()));
        deal.setLogoUrl(blankToNull(form.getLogoUrl()));
        deal.setFreeAccessType(form.getEffectiveFreeAccessType());
        deal.setHasFreeTrial(form.getHasFreeTrial());
        deal.setHasStudentOffer(form.getHasStudentOffer());
        deal.setStudentOfferDetails(blankToNull(form.getStudentOfferDetails()));
        deal.setFreeLimitations(blankToNull(form.getFreeLimitations()));
        deal.setFreeMethod(form.getFreeMethod());
        deal.setCheapestPrice(form.getCheapestPrice());
        deal.setOptionalPaidPrice(blankToNull(form.getOptionalPaidPrice()));
        deal.setDealLink(form.getDealLink());
        deal.setLastVerifiedDate(form.getLastVerifiedDate() != null ? form.getLastVerifiedDate() : LocalDate.now());
    }

    @Transactional
    public void delete(long id) {
        repository.delete(get(id));
    }

    private void normalizeForSave(AiDeal deal) {
        deal.setCategory(normalizeCategory(deal.getCategory()));
        deal.setLogoUrl(blankToNull(deal.getLogoUrl()));
        deal.setFreeAccessType(deal.getEffectiveFreeAccessType());
        deal.setHasFreeTrial(deal.getHasFreeTrial());
        deal.setHasStudentOffer(deal.getHasStudentOffer());
        deal.setStudentOfferDetails(blankToNull(deal.getStudentOfferDetails()));
        deal.setFreeLimitations(blankToNull(deal.getFreeLimitations()));
        deal.setOptionalPaidPrice(blankToNull(deal.getOptionalPaidPrice()));
        if (deal.getLastVerifiedDate() == null) {
            deal.setLastVerifiedDate(LocalDate.now());
        }
    }

    private static String blankToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.strip();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
