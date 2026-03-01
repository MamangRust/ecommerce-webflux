package com.sanedge.ecommerce.repository.merchantaward;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.merchant.MerchantCertificationAndAward;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface MerchantAwardQueryRepository
        extends R2dbcRepository<MerchantCertificationAndAward, Long> {
    @Query("""
                SELECT * FROM merchant_certifications_and_awards
                WHERE deleted_at IS NULL
                AND (
                    :keyword IS NULL OR
                    LOWER(title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(issued_by) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(certificate_url) LIKE LOWER(CONCAT('%', :keyword, '%'))
                )
                ORDER BY created_at DESC
                LIMIT :limit OFFSET :offset
            """)
    Flux<MerchantCertificationAndAward> findMerchantAwards(
            @Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query("""
                SELECT COUNT(*)
                FROM merchant_certifications_and_awards
                WHERE deleted_at IS NULL
                AND (
                    :keyword IS NULL OR
                    LOWER(title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(issued_by) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(certificate_url) LIKE LOWER(CONCAT('%', :keyword, '%'))
                )
            """)
    Mono<Long> countMerchantAwards(@Param("keyword") String keyword);

    @Query("""
                SELECT * FROM merchant_certifications_and_awards
                WHERE deleted_at IS NULL
                AND (
                    :keyword IS NULL OR
                    LOWER(title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(issued_by) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(certificate_url) LIKE LOWER(CONCAT('%', :keyword, '%'))
                )
                ORDER BY created_at DESC
                LIMIT :limit OFFSET :offset
            """)
    Flux<MerchantCertificationAndAward> findActiveMerchantAwards(
            @Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query("""
                SELECT COUNT(*)
                FROM merchant_certifications_and_awards
                WHERE deleted_at IS NULL
                AND (
                    :keyword IS NULL OR
                    LOWER(title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(issued_by) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(certificate_url) LIKE LOWER(CONCAT('%', :keyword, '%'))
                )
            """)
    Mono<Long> countActiveMerchantAwards(@Param("keyword") String keyword);

    @Query("""
                SELECT * FROM merchant_certifications_and_awards
                WHERE deleted_at IS NOT NULL
                AND (
                    :keyword IS NULL OR
                    LOWER(title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(issued_by) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(certificate_url) LIKE LOWER(CONCAT('%', :keyword, '%'))
                )
                ORDER BY created_at DESC
                LIMIT :limit OFFSET :offset
            """)
    Flux<MerchantCertificationAndAward> findTrashedMerchantAwards(
            @Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query("""
                SELECT COUNT(*)
                FROM merchant_certifications_and_awards
                WHERE deleted_at IS NOT NULL
                AND (
                    :keyword IS NULL OR
                    LOWER(title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(issued_by) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(certificate_url) LIKE LOWER(CONCAT('%', :keyword, '%'))
                )
            """)
    Mono<Long> countTrashedMerchantAwards(@Param("keyword") String keyword);

    @Query("""
                SELECT * FROM merchant_certifications_and_awards
                WHERE merchant_certification_id = :merchantCertificationId
                AND deleted_at IS NULL
                LIMIT 1
            """)
    Mono<MerchantCertificationAndAward> findMerchantAwardById(
            @Param("merchantCertificationId") Long merchantCertificationId);
}