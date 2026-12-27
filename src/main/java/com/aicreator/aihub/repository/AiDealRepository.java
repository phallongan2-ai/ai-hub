package com.aicreator.aihub.repository;

import java.util.List;
import java.util.Optional;

import com.aicreator.aihub.model.AiDeal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Spring Data JPA repository for {@link AiDeal} persistence, combined category/pricing filtering,
 * free-first featured prioritization, and USD price/name sorting.
 */
public interface AiDealRepository extends JpaRepository<AiDeal, Long> {
    boolean existsByToolName(String toolName);

    Optional<AiDeal> findByToolNameIgnoreCase(String toolName);

    long countByLastVerifiedDateIsNotNull();

    long countByHasStudentOfferTrue();

    @Query("select count(d) from AiDeal d where d.freeAccessType is null or d.freeAccessType <> 'PAID_ONLY'")
    long countFreeAccessDeals();

    String FILTER_WHERE = """
            where (:category = '' or d.category = :category)
            and (:search = '' or locate(lower(:search), lower(d.toolName)) > 0)
            and (
                :pricing = ''
                or (:pricing = 'free-forever' and (d.freeAccessType = 'FREE_FOREVER' or d.freeAccessType is null))
                or (:pricing = 'free-credits' and d.freeAccessType = 'FREE_CREDITS')
                or (:pricing = 'free-trial' and (d.freeAccessType = 'FREE_TRIAL' or d.hasFreeTrial = true))
                or (:pricing = 'student-offers' and d.hasStudentOffer = true)
                or (:pricing = 'cheapest-plans' and d.cheapestPrice is not null and d.cheapestPrice > 0)
            )
            """;

    @Query("""
            select d from AiDeal d
            where (:category = '' or d.category = :category)
            and locate(lower(:search), lower(d.toolName)) > 0
            order by
                case when d.freeAccessType = 'PAID_ONLY' then 1 else 0 end,
                d.toolName,
                d.id
            """)
    List<AiDeal> search(@Param("search") String search, @Param("category") String category);

    @Query("""
            select d from AiDeal d
            where (:category = '' or d.category = :category)
            and locate(lower(:search), lower(d.toolName)) > 0
            and (
                :pricing = ''
                or (:pricing = 'free-forever' and (d.freeAccessType = 'FREE_FOREVER' or d.freeAccessType is null))
                or (:pricing = 'free-credits' and d.freeAccessType = 'FREE_CREDITS')
                or (:pricing = 'free-trial' and (d.freeAccessType = 'FREE_TRIAL' or d.hasFreeTrial = true))
                or (:pricing = 'student-offers' and d.hasStudentOffer = true)
            )
            order by
                case when d.freeAccessType = 'PAID_ONLY' then 1 else 0 end,
                case
                    when d.freeAccessType = 'FREE_FOREVER' or d.freeAccessType is null then 0
                    when d.freeAccessType = 'FREE_CREDITS' then 1
                    when d.freeAccessType = 'FREE_TRIAL' then 2
                    else 3
                end,
                d.toolName,
                d.id
            """)
    List<AiDeal> searchByPricing(@Param("search") String search,
                                 @Param("category") String category,
                                 @Param("pricing") String pricing);

    @Query("""
            select d from AiDeal d
            where (:category = '' or d.category = :category)
            and locate(lower(:search), lower(d.toolName)) > 0
            and d.cheapestPrice is not null
            and d.cheapestPrice > 0
            order by d.cheapestPrice asc, d.toolName asc, d.id asc
            """)
    List<AiDeal> searchCheapest(@Param("search") String search, @Param("category") String category);

