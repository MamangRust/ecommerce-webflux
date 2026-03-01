package com.sanedge.ecommerce.service.impl.order.stats;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.order.OrderMonthlyResponse;
import com.sanedge.ecommerce.domain.responses.order.OrderYearlyResponse;
import com.sanedge.ecommerce.repository.order.stats.OrderSoldOutRepository;
import com.sanedge.ecommerce.service.order.stats.OrderSoldoutService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class OrderSoldOutImplService implements OrderSoldoutService {

    private final OrderSoldOutRepository orderSoldOutRepository;

    @Override
    public Mono<ApiResponse<List<OrderMonthlyResponse>>> findMonthlyOrders(Integer yearMonth) {
        log.info("📊 Fetching monthly orders for yearMonth={}", yearMonth);

        return orderSoldOutRepository.findMonthlyOrders(yearMonth)
                .map(OrderMonthlyResponse::from)
                .collectList()
                .map(response -> ApiResponse.<List<OrderMonthlyResponse>>builder()
                        .status("success")
                        .message("Monthly order data retrieved successfully")
                        .data(response)
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to fetch monthly orders for yearMonth={}", yearMonth, e);
                    return Mono.just(ApiResponse.<List<OrderMonthlyResponse>>builder()
                            .status("error")
                            .message("Failed to retrieve monthly order data. Please try again later.")
                            .data(null)
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<List<OrderYearlyResponse>>> findYearlyOrders(Integer yearMonth) {
        log.info("📈 Fetching yearly orders for yearMonth={}", yearMonth);

        return orderSoldOutRepository.findYearlyOrders(yearMonth)
                .map(OrderYearlyResponse::from)
                .collectList()
                .map(response -> ApiResponse.<List<OrderYearlyResponse>>builder()
                        .status("success")
                        .message("Yearly order data retrieved successfully")
                        .data(response)
                        .build())
                .onErrorResume(e -> {
                    log.error("💥 Failed to fetch yearly orders for yearMonth={}", yearMonth, e);
                    return Mono.just(ApiResponse.<List<OrderYearlyResponse>>builder()
                            .status("error")
                            .message("Failed to retrieve yearly order data. Please try again later.")
                            .data(null)
                            .build());
                });
    }
}