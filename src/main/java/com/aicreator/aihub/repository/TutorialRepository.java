package com.aicreator.aihub.repository;

import java.util.List;
import java.util.Optional;

import com.aicreator.aihub.model.Tutorial;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Spring Data JPA repository for {@link Tutorial} persistence, dual-category filtering
 * ({@code Music AI / Video AI}), featured/pin-order sorting, and paginated search queries.
 */
public interface TutorialRepository extends JpaRepository<Tutorial, Long> {
    boolean existsByTitle(String title);

    Optional<Tutorial> findByTitle(String title);

    long countByFeaturedTrue();

    @Query("select t.toolsUsed from Tutorial t")
    List<String> findAllToolsUsed();

    @Query("""
            select t from Tutorial t
            where (:category = '' or t.category = :category
                   or (t.category = 'Music AI / Video AI' and (:category = 'Music AI' or :category = 'Video AI')))
            and (locate(lower(:search), lower(t.title)) > 0
                 or locate(lower(:search), lower(t.toolsUsed)) > 0
                 or locate(lower(:search), lower(t.category)) > 0
                 or (t.description is not null and locate(lower(:search), lower(t.description)) > 0))
            order by case when t.featured = true then 0 else 1 end asc,
                     coalesce(t.pinOrder, 999999) asc,
                     t.pinnedAt desc,
                     t.createdAt desc,
                     t.id desc
            """)
    List<Tutorial> search(@Param("search") String search, @Param("category") String category);

    String FILTER_WHERE = """
            where (:category = '' or t.category = :category
                   or (t.category = 'Music AI / Video AI' and (:category = 'Music AI' or :category = 'Video AI')))
            and (:tool = '' or locate(lower(:tool), lower(t.toolsUsed)) > 0)
            and (:search = ''
                 or locate(lower(:search), lower(t.title)) > 0
                 or locate(lower(:search), lower(t.toolsUsed)) > 0
                 or locate(lower(:search), lower(t.category)) > 0
                 or (t.description is not null and locate(lower(:search), lower(t.description)) > 0))
            """;

    @Query(
            value = "select t from Tutorial t " + FILTER_WHERE + """
                    order by case when t.featured = true then 0 else 1 end asc,
                             coalesce(t.pinOrder, 999999) asc,
                             t.pinnedAt desc,
                             t.createdAt desc,
                             t.id desc
                    """,
            countQuery = "select count(t) from Tutorial t " + FILTER_WHERE
    )
    Page<Tutorial> findFilteredNewest(@Param("search") String search,
                                      @Param("category") String category,
                                      @Param("tool") String tool,
                                      Pageable pageable);

    @Query(
            value = "select t from Tutorial t " + FILTER_WHERE + "order by t.createdAt asc, t.id asc",
            countQuery = "select count(t) from Tutorial t " + FILTER_WHERE
    )
    Page<Tutorial> findFilteredOldest(@Param("search") String search,
                                      @Param("category") String category,
                                      @Param("tool") String tool,
                                      Pageable pageable);

    @Query(
            value = "select t from Tutorial t " + FILTER_WHERE + "order by lower(t.title) asc, t.id asc",
            countQuery = "select count(t) from Tutorial t " + FILTER_WHERE
    )
    Page<Tutorial> findFilteredByTitleAsc(@Param("search") String search,
                                          @Param("category") String category,
                                          @Param("tool") String tool,
                                          Pageable pageable);

    @Query(
            value = "select t from Tutorial t " + FILTER_WHERE + "order by lower(t.title) desc, t.id desc",
            countQuery = "select count(t) from Tutorial t " + FILTER_WHERE
    )
    Page<Tutorial> findFilteredByTitleDesc(@Param("search") String search,
                                           @Param("category") String category,
                                           @Param("tool") String tool,
                                           Pageable pageable);
}
