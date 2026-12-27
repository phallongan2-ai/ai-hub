package com.aicreator.aihub.repository;

import java.util.List;
import java.util.Set;

import com.aicreator.aihub.model.FavoriteTutorial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Spring Data JPA repository for member {@link FavoriteTutorial} bookmarks.
 * Provides join-fetched listing, single-query username lookups, grouped member save counts,
 * and cascading cleanup when tutorials are deleted.
 */
public interface FavoriteTutorialRepository extends JpaRepository<FavoriteTutorial, Long> {

    @Query("""
            SELECT f FROM FavoriteTutorial f
            JOIN FETCH f.tutorial
            WHERE f.user.id = :userId
            ORDER BY f.createdAt DESC, f.id DESC
            """)
    List<FavoriteTutorial> findByUserIdWithTutorialOrderByCreatedAtDesc(@Param("userId") Long userId);

    @Query("SELECT f.tutorial.id FROM FavoriteTutorial f WHERE f.user.id = :userId")
    Set<Long> findTutorialIdsByUserId(@Param("userId") Long userId);

    @Query("SELECT f.tutorial.id FROM FavoriteTutorial f WHERE LOWER(f.user.username) = LOWER(:username)")
    Set<Long> findTutorialIdsByUsernameIgnoreCase(@Param("username") String username);

    boolean existsByUserIdAndTutorialId(Long userId, Long tutorialId);

    @Query("SELECT CASE WHEN COUNT(f) > 0 THEN true ELSE false END FROM FavoriteTutorial f WHERE LOWER(f.user.username) = LOWER(:username) AND f.tutorial.id = :tutorialId")
    boolean existsByUsernameIgnoreCaseAndTutorialId(@Param("username") String username, @Param("tutorialId") Long tutorialId);

    long countByUserId(Long userId);

    @Query("SELECT COUNT(f) FROM FavoriteTutorial f WHERE LOWER(f.user.username) = LOWER(:username)")
    long countByUsernameIgnoreCase(@Param("username") String username);

    @Query("SELECT f.user.id, COUNT(f) FROM FavoriteTutorial f GROUP BY f.user.id")
    List<Object[]> countGroupedByUserId();

    long deleteByUserIdAndTutorialId(Long userId, Long tutorialId);

    void deleteByTutorialId(Long tutorialId);
}
