package com.sanedge.ecommerce.repository.merchantdetail;

import com.sanedge.ecommerce.models.merchant.MerchantDetailsRelation;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface MerchantDetailQueryRepositoryCustom {
    Flux<MerchantDetailsRelation> findAllWithSocialLinks(String keyword, Integer limit, Integer offset);

    Flux<MerchantDetailsRelation> findActiveWithSocialLinks(String keyword, Integer limit, Integer offset);

    Flux<MerchantDetailsRelation> findTrashedWithSocialLinks(String keyword, Integer limit, Integer offset);

    Mono<MerchantDetailsRelation> findByIdWithSocialLinks(Long merchantDetailId);

    Mono<Long> countAllWithSocialLinks(String keyword);

    Mono<Long> countActiveWithSocialLinks(String keyword);

    Mono<Long> countTrashedWithSocialLinks(String keyword);
}