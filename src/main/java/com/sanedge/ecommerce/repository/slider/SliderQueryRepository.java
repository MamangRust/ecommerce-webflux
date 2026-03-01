package com.sanedge.ecommerce.repository.slider;

import com.sanedge.ecommerce.models.Slider;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface SliderQueryRepository extends R2dbcRepository<Slider, Long> {
        @Query("""
                        SELECT *
                        FROM sliders
                        WHERE deleted_at IS NULL
                          AND (:keyword IS NULL OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%')))
                        ORDER BY created_at DESC
                        LIMIT :limit OFFSET :offset
                        """)
        Flux<Slider> findSliders(@Param("keyword") String keyword,
                        @Param("limit") int limit,
                        @Param("offset") int offset);

        @Query("""
                        SELECT COUNT(*)
                        FROM sliders
                        WHERE deleted_at IS NULL
                          AND (:keyword IS NULL OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%')))
                        """)
        Mono<Long> countSliders(@Param("keyword") String keyword);

        @Query("""
                        SELECT *
                        FROM sliders
                        WHERE deleted_at IS NULL
                          AND (:keyword IS NULL OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%')))
                        ORDER BY created_at DESC
                        LIMIT :limit OFFSET :offset
                        """)
        Flux<Slider> findActiveSliders(@Param("keyword") String keyword,
                        @Param("limit") int limit,
                        @Param("offset") int offset);

        @Query("""
                        SELECT COUNT(*)
                        FROM sliders
                        WHERE deleted_at IS NULL
                          AND (:keyword IS NULL OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%')))
                        """)
        Mono<Long> countActiveSliders(@Param("keyword") String keyword);

        @Query("""
                        SELECT *
                        FROM sliders
                        WHERE deleted_at IS NOT NULL
                          AND (:keyword IS NULL OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%')))
                        ORDER BY deleted_at DESC
                        LIMIT :limit OFFSET :offset
                        """)
        Flux<Slider> findTrashedSliders(@Param("keyword") String keyword,
                        @Param("limit") int limit,
                        @Param("offset") int offset);

        @Query("""
                        SELECT COUNT(*)
                        FROM sliders
                        WHERE deleted_at IS NOT NULL
                          AND (:keyword IS NULL OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%')))
                        """)
        Mono<Long> countTrashedSliders(@Param("keyword") String keyword);
}