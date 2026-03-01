package com.sanedge.ecommerce.repository.product;

import com.sanedge.ecommerce.models.Product;

import reactor.core.publisher.Mono;

public interface ProductCommandRepositoryCustom {

    Mono<Product> trashed(Long productId);

    Mono<Product> restore(Long productId);

    Mono<Boolean> deletePermanent(Long productId);

    Mono<Boolean> restoreAllDeleted();

    Mono<Boolean> deleteAllDeleted();

    Mono<Product> updateCountInStock(Long productId, Integer count);
}