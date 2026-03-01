package com.sanedge.ecommerce.repository.cart;

import java.util.List;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.sanedge.ecommerce.models.Cart;

import reactor.core.publisher.Mono;

@Repository
public interface CartCommandRepository extends R2dbcRepository<Cart, Long> {

    @Query("DELETE FROM carts WHERE cart_id = :cartId")
    Mono<Integer> deleteCartById(@Param("cartId") Long cartId);

    @Query("DELETE FROM carts WHERE cart_id IN (:cartIds)")
    Mono<Integer> deleteCartsByIds(@Param("cartIds") List<Long> cartIds);
}