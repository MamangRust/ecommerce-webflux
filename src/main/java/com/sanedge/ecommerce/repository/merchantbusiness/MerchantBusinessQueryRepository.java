package com.sanedge.ecommerce.repository.merchantbusiness;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.merchant.MerchantBusinessInformation;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface MerchantBusinessQueryRepository
        extends R2dbcRepository<MerchantBusinessInformation, Integer> {

    @Query("""
                SELECT * FROM merchant_business_information
                WHERE deleted_at IS NULL
                AND (
                    :keyword IS NULL OR
                    LOWER(business_type) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(tax_id) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(website_url) LIKE LOWER(CONCAT('%', :keyword, '%'))
                )
                ORDER BY created_at DESC
                LIMIT :limit OFFSET :offset
            """)
    Flux<MerchantBusinessInformation> findMerchantBusinessInformation(
            @Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query("""
                SELECT COUNT(*)
                FROM merchant_business_information
                WHERE deleted_at IS NULL
                AND (
                    :keyword IS NULL OR
                    LOWER(business_type) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(tax_id) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(website_url) LIKE LOWER(CONCAT('%', :keyword, '%'))
                )
            """)
    Mono<Long> countMerchantBusinessInformation(@Param("keyword") String keyword);

    @Query("""
                SELECT * FROM merchant_business_information
                WHERE deleted_at IS NULL
                AND (
                    :keyword IS NULL OR
                    LOWER(business_type) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(tax_id) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(website_url) LIKE LOWER(CONCAT('%', :keyword, '%'))
                )
                ORDER BY created_at DESC
                LIMIT :limit OFFSET :offset
            """)
    Flux<MerchantBusinessInformation> findActiveMerchantBusinessInformation(
            @Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query("""
                SELECT COUNT(*)
                FROM merchant_business_information
                WHERE deleted_at IS NULL
                AND (
                    :keyword IS NULL OR
                    LOWER(business_type) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(tax_id) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(website_url) LIKE LOWER(CONCAT('%', :keyword, '%'))
                )
            """)
    Mono<Long> countActiveMerchantBusinessInformation(@Param("keyword") String keyword);

    @Query("""
                SELECT * FROM merchant_business_information
                WHERE deleted_at IS NOT NULL
                AND (
                    :keyword IS NULL OR
                    LOWER(business_type) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(tax_id) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(website_url) LIKE LOWER(CONCAT('%', :keyword, '%'))
                )
                ORDER BY created_at DESC
                LIMIT :limit OFFSET :offset
            """)
    Flux<MerchantBusinessInformation> findTrashedMerchantBusinessInformation(
            @Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query("""
                SELECT COUNT(*)
                FROM merchant_business_information
                WHERE deleted_at IS NOT NULL
                AND (
                    :keyword IS NULL OR
                    LOWER(business_type) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(tax_id) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                    LOWER(website_url) LIKE LOWER(CONCAT('%', :keyword, '%'))
                )
            """)
    Mono<Long> countTrashedMerchantBusinessInformation(@Param("keyword") String keyword);

    @Query("""
                SELECT * FROM merchant_business_information
                WHERE merchant_business_info_id = :merchantBusinessInfoId
                AND deleted_at IS NULL
                LIMIT 1
            """)
    Mono<MerchantBusinessInformation> findMerchantBusinessInformationById(
            @Param("merchantBusinessInfoId") Integer merchantBusinessInfoId);
}