package com.sanedge.ecommerce.repository.order;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.order.Order;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface OrderQueryRepository extends R2dbcRepository<Order, Long>, OrderQueryRepositoryCustom {

    @Query("""
                SELECT * FROM orders
                WHERE (:keyword IS NULL
                       OR CAST(order_id AS VARCHAR) LIKE CONCAT('%', :keyword, '%')
                       OR CAST(total_price AS VARCHAR) LIKE CONCAT('%', :keyword, '%'))
                ORDER BY created_at DESC
                LIMIT :limit OFFSET :offset
            """)
    Flux<Order> findOrders(
            @Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query("""
                SELECT COUNT(*)
                FROM orders
                WHERE (:keyword IS NULL
                       OR CAST(order_id AS VARCHAR) LIKE CONCAT('%', :keyword, '%')
                       OR CAST(total_price AS VARCHAR) LIKE CONCAT('%', :keyword, '%'))
            """)
    Mono<Long> countOrders(@Param("keyword") String keyword);

    @Query("""
                SELECT * FROM orders
                WHERE deleted_at IS NULL
                  AND (:keyword IS NULL
                       OR CAST(order_id AS VARCHAR) LIKE CONCAT('%', :keyword, '%')
                       OR CAST(total_price AS VARCHAR) LIKE CONCAT('%', :keyword, '%'))
                ORDER BY created_at DESC
                LIMIT :limit OFFSET :offset
            """)
    Flux<Order> findActiveOrders(
            @Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query("""
                SELECT COUNT(*)
                FROM orders
                WHERE deleted_at IS NULL
                  AND (:keyword IS NULL
                       OR CAST(order_id AS VARCHAR) LIKE CONCAT('%', :keyword, '%')
                       OR CAST(total_price AS VARCHAR) LIKE CONCAT('%', :keyword, '%'))
            """)
    Mono<Long> countActiveOrders(@Param("keyword") String keyword);

    @Query("""
                SELECT * FROM orders
                WHERE deleted_at IS NOT NULL
                  AND (:keyword IS NULL
                       OR CAST(order_id AS VARCHAR) LIKE CONCAT('%', :keyword, '%')
                       OR CAST(total_price AS VARCHAR) LIKE CONCAT('%', :keyword, '%'))
                ORDER BY deleted_at DESC
                LIMIT :limit OFFSET :offset
            """)
    Flux<Order> findTrashedOrders(
            @Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query("""
                SELECT COUNT(*)
                FROM orders
                WHERE deleted_at IS NOT NULL
                  AND (:keyword IS NULL
                       OR CAST(order_id AS VARCHAR) LIKE CONCAT('%', :keyword, '%')
                       OR CAST(total_price AS VARCHAR) LIKE CONCAT('%', :keyword, '%'))
            """)
    Mono<Long> countTrashedOrders(@Param("keyword") String keyword);

    @Query("""
                SELECT * FROM orders
                WHERE deleted_at IS NULL
                  AND (:keyword IS NULL
                       OR CAST(order_id AS VARCHAR) LIKE CONCAT('%', :keyword, '%')
                       OR CAST(total_price AS VARCHAR) LIKE CONCAT('%', :keyword, '%'))
                  AND (:merchantId IS NULL OR merchant_id = :merchantId)
                ORDER BY created_at DESC
                LIMIT :limit OFFSET :offset
            """)
    Flux<Order> findOrdersByMerchant(
            @Param("keyword") String keyword,
            @Param("merchantId") Long merchantId,
            @Param("limit") int limit,
            @Param("offset") int offset);

    @Query("""
                SELECT COUNT(*)
                FROM orders
                WHERE deleted_at IS NULL
                  AND (:keyword IS NULL
                       OR CAST(order_id AS VARCHAR) LIKE CONCAT('%', :keyword, '%')
                       OR CAST(total_price AS VARCHAR) LIKE CONCAT('%', :keyword, '%'))
                  AND (:merchantId IS NULL OR merchant_id = :merchantId)
            """)
    Mono<Long> countOrdersByMerchant(
            @Param("keyword") String keyword,
            @Param("merchantId") Long merchantId);

    @Query("""
                SELECT * FROM orders
                WHERE order_id = :orderId
                  AND deleted_at IS NULL
                LIMIT 1
            """)
    Mono<Order> findOrderById(@Param("orderId") Long orderId);
}