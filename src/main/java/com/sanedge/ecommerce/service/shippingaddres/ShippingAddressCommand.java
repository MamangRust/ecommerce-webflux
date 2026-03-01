package com.sanedge.ecommerce.service.shippingaddres;

import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.shipping.ShippingAddressResponseDeleteAt;
import reactor.core.publisher.Mono;

public interface ShippingAddressCommand {
    Mono<ApiResponse<ShippingAddressResponseDeleteAt>> trash(Integer shippingId);

    Mono<ApiResponse<ShippingAddressResponseDeleteAt>> restore(Integer shippingId);

    Mono<ApiResponse<Boolean>> deletePermanently(Integer shippingId);

    Mono<ApiResponse<Boolean>> restoreAll();

    Mono<ApiResponse<Boolean>> deleteAllPermanent();
}