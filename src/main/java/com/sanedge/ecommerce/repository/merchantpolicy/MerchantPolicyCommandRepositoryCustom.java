package com.sanedge.ecommerce.repository.merchantpolicy;

import com.sanedge.ecommerce.models.merchant.MerchantPolicy;
import reactor.core.publisher.Mono;

public interface MerchantPolicyCommandRepositoryCustom {

    Mono<MerchantPolicy> trashed(Long merchantPolicyId);

    Mono<MerchantPolicy> restore(Long merchantPolicyId);

    Mono<Boolean> deletePermanent(Long merchantPolicyId);

    Mono<Boolean> restoreAllDeleted();

    Mono<Boolean> deleteAllDeleted();
}