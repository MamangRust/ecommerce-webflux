package com.sanedge.ecommerce.repository.review;

import com.sanedge.ecommerce.models.review.Review;

import reactor.core.publisher.Mono;

public interface ReviewCommandRepositoryCustom {
    Mono<Review> trashed(Long reviewId);

    Mono<Review> restore(Long reviewId);

    Mono<Boolean> deletePermanent(Long reviewId);

    Mono<Boolean> restoreAllDeleted();

    Mono<Boolean> deleteAllDeleted();
}
