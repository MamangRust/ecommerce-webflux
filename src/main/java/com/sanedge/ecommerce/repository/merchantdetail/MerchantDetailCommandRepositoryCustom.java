package com.sanedge.ecommerce.repository.merchantdetail;

import com.sanedge.ecommerce.models.merchant.MerchantDetail;
import reactor.core.publisher.Mono;

public interface MerchantDetailCommandRepositoryCustom {

    Mono<MerchantDetail> trashed(Long merchantDetailId);

    Mono<MerchantDetail> restore(Long merchantDetailId);

    Mono<Boolean> deletePermanent(Long merchantDetailId);

    Mono<Boolean> restoreAllDeleted();

    Mono<Boolean> deleteAllDeleted();
}