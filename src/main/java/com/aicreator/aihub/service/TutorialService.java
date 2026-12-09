package com.aicreator.aihub.service;

import java.time.LocalDateTime;
import java.util.List;

import com.aicreator.aihub.model.Tutorial;
import com.aicreator.aihub.repository.FavoriteTutorialRepository;
import com.aicreator.aihub.repository.TutorialRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class TutorialService {
    private final TutorialRepository repository;
    private final FavoriteTutorialRepository favoriteRepository;

    public TutorialService(TutorialRepository repository, FavoriteTutorialRepository favoriteRepository) {
        this.repository = repository;
        this.favoriteRepository = favoriteRepository;
    }

    public List<Tutorial> search(String search, String category) {
        return repository.search(search.strip(), category.strip());
    }

    public long count() {
        return repository.count();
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
