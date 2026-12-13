package com.aicreator.aihub.service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.aicreator.aihub.model.Tutorial;
import com.aicreator.aihub.repository.FavoriteTutorialRepository;
import com.aicreator.aihub.repository.TutorialRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class TutorialService {
    public static final int DEFAULT_PAGE_SIZE = 3;
    public static final int MAX_PAGE_SIZE = 24;
    public static final Map<String, String> SORT_OPTIONS = Map.ofEntries(
            Map.entry("newest", "Newest (Featured first)"),
            Map.entry("oldest", "Oldest first"),
            Map.entry("title-asc", "Title (A–Z)"),
            Map.entry("title-desc", "Title (Z–A)")
    );
    public static final Map<String, String> ORDERED_SORT_OPTIONS;

    static {
        Map<String, String> ordered = new LinkedHashMap<>();
        ordered.put("newest", "Newest (Featured first)");
        ordered.put("oldest", "Oldest first");
        ordered.put("title-asc", "Title (A–Z)");
        ordered.put("title-desc", "Title (Z–A)");
        ORDERED_SORT_OPTIONS = Map.copyOf(ordered);
    }

    private final TutorialRepository repository;
    private final FavoriteTutorialRepository favoriteRepository;

    public TutorialService(TutorialRepository repository, FavoriteTutorialRepository favoriteRepository) {
        this.repository = repository;
        this.favoriteRepository = favoriteRepository;
    }

    public List<Tutorial> search(String search, String category) {
        return repository.search(normalizeQuery(search), normalizeCategory(category));
    }

    public Page<Tutorial> findPage(String search, String category, String tool, String sort, int page, int size) {
        String normalizedSearch = normalizeQuery(search);
        String normalizedCategory = normalizeCategory(category);
        String normalizedTool = normalizeQuery(tool);
        String normalizedSort = normalizeSort(sort);
        int safeSize = Math.max(1, Math.min(size, MAX_PAGE_SIZE));
        int safePage = Math.max(1, page);

        Page<Tutorial> result = queryBySort(
                normalizedSearch, normalizedCategory, normalizedTool, normalizedSort,
                PageRequest.of(safePage - 1, safeSize));
        if (result.getTotalPages() > 0 && safePage > result.getTotalPages()) {
            result = queryBySort(
                    normalizedSearch, normalizedCategory, normalizedTool, normalizedSort,
                    PageRequest.of(result.getTotalPages() - 1, safeSize));
        }
        return result;
    }

    public List<String> listAvailableTools() {
        List<String> rawTools = repository.findAllToolsUsed();
        if (rawTools == null || rawTools.isEmpty()) {
            return List.of();
        }
        Map<String, String> unique = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (String entry : rawTools) {
            if (entry == null || entry.isBlank()) {
                continue;
            }
            for (String token : entry.split(",")) {
                String clean = token.strip();
                if (!clean.isEmpty()) {
                    unique.putIfAbsent(clean, clean);
                }
            }
        }
        return List.copyOf(unique.values());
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
        return Tutorial.CATEGORIES.contains(trimmed) ? trimmed : "";
    }

    public static String normalizeSort(String sort) {
        if (sort == null) {
            return "newest";
        }
        String key = sort.strip().toLowerCase(Locale.ROOT);
        return ORDERED_SORT_OPTIONS.containsKey(key) ? key : "newest";
    }

    private Page<Tutorial> queryBySort(String search, String category, String tool, String sort, Pageable pageable) {
        return switch (sort) {
            case "oldest" -> repository.findFilteredOldest(search, category, tool, pageable);
            case "title-asc" -> repository.findFilteredByTitleAsc(search, category, tool, pageable);
            case "title-desc" -> repository.findFilteredByTitleDesc(search, category, tool, pageable);
            default -> repository.findFilteredNewest(search, category, tool, pageable);
        };
    }

    public long count() {
        return repository.count();
    }

    public long countFeatured() {
        return repository.countByFeaturedTrue();
    }

    public Tutorial get(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional
    public void create(Tutorial tutorial) {
        if (tutorial.isFeaturedTutorial() && tutorial.getPinnedAt() == null) {
            tutorial.setPinnedAt(LocalDateTime.now());
        } else if (!tutorial.isFeaturedTutorial()) {
            tutorial.setPinnedAt(null);
        }
        repository.save(tutorial);
    }

    @Transactional
    public void update(long id, Tutorial form) {
        Tutorial tutorial = get(id);
        tutorial.setTitle(form.getTitle());
        tutorial.setCategory(form.getCategory());
        tutorial.setDescription(form.getDescription());
        tutorial.setDifficulty(form.getDifficulty());
        tutorial.setDuration(form.getDuration());
        tutorial.setThumbnailUrl(form.getThumbnailUrl());
        tutorial.setToolsUsed(form.getToolsUsed());
        tutorial.setVideoEmbedUrl(form.getVideoEmbedUrl());
        tutorial.setPromptText(form.getPromptText());
        tutorial.setStepsContent(form.getStepsContent());
        if (form.getEstimatedTime() != null) {
            tutorial.setEstimatedTime(form.getEstimatedTime());
        }
        if (form.getAudioPreviewUrl() != null) {
            tutorial.setAudioPreviewUrl(form.getAudioPreviewUrl());
        }
        if (form.getPinOrder() != null) {
            tutorial.setPinOrder(form.getPinOrder());
        }
        boolean wasFeatured = tutorial.isFeaturedTutorial();
        boolean nowFeatured = form.isFeaturedTutorial();
        tutorial.setFeatured(nowFeatured);
        if (nowFeatured && (!wasFeatured || tutorial.getPinnedAt() == null)) {
            tutorial.setPinnedAt(LocalDateTime.now());
        } else if (!nowFeatured) {
            tutorial.setPinnedAt(null);
        }
    }

    @Transactional
    public boolean toggleFeatured(long id) {
        Tutorial tutorial = get(id);
        boolean next = !tutorial.isFeaturedTutorial();
        tutorial.setFeatured(next);
        tutorial.setPinnedAt(next ? LocalDateTime.now() : null);
        repository.save(tutorial);
        return next;
    }

    @Transactional
    public void delete(long id) {
        Tutorial tutorial = get(id);
        favoriteRepository.deleteByTutorialId(id);
        repository.delete(tutorial);
    }
}
