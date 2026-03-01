package com.sanedge.ecommerce.service.order;

import com.sanedge.ecommerce.domain.requests.order.CreateOrderRequest;
import com.sanedge.ecommerce.domain.requests.order.UpdateOrderRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.order.OrderResponse;
import com.sanedge.ecommerce.domain.responses.order.OrderResponseDeleteAt;
import reactor.core.publisher.Mono;

public interface OrderCommandService {
    Mono<ApiResponse<OrderResponse>> create(CreateOrderRequest request);

    Mono<ApiResponse<OrderResponse>> update(UpdateOrderRequest request);

    Mono<ApiResponse<OrderResponseDeleteAt>> trash(Integer id);

    Mono<ApiResponse<OrderResponseDeleteAt>> restore(Integer id);

    Mono<ApiResponse<Boolean>> delete(Integer id);

    Mono<ApiResponse<Boolean>> restoreAll();

    Mono<ApiResponse<Boolean>> deleteAll();
}