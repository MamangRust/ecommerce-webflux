package com.sanedge.ecommerce.repository.review;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sanedge.ecommerce.models.review.ReviewDetail;
import com.sanedge.ecommerce.models.review.ReviewRelationsDetail;

import io.r2dbc.spi.Row;
import io.r2dbc.spi.RowMetadata;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class ReviewQueryRepositoryImpl implements ReviewQueryRepositoryCustom {

    private final DatabaseClient databaseClient;
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    @Transactional(readOnly = true)
    public Flux<ReviewRelationsDetail> findByMerchantId(Integer merchantId, Integer rating, String search,
            Integer limit, Integer offset) {
        String baseSql = """
                FROM reviews r
                JOIN products p ON r.product_id = p.product_id
                WHERE r.deleted_at IS NULL
                  AND p.merchant_id = :merchantId
                  AND (:rating IS NULL OR r.rating = :rating)
                  AND (
                        :search IS NULL
                        OR r.name ILIKE CONCAT('%', :search, '%')
                        OR r.comment ILIKE CONCAT('%', :search, '%')
                      )
                """;

        return executeQuery(baseSql, merchantId, null, rating, search, limit, offset);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<ReviewRelationsDetail> findByProductId(Integer productId, Integer rating, String search, Integer limit,
            Integer offset) {
        String baseSql = """
                FROM reviews r
                WHERE r.deleted_at IS NULL
                  AND r.product_id = :productId
                  AND (:rating IS NULL OR r.rating = :rating)
                  AND (
                        :search IS NULL
                        OR r.name ILIKE CONCAT('%', :search, '%')
                        OR r.comment ILIKE CONCAT('%', :search, '%')
                      )
                """;

        return executeQuery(baseSql, null, productId, rating, search, limit, offset);
    }

    private Flux<ReviewRelationsDetail> executeQuery(String baseSql, Integer merchantId, Integer productId,
            Integer rating, String search, Integer limit, Integer offset) {
        String dataSql = """
                SELECT
                    r.review_id,
                    r.user_id,
                    r.product_id,
                    r.name,
                    r.comment,
                    r.rating,
                    r.created_at,
                    r.updated_at,
                    r.deleted_at,
                    COALESCE(
                        (SELECT json_agg(
                            jsonb_build_object(
                                'detail_id', rd.detail_id,
                                'type', rd.type,
                                'url', rd.url,
                                'caption', rd.caption,
                                'created_at', rd.created_at
                            )
                        )
                        FROM review_details rd
                        WHERE rd.review_id = r.review_id),
                        '[]'
                    ) AS review_details
                """ + baseSql + """
                ORDER BY r.created_at DESC
                LIMIT :limit OFFSET :offset
                """;

        DatabaseClient.GenericExecuteSpec spec = databaseClient.sql(dataSql)
                .bind("rating", rating)
                .bind("limit", limit)
                .bind("offset", offset);

        if (merchantId != null) {
            spec = spec.bind("merchantId", merchantId);
        }
        if (productId != null) {
            spec = spec.bind("productId", productId);
        }

        if (search != null && !search.isBlank()) {
            spec = spec.bind("search", search);
        } else {
            spec = spec.bind("search", (String) null);
        }

        return spec.map((row, metadata) -> mapRow(row, metadata)).all();
    }

    @Override
    public Mono<Long> countByMerchantId(Integer merchantId, Integer rating, String search) {
        String sql = """
                SELECT COUNT(*)
                FROM reviews r
                JOIN products p ON r.product_id = p.product_id
                WHERE r.deleted_at IS NULL
                  AND p.merchant_id = :merchantId
                  AND (:rating IS NULL OR r.rating = :rating)
                  AND (
                        :search IS NULL
                        OR r.name ILIKE CONCAT('%', :search, '%')
                        OR r.comment ILIKE CONCAT('%', :search, '%')
                      )
                """;

        DatabaseClient.GenericExecuteSpec spec = databaseClient.sql(sql)
                .bind("merchantId", merchantId)
                .bind("rating", rating);

        if (search != null && !search.isBlank()) {
            spec = spec.bind("search", search);
        } else {
            spec = spec.bind("search", (String) null);
        }

        return spec.map(row -> row.get(0, Long.class)).one();
    }

    @Override
    public Mono<Long> countByProductId(Integer productId, Integer rating, String search) {
        String sql = """
                SELECT COUNT(*)
                FROM reviews r
                WHERE r.deleted_at IS NULL
                  AND r.product_id = :productId
                  AND (:rating IS NULL OR r.rating = :rating)
                  AND (
                        :search IS NULL
                        OR r.name ILIKE CONCAT('%', :search, '%')
                        OR r.comment ILIKE CONCAT('%', :search, '%')
                      )
                """;

        DatabaseClient.GenericExecuteSpec spec = databaseClient.sql(sql)
                .bind("productId", productId)
                .bind("rating", rating);

        if (search != null && !search.isBlank()) {
            spec = spec.bind("search", search);
        } else {
            spec = spec.bind("search", (String) null);
        }

        return spec.map(row -> row.get(0, Long.class)).one();
    }

    private ReviewRelationsDetail mapRow(Row row, RowMetadata rowMetadata) {
        ReviewRelationsDetail dto = new ReviewRelationsDetail();

        dto.setId(row.get("review_id", Integer.class));
        dto.setUserId(row.get("user_id", Integer.class));
        dto.setProductId(row.get("product_id", Integer.class));
        dto.setName(row.get("name", String.class));
        dto.setComment(row.get("comment", String.class));
        dto.setRating(row.get("rating", Integer.class));

        if (row.get("created_at") != null)
            dto.setCreatedAt(row.get("created_at").toString());
        if (row.get("updated_at") != null)
            dto.setUpdatedAt(row.get("updated_at").toString());
        if (row.get("deleted_at") != null)
            dto.setDeletedAt(row.get("deleted_at").toString());

        String jsonDetails = row.get("review_details", String.class);
        if (jsonDetails != null && !jsonDetails.equals("[]")) {
            try {
                ReviewDetail[] detailsArray = mapper.readValue(jsonDetails, ReviewDetail[].class);
                List<ReviewDetail> detailsList = Arrays.stream(detailsArray)
                        .map(d -> new ReviewDetail(
                                d.getReviewDetailId(),
                                d.getReviewId(),
                                d.getType(),
                                d.getUrl(),
                                d.getCaption()))
                        .toList();
                dto.setReviewDetail(detailsList);
            } catch (JsonProcessingException e) {
                dto.setReviewDetail(Collections.emptyList());
            }
        } else {
            dto.setReviewDetail(Collections.emptyList());
        }

        return dto;
    }
}