package com.sanedge.ecommerce.repository.category;

import com.sanedge.ecommerce.models.category.Category;

import reactor.core.publisher.Mono;

public interface CategoryCommandRepositoryCustom {
    Mono<Category> trashed(Long categoryId);

    Mono<Category> restore(Long categoryId);

    Mono<Boolean> deletePermanent(Long categoryId);

    Mono<Boolean> restoreAllDeleted();

    Mono<Boolean> deleteAllDeleted();
}