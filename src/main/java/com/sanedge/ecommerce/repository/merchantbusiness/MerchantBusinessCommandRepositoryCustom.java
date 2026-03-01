package com.sanedge.ecommerce.repository.merchantbusiness;

import com.sanedge.ecommerce.models.merchant.MerchantBusinessInformation;
import reactor.core.publisher.Mono;

public interface MerchantBusinessCommandRepositoryCustom {

    Mono<MerchantBusinessInformation> trashed(Integer merchantBusinessInfoId);

    Mono<MerchantBusinessInformation> restore(Integer merchantBusinessInfoId);

    Mono<Boolean> deletePermanent(Integer merchantBusinessInfoId);

    Mono<Boolean> restoreAllDeleted();

    Mono<Boolean> deleteAllDeleted();
}