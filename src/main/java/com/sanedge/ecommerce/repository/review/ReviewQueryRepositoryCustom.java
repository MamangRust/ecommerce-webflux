package com.sanedge.ecommerce.repository.review;

import com.sanedge.ecommerce.models.review.ReviewRelationsDetail;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ReviewQueryRepositoryCustom {
    Flux<ReviewRelationsDetail> findByMerchantId(Integer merchantId, Integer rating, String search, Integer limit,
            Integer offset);

    Flux<ReviewRelationsDetail> findByProductId(Integer productId, Integer rating, String search, Integer limit,
            Integer offset);

    Mono<Long> countByMerchantId(Integer merchantId, Integer rating, String search);

    Mono<Long> countByProductId(Integer productId, Integer rating, String search);
}