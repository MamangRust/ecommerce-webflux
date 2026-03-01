package com.sanedge.ecommerce.service.order.stats;

import java.util.List;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.order.OrderMonthlyResponse;
import com.sanedge.ecommerce.domain.responses.order.OrderYearlyResponse;
import reactor.core.publisher.Mono;

public interface OrderSoldoutService {
    Mono<ApiResponse<List<OrderMonthlyResponse>>> findMonthlyOrders(Integer yearMonth);

    Mono<ApiResponse<List<OrderYearlyResponse>>> findYearlyOrders(Integer year);
}