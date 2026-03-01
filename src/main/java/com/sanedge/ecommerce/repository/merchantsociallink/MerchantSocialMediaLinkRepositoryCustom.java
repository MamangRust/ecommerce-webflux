package com.sanedge.ecommerce.repository.merchantsociallink;


import com.sanedge.ecommerce.models.merchant.MerchantSocialMediaLink;

import reactor.core.publisher.Mono;

public interface MerchantSocialMediaLinkRepositoryCustom {

    Mono<MerchantSocialMediaLink> trashed(Long merchantSocialId);

    Mono<MerchantSocialMediaLink> restore(Long merchantSocialId);

    Mono<Boolean> deletePermanent(Long merchantSocialId);

    Mono<Boolean> restoreAllDeleted();

    Mono<Boolean> deleteAllDeleted();

    Mono<MerchantSocialMediaLink> findByMerchantDetailIdAndPlatform(Integer merchantDetailId,
            String platform);
}