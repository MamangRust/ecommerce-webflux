package com.sanedge.ecommerce.repository.merchantpolicy;

import com.sanedge.ecommerce.models.merchant.MerchantPolicy;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface MerchantPolicyQueryRepository extends R2dbcRepository<MerchantPolicy, Long> {

    @Query("""
            SELECT *
            FROM merchant_policies
            WHERE (:keyword IS NULL
                OR LOWER(policy_type) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(description) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY created_at DESC
            LIMIT :limit OFFSET :offset
            """)
    Flux<MerchantPolicy> findMerchantPolicies(@Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query("""
            SELECT COUNT(*)
            FROM merchant_policies
            WHERE (:keyword IS NULL
                OR LOWER(policy_type) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(description) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Mono<Long> countMerchantPolicies(@Param("keyword") String keyword);

    @Query("""
            SELECT *
            FROM merchant_policies
            WHERE deleted_at IS NULL
              AND (:keyword IS NULL
                  OR LOWER(policy_type) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(description) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY created_at DESC
            LIMIT :limit OFFSET :offset
            """)
    Flux<MerchantPolicy> findActiveMerchantPolicies(@Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query("""
            SELECT COUNT(*)
            FROM merchant_policies
            WHERE deleted_at IS NULL
              AND (:keyword IS NULL
                  OR LOWER(policy_type) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(description) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Mono<Long> countActiveMerchantPolicies(@Param("keyword") String keyword);

    @Query("""
            SELECT *
            FROM merchant_policies
            WHERE deleted_at IS NOT NULL
              AND (:keyword IS NULL
                  OR LOWER(policy_type) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(description) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY deleted_at DESC
            LIMIT :limit OFFSET :offset
            """)
    Flux<MerchantPolicy> findTrashedMerchantPolicies(@Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query("""
            SELECT COUNT(*)
            FROM merchant_policies
            WHERE deleted_at IS NOT NULL
              AND (:keyword IS NULL
                  OR LOWER(policy_type) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(description) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Mono<Long> countTrashedMerchantPolicies(@Param("keyword") String keyword);

    @Query("""
            SELECT *
            FROM merchant_policies
            WHERE merchant_policy_id = :merchantPolicyId
              AND deleted_at IS NULL
            """)
    Mono<MerchantPolicy> findMerchantPolicyById(@Param("merchantPolicyId") Long merchantPolicyId);
}