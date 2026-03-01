package com.sanedge.ecommerce.repository.transaction;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.transaction.Transaction;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface TransactionQueryRepository extends R2dbcRepository<Transaction, Long> {
    @Query("""
        SELECT *
        FROM transactions
        WHERE deleted_at IS NULL
          AND (
                :keyword IS NULL
                OR LOWER(payment_method) LIKE CONCAT('%', LOWER(:keyword), '%')
                OR LOWER(status) LIKE CONCAT('%', LOWER(:keyword), '%')
              )
        ORDER BY created_at DESC
        LIMIT :limit OFFSET :offset
    """)
    Flux<Transaction> findTransactions(
            @Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset
    );

    @Query("""
        SELECT COUNT(*)
        FROM transactions
        WHERE deleted_at IS NULL
          AND (
                :keyword IS NULL
                OR LOWER(payment_method) LIKE CONCAT('%', LOWER(:keyword), '%')
                OR LOWER(status) LIKE CONCAT('%', LOWER(:keyword), '%')
              )
    """)
    Mono<Long> countTransactions(@Param("keyword") String keyword);


    @Query("""
        SELECT *
        FROM transactions
        WHERE deleted_at NOT NULL
          AND (
                :keyword IS NULL
                OR LOWER(payment_method) LIKE CONCAT('%', LOWER(:keyword), '%')
                OR LOWER(status) LIKE CONCAT('%', LOWER(:keyword), '%')
              )
        ORDER BY created_at DESC
        LIMIT :limit OFFSET :offset
    """)
    Flux<Transaction> findActiveTransactions(
            @Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset
    );

    @Query("""
        SELECT COUNT(*)
        FROM transactions
        WHERE deleted_at NOT NULL
          AND (
                :keyword IS NULL
                OR LOWER(payment_method) LIKE CONCAT('%', LOWER(:keyword), '%')
                OR LOWER(status) LIKE CONCAT('%', LOWER(:keyword), '%')
              )
    """)
    Mono<Long> countActiveTransactions(@Param("keyword") String keyword);


    @Query("""
        SELECT *
        FROM transactions
        WHERE deleted_at IS NOT NULL
          AND (
                :keyword IS NULL
                OR LOWER(payment_method) LIKE CONCAT('%', LOWER(:keyword), '%')
                OR LOWER(status) LIKE CONCAT('%', LOWER(:keyword), '%')
              )
        ORDER BY deleted_at DESC
        LIMIT :limit OFFSET :offset
    """)
    Flux<Transaction> findTrashedTransactions(
            @Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset
    );

    @Query("""
        SELECT COUNT(*)
        FROM transactions
        WHERE deleted_at IS NOT NULL
          AND (
                :keyword IS NULL
                OR LOWER(payment_method) LIKE CONCAT('%', LOWER(:keyword), '%')
                OR LOWER(status) LIKE CONCAT('%', LOWER(:keyword), '%')
              )
    """)
    Mono<Long> countTrashedTransactions(@Param("keyword") String keyword);

    @Query("""
        SELECT *
        FROM transactions
        WHERE (
                :keyword IS NULL
                OR LOWER(payment_method) LIKE CONCAT('%', LOWER(:keyword), '%')
                OR LOWER(status) LIKE CONCAT('%', LOWER(:keyword), '%')
              )
        ORDER BY created_at DESC
        LIMIT :limit OFFSET :offset
    """)
    Flux<Transaction> findAllTransactions(
            @Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset
    );

    @Query("""
        SELECT COUNT(*)
        FROM transactions
        WHERE (
                :keyword IS NULL
                OR LOWER(payment_method) LIKE CONCAT('%', LOWER(:keyword), '%')
                OR LOWER(status) LIKE CONCAT('%', LOWER(:keyword), '%')
              )
    """)
    Mono<Long> countAllTransactions(@Param("keyword") String keyword);

    @Query("""
        SELECT *
        FROM transactions
        WHERE deleted_at IS NULL
          AND (:merchantId IS NULL OR merchant_id = :merchantId)
          AND (
                :keyword IS NULL
                OR LOWER(payment_method) LIKE CONCAT('%', LOWER(:keyword), '%')
                OR LOWER(status) LIKE CONCAT('%', LOWER(:keyword), '%')
              )
        ORDER BY created_at DESC
        LIMIT :limit OFFSET :offset
    """)
    Flux<Transaction> findByMerchant(
            @Param("keyword") String keyword,
            @Param("merchantId") Integer merchantId,
            @Param("limit") int limit,
            @Param("offset") int offset
    );

    @Query("""
        SELECT COUNT(*)
        FROM transactions
        WHERE deleted_at IS NULL
          AND (:merchantId IS NULL OR merchant_id = :merchantId)
          AND (
                :keyword IS NULL
                OR LOWER(payment_method) LIKE CONCAT('%', LOWER(:keyword), '%')
                OR LOWER(status) LIKE CONCAT('%', LOWER(:keyword), '%')
              )
    """)
    Mono<Long> countByMerchant(
            @Param("keyword") String keyword,
            @Param("merchantId") Integer merchantId
    );

    @Query("""
        SELECT *
        FROM transactions
        WHERE transaction_id = :transactionId
          AND deleted_at IS NULL
    """)
    Mono<Transaction> findTransactionById(
            @Param("transactionId") Long transactionId
    );

    @Query("""
        SELECT *
        FROM transactions
        WHERE order_id = :orderId
          AND deleted_at IS NULL
        ORDER BY created_at DESC
    """)
    Mono<Transaction> findByOrderId(
            @Param("orderId") Integer orderId
    );

}