    @Query(
            value = "select d from AiDeal d " + FILTER_WHERE + """
                    order by
                        case when d.freeAccessType = 'PAID_ONLY' then 1 else 0 end,
                        case
                            when d.freeAccessType = 'FREE_FOREVER' or d.freeAccessType is null then 0
                            when d.freeAccessType = 'FREE_CREDITS' then 1
                            when d.freeAccessType = 'FREE_TRIAL' then 2
                            else 3
                        end,
                        lower(d.toolName) asc,
                        d.id asc
                    """,
            countQuery = "select count(d) from AiDeal d " + FILTER_WHERE
    )
    Page<AiDeal> findFilteredRecommended(@Param("search") String search,
                                         @Param("category") String category,
                                         @Param("pricing") String pricing,
                                         Pageable pageable);

    @Query(
            value = """
                    select d from AiDeal d
                    where (:category = '' or d.category = :category)
                    and (:search = '' or locate(lower(:search), lower(d.toolName)) > 0)
                    and d.cheapestPrice is not null
                    and d.cheapestPrice > 0
                    order by d.cheapestPrice asc, lower(d.toolName) asc, d.id asc
                    """,
            countQuery = """
                    select count(d) from AiDeal d
                    where (:category = '' or d.category = :category)
                    and (:search = '' or locate(lower(:search), lower(d.toolName)) > 0)
                    and d.cheapestPrice is not null
                    and d.cheapestPrice > 0
                    """
    )
    Page<AiDeal> findFilteredCheapest(@Param("search") String search,
                                      @Param("category") String category,
                                      Pageable pageable);

    @Query(
            value = "select d from AiDeal d " + FILTER_WHERE + """
                    order by
                        case when d.freeAccessType = 'PAID_ONLY' then 1 else 0 end asc,
                        case when d.cheapestPrice is null then 1 else 0 end asc,
                        d.cheapestPrice asc,
                        lower(d.toolName) asc,
                        d.id asc
                    """,
            countQuery = "select count(d) from AiDeal d " + FILTER_WHERE
    )
    Page<AiDeal> findFilteredByPriceAsc(@Param("search") String search,
                                        @Param("category") String category,
                                        @Param("pricing") String pricing,
                                        Pageable pageable);

    @Query(
            value = "select d from AiDeal d " + FILTER_WHERE + """
                    order by
                        case when d.freeAccessType = 'PAID_ONLY' then 0 else 1 end asc,
                        case when d.cheapestPrice is null then 1 else 0 end asc,
                        d.cheapestPrice desc,
                        lower(d.toolName) asc,
                        d.id asc
                    """,
            countQuery = "select count(d) from AiDeal d " + FILTER_WHERE
    )
    Page<AiDeal> findFilteredByPriceDesc(@Param("search") String search,
                                         @Param("category") String category,
                                         @Param("pricing") String pricing,
                                         Pageable pageable);

    @Query(
            value = "select d from AiDeal d " + FILTER_WHERE + "order by lower(d.toolName) asc, d.id asc",
            countQuery = "select count(d) from AiDeal d " + FILTER_WHERE
    )
    Page<AiDeal> findFilteredByNameAsc(@Param("search") String search,
                                       @Param("category") String category,
                                       @Param("pricing") String pricing,
                                       Pageable pageable);

    @Query(
            value = "select d from AiDeal d " + FILTER_WHERE + "order by lower(d.toolName) desc, d.id desc",
            countQuery = "select count(d) from AiDeal d " + FILTER_WHERE
    )
    Page<AiDeal> findFilteredByNameDesc(@Param("search") String search,
                                        @Param("category") String category,
                                        @Param("pricing") String pricing,
                                        Pageable pageable);

    @Query("""
            select d from AiDeal d
            order by
                case when d.freeAccessType = 'PAID_ONLY' then 1 else 0 end,
                case
                    when d.freeAccessType = 'FREE_FOREVER' or d.freeAccessType is null then 0
                    when d.freeAccessType = 'FREE_CREDITS' then 1
                    when d.freeAccessType = 'FREE_TRIAL' then 2
                    else 3
                end,
                case when d.hasStudentOffer = true then 0 else 1 end,
                d.id asc
            """)
    List<AiDeal> findFeaturedPrioritizingFree();
}
