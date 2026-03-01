package com.sanedge.ecommerce.repository.cart;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.Cart;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface CartQueryRepository extends R2dbcRepository<Cart, Long> {
    @Query("""
        SELECT *
        FROM carts
        WHERE deleted_at IS NULL
          AND user_id = :userId
          AND (
                :keyword IS NULL
                OR LOWER(name) LIKE CONCAT('%', LOWER(:keyword), '%')
                OR CAST(price AS TEXT) LIKE CONCAT('%', :keyword, '%')
              )
        ORDER BY created_at DESC
        LIMIT :limit OFFSET :offset
    """)
    Flux<Cart> findCartsByUser(
            @Param("userId") Integer userId,
            @Param("keyword") String keyword,
            @Param("limit") int limit,
            @Param("offset") int offset
    );


    @Query("""
        SELECT COUNT(*)
        FROM carts
        WHERE deleted_at IS NULL
          AND user_id = :userId
          AND (
                :keyword IS NULL
                OR LOWER(name) LIKE CONCAT('%', LOWER(:keyword), '%')
                OR CAST(price AS TEXT) LIKE CONCAT('%', :keyword, '%')
              )
    """)
    Mono<Long> countCartsByUser(
            @Param("userId") Integer userId,
            @Param("keyword") String keyword
    );

}