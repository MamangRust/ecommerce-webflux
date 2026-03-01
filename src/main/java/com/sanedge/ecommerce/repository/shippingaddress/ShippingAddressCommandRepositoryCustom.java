package com.sanedge.ecommerce.repository.shippingaddress;

import com.sanedge.ecommerce.models.ShippingAddress;
import reactor.core.publisher.Mono;

public interface ShippingAddressCommandRepositoryCustom {
    Mono<ShippingAddress> trashed(Long shippingAddressId);

    Mono<ShippingAddress> restore(Long shippingAddressId);

    Mono<Boolean> deletePermanent(Long shippingAddressId);

    Mono<Boolean> restoreAllDeleted();

    Mono<Boolean> deleteAllDeleted();
}