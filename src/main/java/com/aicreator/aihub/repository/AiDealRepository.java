package com.aicreator.aihub.repository;

import java.util.List;
import java.util.Optional;

import com.aicreator.aihub.model.AiDeal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AiDealRepository extends JpaRepository<AiDeal, Long> {
    boolean existsByToolName(String toolName);

    Optional<AiDeal> findByToolNameIgnoreCase(String toolName);

    long countByLastVerifiedDateIsNotNull();

    @Query("""
            select d from AiDeal d
            where (:category = '' or d.category = :category)
            and locate(lower(:search), lower(d.toolName)) > 0
            order by
                case when d.freeAccessType = 'PAID_ONLY' then 1 else 0 end,
                d.toolName,
                d.id
            """)
    List<AiDeal> search(String search, String category);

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
    List<AiDeal> searchByPricing(String search, String category, String pricing);

    @Query("""
            select d from AiDeal d
            where (:category = '' or d.category = :category)
            and locate(lower(:search), lower(d.toolName)) > 0
            and d.cheapestPrice is not null
            and d.cheapestPrice > 0
            order by d.cheapestPrice asc, d.toolName asc, d.id asc
            """)
    List<AiDeal> searchCheapest(String search, String category);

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
