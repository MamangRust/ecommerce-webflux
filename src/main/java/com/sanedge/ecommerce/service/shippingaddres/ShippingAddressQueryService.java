package com.sanedge.ecommerce.service.shippingaddres;

import java.util.List;
import com.sanedge.ecommerce.domain.requests.shipping.FindAllShippingAddress;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.shipping.ShippingAddressResponse;
import com.sanedge.ecommerce.domain.responses.shipping.ShippingAddressResponseDeleteAt;
import reactor.core.publisher.Mono;

public interface ShippingAddressQueryService {
    Mono<ApiResponsePagination<List<ShippingAddressResponse>>> findAll(FindAllShippingAddress req);

    Mono<ApiResponsePagination<List<ShippingAddressResponseDeleteAt>>> findByActive(FindAllShippingAddress req);

    Mono<ApiResponsePagination<List<ShippingAddressResponseDeleteAt>>> findByTrashed(FindAllShippingAddress req);

    Mono<ApiResponse<ShippingAddressResponse>> findById(Integer shippingId);

    Mono<ApiResponse<ShippingAddressResponse>> findByOrder(Integer orderId);
}