package com.aicreator.aihub.repository;

import java.util.List;
import java.util.Set;

import com.aicreator.aihub.model.FavoriteTutorial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    boolean existsByUserIdAndTutorialId(Long userId, Long tutorialId);

    long countByUserId(Long userId);

    @Query("SELECT f.user.id, COUNT(f) FROM FavoriteTutorial f GROUP BY f.user.id")
    List<Object[]> countGroupedByUserId();

    long deleteByUserIdAndTutorialId(Long userId, Long tutorialId);

    void deleteByTutorialId(Long tutorialId);
}
