package com.aicreator.aihub.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.aicreator.aihub.model.FavoriteTutorial;
import com.aicreator.aihub.model.Tutorial;
import com.aicreator.aihub.model.User;
import com.aicreator.aihub.repository.FavoriteTutorialRepository;
import com.aicreator.aihub.repository.TutorialRepository;
import com.aicreator.aihub.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Business logic for member tutorial bookmarks and duplicate prevention.
 */
@Service
@Transactional(readOnly = true)
public class FavoriteTutorialService {
    private final FavoriteTutorialRepository favorites;
    private final UserRepository users;
    private final TutorialRepository tutorials;

    public FavoriteTutorialService(FavoriteTutorialRepository favorites,
                                   UserRepository users,
                                   TutorialRepository tutorials) {
        this.favorites = favorites;
        this.users = users;
        this.tutorials = tutorials;
    }

    public Set<Long> getSavedTutorialIds(String username) {
        if (username == null || username.isBlank()) {
            return Set.of();
        }
        return users.findByUsernameIgnoreCase(username.strip())
                .map(user -> favorites.findTutorialIdsByUserId(user.getId()))
                .orElse(Set.of());
    }

    public long countForUser(String username) {
        if (username == null || username.isBlank()) {
            return 0L;
        }
        return users.findByUsernameIgnoreCase(username.strip())
                .map(user -> favorites.countByUserId(user.getId()))
                .orElse(0L);
    }

    public long countAll() {
        return favorites.count();
    }

    public Map<Long, Long> countSavedByUserId() {
        List<Object[]> rows = favorites.countGroupedByUserId();
        if (rows == null || rows.isEmpty()) {
            return Map.of();
        }
        Map<Long, Long> counts = new HashMap<>();
        for (Object[] row : rows) {
            if (row != null && row.length >= 2 && row[0] instanceof Long userId && row[1] instanceof Number total) {
                counts.put(userId, total.longValue());
            }
        }
        return Map.copyOf(counts);
    }

    public boolean isSaved(String username, long tutorialId) {
        if (username == null || username.isBlank()) {
            return false;
        }
        return users.findByUsernameIgnoreCase(username.strip())
                .map(user -> favorites.existsByUserIdAndTutorialId(user.getId(), tutorialId))
                .orElse(false);
    }

    public List<FavoriteTutorial> listForUser(String username) {
        User member = requireMember(username);
        return favorites.findByUserIdWithTutorialOrderByCreatedAtDesc(member.getId());
    }

    @Transactional
    public boolean saveFavorite(String username, long tutorialId) {
        User member = requireMember(username);
        Tutorial tutorial = tutorials.findById(tutorialId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (favorites.existsByUserIdAndTutorialId(member.getId(), tutorialId)) {
            return false;
        }
        try {
            favorites.saveAndFlush(new FavoriteTutorial(member, tutorial));
            return true;
        } catch (DataIntegrityViolationException ex) {
            return false;
        }
    }

    @Transactional
    public boolean removeFavorite(String username, long tutorialId) {
        User member = requireMember(username);
        return favorites.deleteByUserIdAndTutorialId(member.getId(), tutorialId) > 0;
    }

    @Transactional
    public boolean toggleFavorite(String username, long tutorialId) {
        User member = requireMember(username);
        Tutorial tutorial = tutorials.findById(tutorialId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (favorites.existsByUserIdAndTutorialId(member.getId(), tutorialId)) {
            favorites.deleteByUserIdAndTutorialId(member.getId(), tutorialId);
            return false;
        }
        try {
            favorites.saveAndFlush(new FavoriteTutorial(member, tutorial));
            return true;
        } catch (DataIntegrityViolationException ex) {
            return true;
        }
    }

    private User requireMember(String username) {
        if (username == null || username.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return users.findByUsernameIgnoreCase(username.strip())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
    }
}
