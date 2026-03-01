package com.sanedge.ecommerce.repository.merchant;

import com.sanedge.ecommerce.models.merchant.Merchant;
import reactor.core.publisher.Mono;

public interface MerchantCommandRepositoryCustom {

    Mono<Merchant> trashed(Long merchantId);

    Mono<Merchant> restore(Long merchantId);

    Mono<Boolean> deletePermanent(Long merchantId);

    Mono<Boolean> restoreAllDeleted();

    Mono<Boolean> deleteAllDeleted();
}