package com.sanedge.ecommerce.repository.review_detail;

import java.time.LocalDateTime;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.sanedge.ecommerce.models.review.ReviewDetail;

import io.r2dbc.spi.Readable;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class ReviewDetailRepositoryImpl implements ReviewDetailRepositoryCustom {

        private final DatabaseClient databaseClient;

        private ReviewDetail mapRowToReviewDetail(Readable row) {
                ReviewDetail reviewDetail = new ReviewDetail();

                reviewDetail.setReviewDetailId(row.get("review_detail_id", Long.class));
                reviewDetail.setReviewId(row.get("review_id", Integer.class));
                reviewDetail.setType(row.get("type", String.class));
                reviewDetail.setUrl(row.get("url", String.class));
                reviewDetail.setCaption(row.get("caption", String.class));

                reviewDetail.setCreatedAt(row.get("created_at", LocalDateTime.class));
                reviewDetail.setUpdatedAt(row.get("updated_at", LocalDateTime.class));
                reviewDetail.setDeletedAt(row.get("deleted_at", LocalDateTime.class));

                return reviewDetail;
        }

        @Override
        @Transactional
        public Mono<ReviewDetail> trashed(Long reviewDetailId) {
                String sql = "UPDATE review_details SET deleted_at = CURRENT_TIMESTAMP " +
                                "WHERE review_detail_id = :reviewDetailId AND deleted_at IS NULL " +
                                "RETURNING *";

                return databaseClient.sql(sql)
                                .bind("reviewDetailId", reviewDetailId)
                                .map(this::mapRowToReviewDetail)
                                .one();
        }

        @Override
        @Transactional
        public Mono<ReviewDetail> restore(Long reviewDetailId) {
                String sql = "UPDATE review_details SET deleted_at = NULL " +
                                "WHERE review_detail_id = :reviewDetailId AND deleted_at IS NOT NULL " +
                                "RETURNING *";

                return databaseClient.sql(sql)
                                .bind("reviewDetailId", reviewDetailId)
                                .map(this::mapRowToReviewDetail)
                                .one();
        }

        @Override
        @Transactional
        public Mono<Boolean> deletePermanent(Long reviewDetailId) {
                String sql = "DELETE FROM review_details " +
                                "WHERE review_detail_id = :reviewDetailId AND deleted_at IS NOT NULL";

                return databaseClient.sql(sql)
                                .bind("reviewDetailId", reviewDetailId)
                                .fetch()
                                .rowsUpdated()
                                .map(count -> count > 0);
        }

        @Override
        @Transactional
        public Mono<Boolean> restoreAllDeleted() {
                String sql = "UPDATE review_details SET deleted_at = NULL WHERE deleted_at IS NOT NULL";

                return databaseClient.sql(sql)
                                .fetch()
                                .rowsUpdated()
                                .map(count -> count > 0);
        }

        @Override
        @Transactional
        public Mono<Boolean> deleteAllDeleted() {
                String sql = "DELETE FROM review_details WHERE deleted_at IS NOT NULL";

                return databaseClient.sql(sql)
                                .fetch()
                                .rowsUpdated()
                                .map(count -> count > 0);
        }
}