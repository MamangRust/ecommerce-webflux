package com.sanedge.ecommerce.repository.merchant;

import com.sanedge.ecommerce.models.merchant.Merchant;

import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface MerchantQueryRepository extends R2dbcRepository<Merchant, Long> {
    @Query("""
                SELECT *
                FROM merchants
                WHERE deleted_at IS NULL
                  AND (
                        :keyword IS NULL
                        OR LOWER(name) LIKE CONCAT('%', LOWER(:keyword), '%')
                        OR LOWER(description) LIKE CONCAT('%', LOWER(:keyword), '%')
                        OR LOWER(address) LIKE CONCAT('%', LOWER(:keyword), '%')
                        OR LOWER(contact_email) LIKE CONCAT('%', LOWER(:keyword), '%')
                        OR LOWER(contact_phone) LIKE CONCAT('%', LOWER(:keyword), '%')
                      )
                ORDER BY created_at DESC
                LIMIT :limit OFFSET :offset
            """)
    Flux<Merchant> findActiveMerchants(
            @Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query("""
                SELECT COUNT(*)
                FROM merchants
                WHERE deleted_at IS NULL
                  AND (
                        :keyword IS NULL
                        OR LOWER(name) LIKE CONCAT('%', LOWER(:keyword), '%')
                        OR LOWER(description) LIKE CONCAT('%', LOWER(:keyword), '%')
                        OR LOWER(address) LIKE CONCAT('%', LOWER(:keyword), '%')
                        OR LOWER(contact_email) LIKE CONCAT('%', LOWER(:keyword), '%')
                        OR LOWER(contact_phone) LIKE CONCAT('%', LOWER(:keyword), '%')
                      )
            """)
    Mono<Long> countActiveMerchants(@Param("keyword") String keyword);

    @Query("""
                SELECT *
                FROM merchants
                WHERE deleted_at IS NOT NULL
                  AND (
                        :keyword IS NULL
                        OR LOWER(name) LIKE CONCAT('%', LOWER(:keyword), '%')
                        OR LOWER(description) LIKE CONCAT('%', LOWER(:keyword), '%')
                        OR LOWER(address) LIKE CONCAT('%', LOWER(:keyword), '%')
                        OR LOWER(contact_email) LIKE CONCAT('%', LOWER(:keyword), '%')
                        OR LOWER(contact_phone) LIKE CONCAT('%', LOWER(:keyword), '%')
                      )
                ORDER BY deleted_at DESC
                LIMIT :limit OFFSET :offset
            """)
    Flux<Merchant> findTrashedMerchants(
            @Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query("""
                SELECT COUNT(*)
                FROM merchants
                WHERE deleted_at IS NOT NULL
                  AND (
                        :keyword IS NULL
                        OR LOWER(name) LIKE CONCAT('%', LOWER(:keyword), '%')
                        OR LOWER(description) LIKE CONCAT('%', LOWER(:keyword), '%')
                        OR LOWER(address) LIKE CONCAT('%', LOWER(:keyword), '%')
                        OR LOWER(contact_email) LIKE CONCAT('%', LOWER(:keyword), '%')
                        OR LOWER(contact_phone) LIKE CONCAT('%', LOWER(:keyword), '%')
                      )
            """)
    Mono<Long> countTrashedMerchants(@Param("keyword") String keyword);

    @Query("""
                SELECT *
                FROM merchants
                WHERE (
                        :keyword IS NULL
                        OR LOWER(name) LIKE CONCAT('%', LOWER(:keyword), '%')
                        OR LOWER(description) LIKE CONCAT('%', LOWER(:keyword), '%')
                        OR LOWER(address) LIKE CONCAT('%', LOWER(:keyword), '%')
                        OR LOWER(contact_email) LIKE CONCAT('%', LOWER(:keyword), '%')
                        OR LOWER(contact_phone) LIKE CONCAT('%', LOWER(:keyword), '%')
                      )
                ORDER BY created_at DESC
                LIMIT :limit OFFSET :offset
            """)
    Flux<Merchant> findAllMerchants(
            @Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query("""
                SELECT COUNT(*)
                FROM merchants
                WHERE (
                        :keyword IS NULL
                        OR LOWER(name) LIKE CONCAT('%', LOWER(:keyword), '%')
                        OR LOWER(description) LIKE CONCAT('%', LOWER(:keyword), '%')
                        OR LOWER(address) LIKE CONCAT('%', LOWER(:keyword), '%')
                        OR LOWER(contact_email) LIKE CONCAT('%', LOWER(:keyword), '%')
                        OR LOWER(contact_phone) LIKE CONCAT('%', LOWER(:keyword), '%')
                      )
            """)
    Mono<Long> countAllMerchants(@Param("keyword") String keyword);

    @Query("""
                SELECT *
                FROM merchants
                WHERE merchant_id = :merchantId
                  AND deleted_at IS NULL
                LIMIT 1
            """)
    Mono<Merchant> findMerchantById(
            @Param("merchantId") Long merchantId);

    @Query("""
                SELECT *
                FROM merchants
                WHERE user_id = :userId
                  AND deleted_at IS NULL
                LIMIT 1
            """)
    Mono<Merchant> findMerchantByUserId(
            @Param("userId") Integer userId);
}