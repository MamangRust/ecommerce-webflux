package com.sanedge.ecommerce.repository.review;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.review.Review;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface ReviewQueryRepository extends R2dbcRepository<Review, Long>, ReviewQueryRepositoryCustom {

       @Query("""
                         SELECT * FROM reviews
                         WHERE deleted_at IS NULL
                           AND (:keyword IS NULL OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                             OR LOWER(comment) LIKE LOWER(CONCAT('%', :keyword, '%')))
                         ORDER BY created_at DESC
                         LIMIT :limit OFFSET :offset
                     """)
       Flux<Review> findReviews(
                     @Param("keyword") String keyword,
                     @Param("limit") int limit,
                     @Param("offset") int offset);

       @Query("""
                         SELECT COUNT(*)
                         FROM reviews
                         WHERE deleted_at IS NULL
                           AND (:keyword IS NULL OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                             OR LOWER(comment) LIKE LOWER(CONCAT('%', :keyword, '%')))
                     """)
       Mono<Long> countAllReviews(@Param("keyword") String keyword);

       @Query("""
                         SELECT * FROM reviews
                         WHERE deleted_at IS NULL
                           AND (:keyword IS NULL OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                             OR LOWER(comment) LIKE LOWER(CONCAT('%', :keyword, '%')))
                         ORDER BY created_at DESC
                         LIMIT :limit OFFSET :offset
                     """)
       Flux<Review> findActiveReviews(
                     @Param("keyword") String keyword,
                     @Param("limit") int limit,
                     @Param("offset") int offset);

       @Query("""
                         SELECT COUNT(*)
                         FROM reviews
                         WHERE deleted_at IS NULL
                           AND (:keyword IS NULL OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                             OR LOWER(comment) LIKE LOWER(CONCAT('%', :keyword, '%')))
                     """)
       Mono<Long> countActiveReviews(@Param("keyword") String keyword);

       @Query("""
                         SELECT * FROM reviews
                         WHERE deleted_at IS NOT NULL
                           AND (:keyword IS NULL OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                             OR LOWER(comment) LIKE LOWER(CONCAT('%', :keyword, '%')))
                         ORDER BY deleted_at DESC
                         LIMIT :limit OFFSET :offset
                     """)
       Flux<Review> findTrashedReviews(
                     @Param("keyword") String keyword,
                     @Param("limit") int limit,
                     @Param("offset") int offset);

       @Query("""
                         SELECT COUNT(*)
                         FROM reviews
                         WHERE deleted_at IS NOT NULL
                           AND (:keyword IS NULL OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                             OR LOWER(comment) LIKE LOWER(CONCAT('%', :keyword, '%')))
                     """)
       Mono<Long> countTrashedReviews(@Param("keyword") String keyword);

       @Query("SELECT * FROM reviews WHERE review_id = :reviewId AND deleted_at IS NULL LIMIT 1")
       Mono<Review> findReviewById(@Param("reviewId") Long reviewId);
}