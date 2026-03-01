package com.sanedge.ecommerce.repository.review;

import java.time.LocalDateTime;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.sanedge.ecommerce.models.review.Review;

import io.r2dbc.spi.Readable; // Import interface Readable
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class ReviewCommandRepositoryImpl implements ReviewCommandRepositoryCustom {

        private final DatabaseClient databaseClient;

        private Review mapRowToReview(Readable row) {
                Review review = new Review();

                review.setReviewId(row.get("review_id", Long.class));
                review.setUserId(row.get("user_id", Integer.class));
                review.setProductId(row.get("product_id", Integer.class));
                review.setRating(row.get("rating", Integer.class));
                review.setComment(row.get("comment", String.class));

                review.setCreatedAt(row.get("created_at", LocalDateTime.class));
                review.setUpdatedAt(row.get("updated_at", LocalDateTime.class));
                review.setDeletedAt(row.get("deleted_at", LocalDateTime.class));

                return review;
        }

        @Override
        @Transactional
        public Mono<Review> trashed(Long reviewId) {
                String sql = "UPDATE reviews SET deleted_at = CURRENT_TIMESTAMP " +
                                "WHERE review_id = :reviewId AND deleted_at IS NULL " +
                                "RETURNING *";

                return databaseClient.sql(sql)
                                .bind("reviewId", reviewId)
                                .map(this::mapRowToReview) // Sekarang ini akan valid
                                .one();
        }

        @Override
        @Transactional
        public Mono<Review> restore(Long reviewId) {
                String sql = "UPDATE reviews SET deleted_at = NULL " +
                                "WHERE review_id = :reviewId AND deleted_at IS NOT NULL " +
                                "RETURNING *";

                return databaseClient.sql(sql)
                                .bind("reviewId", reviewId)
                                .map(this::mapRowToReview) // Sekarang ini akan valid
                                .one();
        }

        @Override
        @Transactional
        public Mono<Boolean> deletePermanent(Long reviewId) {
                String sql = "DELETE FROM reviews WHERE review_id = :reviewId AND deleted_at IS NOT NULL";

                return databaseClient.sql(sql)
                                .bind("reviewId", reviewId)
                                .fetch()
                                .rowsUpdated()
                                .map(count -> count > 0);
        }

        @Override
        @Transactional
        public Mono<Boolean> restoreAllDeleted() {
                String sql = "UPDATE reviews SET deleted_at = NULL WHERE deleted_at IS NOT NULL";

                return databaseClient.sql(sql)
                                .fetch()
                                .rowsUpdated()
                                .map(count -> count > 0);
        }

        @Override
        @Transactional
        public Mono<Boolean> deleteAllDeleted() {
                String sql = "DELETE FROM reviews WHERE deleted_at IS NOT NULL";

                return databaseClient.sql(sql)
                                .fetch()
                                .rowsUpdated()
                                .map(count -> count > 0);
        }
}