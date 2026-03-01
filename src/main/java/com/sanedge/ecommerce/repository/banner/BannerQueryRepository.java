package com.sanedge.ecommerce.repository.banner;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.Banner;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface BannerQueryRepository extends R2dbcRepository<Banner, Long> {

    @Query("""
                SELECT * FROM banners
                WHERE deleted_at IS NULL
                AND (:keyword IS NULL OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%')))
                ORDER BY created_at DESC
                LIMIT :limit OFFSET :offset
            """)
    Flux<Banner> findBanners(
            @Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query("""
                SELECT COUNT(*)
                FROM banners
                WHERE deleted_at IS NULL
                AND (:keyword IS NULL OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Mono<Long> countBanners(@Param("keyword") String keyword);

    @Query("""
                SELECT * FROM banners
                WHERE deleted_at IS NULL
                AND is_active = true
                AND (:keyword IS NULL OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%')))
                ORDER BY created_at DESC
                LIMIT :limit OFFSET :offset
            """)
    Flux<Banner> findActiveBanners(
            @Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query("""
                SELECT COUNT(*)
                FROM banners
                WHERE deleted_at IS NULL
                AND is_active = true
                AND (:keyword IS NULL OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Mono<Long> countActiveBanners(@Param("keyword") String keyword);

    @Query("""
                SELECT * FROM banners
                WHERE deleted_at IS NOT NULL
                AND (:keyword IS NULL OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%')))
                ORDER BY created_at DESC
                LIMIT :limit OFFSET :offset
            """)
    Flux<Banner> findTrashedBanners(
            @Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query("""
                SELECT COUNT(*)
                FROM banners
                WHERE deleted_at IS NOT NULL
                AND (:keyword IS NULL OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Mono<Long> countTrashedBanners(@Param("keyword") String keyword);

    @Query("""
                SELECT * FROM banners
                WHERE deleted_at IS NULL
                AND LOWER(name) = LOWER(:name)
                LIMIT 1
            """)
    Mono<Banner> findByName(@Param("name") String name);
}