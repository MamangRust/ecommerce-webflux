package com.sanedge.ecommerce.repository.merchantaward;

import com.sanedge.ecommerce.models.merchant.MerchantCertificationAndAward;
import reactor.core.publisher.Mono;

public interface MerchantAwardCommandRepositoryCustom {

    Mono<MerchantCertificationAndAward> trashed(Long merchantCertificationId);

    Mono<MerchantCertificationAndAward> restore(Long merchantCertificationId);

    Mono<Boolean> deletePermanent(Long merchantCertificationId);

    Mono<Boolean> restoreAllDeleted();

    Mono<Boolean> deleteAllDeleted();
}