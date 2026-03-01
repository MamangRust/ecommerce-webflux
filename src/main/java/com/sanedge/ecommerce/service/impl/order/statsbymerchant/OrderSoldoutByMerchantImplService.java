package com.sanedge.ecommerce.service.impl.order.statsbymerchant;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.order.MonthOrderMerchantRequest;
import com.sanedge.ecommerce.domain.requests.order.YearOrderMerchantRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.order.OrderMonthlyResponse;
import com.sanedge.ecommerce.domain.responses.order.OrderYearlyResponse;
import com.sanedge.ecommerce.repository.order.statsbymerchant.OrderSoldOutByMerchantRepository;
import com.sanedge.ecommerce.service.order.statsbymerchant.OrderSoldOutByMerchantService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class OrderSoldoutByMerchantImplService implements OrderSoldOutByMerchantService {

        private final OrderSoldOutByMerchantRepository orderSoldOutByMerchantRepository;

        @Override
        public Mono<ApiResponse<List<OrderMonthlyResponse>>> findMonthlyOrdersByMerchant(
                        MonthOrderMerchantRequest req) {
                log.info("📊 Fetching monthly orders for merchant | merchantId={}, year={}", req.getMerchantId(),
                                req.getYear());

                if (req.getMerchantId() == null || req.getYear() == null) {
                        log.error("❌ Missing required fields | req: {}", req);
                        return Mono.just(ApiResponse.<List<OrderMonthlyResponse>>builder()
                                        .status("error")
                                        .message("Merchant ID and Year are required")
                                        .data(List.of())
                                        .build());
                }

                return orderSoldOutByMerchantRepository
                                .findMonthlyOrdersByMerchant(req.getMerchantId(), req.getYear())
                                .map(OrderMonthlyResponse::from)
                                .collectList()
                                .map(response -> {
                                        log.info("✅ Found {} monthly order records for merchant", response.size());
                                        return ApiResponse.<List<OrderMonthlyResponse>>builder()
                                                        .status("success")
                                                        .message("Monthly order stats by merchant retrieved successfully")
                                                        .data(response)
                                                        .build();
                                })
                                .onErrorResume(e -> {
                                        log.error("💥 Failed to fetch monthly orders for merchant | merchantId={}, year={}",
                                                        req.getMerchantId(), req.getYear(), e);
                                        return Mono.just(ApiResponse.<List<OrderMonthlyResponse>>builder()
                                                        .status("error")
                                                        .message("Failed to retrieve monthly order data. Please try again later.")
                                                        .data(List.of())
                                                        .build());
                                });
        }

        @Override
        public Mono<ApiResponse<List<OrderYearlyResponse>>> findYearlyOrdersByMerchant(YearOrderMerchantRequest req) {
                log.info("📈 Fetching yearly orders for merchant | merchantId={}, year={}", req.getMerchantId(),
                                req.getYear());

                if (req.getMerchantId() == null || req.getYear() == null) {
                        log.error("❌ Missing required fields | req: {}", req);
                        return Mono.just(ApiResponse.<List<OrderYearlyResponse>>builder()
                                        .status("error")
                                        .message("Merchant ID and Year are required")
                                        .data(List.of())
                                        .build());
                }

                return orderSoldOutByMerchantRepository
                                .findYearlyOrdersByMerchant(req.getMerchantId(), req.getYear())
                                .map(OrderYearlyResponse::from)
                                .collectList()
                                .map(response -> {
                                        log.info("✅ Found {} yearly order records for merchant", response.size());
                                        return ApiResponse.<List<OrderYearlyResponse>>builder()
                                                        .status("success")
                                                        .message("Yearly order stats by merchant retrieved successfully")
                                                        .data(response)
                                                        .build();
                                })
                                .onErrorResume(e -> {
                                        log.error("💥 Failed to fetch yearly orders for merchant | merchantId={}, year={}",
                                                        req.getMerchantId(), req.getYear(), e);
                                        return Mono.just(ApiResponse.<List<OrderYearlyResponse>>builder()
                                                        .status("error")
                                                        .message("Failed to retrieve yearly order data. Please try again later.")
                                                        .data(List.of())
                                                        .build());
                                });
        }
}