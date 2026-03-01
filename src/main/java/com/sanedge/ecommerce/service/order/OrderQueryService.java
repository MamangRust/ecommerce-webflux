package com.sanedge.ecommerce.service.order;

import java.util.List;
import com.sanedge.ecommerce.domain.requests.order.FindAllOrderByMerchantRequest;
import com.sanedge.ecommerce.domain.requests.order.FindAllOrderRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.api.ApiResponsePagination;
import com.sanedge.ecommerce.domain.responses.order.OrderRelationResponse;
import com.sanedge.ecommerce.domain.responses.order.OrderResponse;
import com.sanedge.ecommerce.domain.responses.order.OrderResponseDeleteAt;
import reactor.core.publisher.Mono;

public interface OrderQueryService {
    Mono<ApiResponsePagination<List<OrderResponse>>> findAll(FindAllOrderRequest req);

    Mono<ApiResponsePagination<List<OrderResponseDeleteAt>>> findByActive(FindAllOrderRequest req);

    Mono<ApiResponsePagination<List<OrderResponseDeleteAt>>> findByTrashed(FindAllOrderRequest req);

    Mono<ApiResponse<OrderResponse>> findById(Integer id);

    Mono<ApiResponse<OrderRelationResponse>> findOrderRelation(Integer id);

    Mono<ApiResponsePagination<List<OrderResponse>>> findByMerchantId(FindAllOrderByMerchantRequest req);
}