package com.sanedge.ecommerce.service.order.statsbymerchant;

import java.util.List;
import com.sanedge.ecommerce.domain.requests.order.MonthOrderMerchantRequest;
import com.sanedge.ecommerce.domain.requests.order.YearOrderMerchantRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.order.OrderMonthlyResponse;
import com.sanedge.ecommerce.domain.responses.order.OrderYearlyResponse;
import reactor.core.publisher.Mono;

public interface OrderSoldOutByMerchantService {
    Mono<ApiResponse<List<OrderMonthlyResponse>>> findMonthlyOrdersByMerchant(MonthOrderMerchantRequest req);

    Mono<ApiResponse<List<OrderYearlyResponse>>> findYearlyOrdersByMerchant(YearOrderMerchantRequest req);
}