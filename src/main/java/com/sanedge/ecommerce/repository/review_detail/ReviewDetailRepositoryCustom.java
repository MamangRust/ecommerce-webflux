package com.sanedge.ecommerce.repository.review_detail;

import com.sanedge.ecommerce.models.review.ReviewDetail;
import reactor.core.publisher.Mono;

public interface ReviewDetailRepositoryCustom {
    Mono<ReviewDetail> trashed(Long reviewDetailId);

    Mono<ReviewDetail> restore(Long reviewDetailId);

    Mono<Boolean> deletePermanent(Long reviewDetailId);

    Mono<Boolean> restoreAllDeleted();

    Mono<Boolean> deleteAllDeleted();
}