package com.sanedge.ecommerce.service.impl.order.stats;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.order.MonthTotalRevenue;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.order.OrderMonthlyTotalRevenueResponse;
import com.sanedge.ecommerce.domain.responses.order.OrderYearlyTotalRevenueResponse;
import com.sanedge.ecommerce.repository.order.stats.OrderTotalRevenueRepository;
import com.sanedge.ecommerce.service.order.stats.OrderTotalRevenueService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class OrderTotalRevenueImplService implements OrderTotalRevenueService {

        private final OrderTotalRevenueRepository orderTotalRevenueRepository;

        @Override
        public Mono<ApiResponse<List<OrderMonthlyTotalRevenueResponse>>> findMonthlyStats(MonthTotalRevenue req) {
                log.info("📊 Fetching monthly order stats | Year: {}, Month: {}", req.getYear(), req.getMonth());

                if (req.getYear() == null || req.getMonth() == null) {
                        log.error("❌ Year or Month is null | req: {}", req);
                        return Mono.just(ApiResponse.<List<OrderMonthlyTotalRevenueResponse>>builder()
                                        .status("error")
                                        .message("Year and Month must not be null")
                                        .data(List.of())
                                        .build());
                }

                if (req.getMonth() < 1 || req.getMonth() > 12) {
                        return Mono.just(ApiResponse.<List<OrderMonthlyTotalRevenueResponse>>builder()
                                        .status("error")
                                        .message("Month must be between 1 and 12")
                                        .data(List.of())
                                        .build());
                }

                LocalDate current = LocalDate.of(req.getYear(), req.getMonth(), 1);
                LocalDate next = current.plusMonths(1);

                return orderTotalRevenueRepository.findMonthlyTotalRevenue(
                                req.getYear(),
                                req.getMonth(),
                                next.getYear(), next.getMonthValue())
                                .map(OrderMonthlyTotalRevenueResponse::from)
                                .collectList()
                                .map(response -> {
                                        log.info("✅ Found {} monthly order stats", response.size());
                                        return ApiResponse.<List<OrderMonthlyTotalRevenueResponse>>builder()
                                                        .status("success")
                                                        .message("Monthly order stats retrieved successfully")
                                                        .data(response)
                                                        .build();
                                })
                                .onErrorResume(e -> {
                                        log.error("💥 Failed to fetch monthly order stats | Year: {}, Month: {}",
                                                        req.getYear(), req.getMonth(), e);
                                        return Mono.just(ApiResponse.<List<OrderMonthlyTotalRevenueResponse>>builder()
                                                        .status("error")
                                                        .message("Failed to fetch monthly order stats. Please try again later.")
                                                        .data(List.of())
                                                        .build());
                                });
        }

        @Override
        public Mono<ApiResponse<List<OrderYearlyTotalRevenueResponse>>> findYearlyStats(Integer year) {
                log.info("📈 Fetching yearly order stats | Year: {}", year);

                if (year == null) {
                        log.error("❌ Year is null | req: {}", year);
                        return Mono.just(ApiResponse.<List<OrderYearlyTotalRevenueResponse>>builder()
                                        .status("error")
                                        .message("Year must not be null")
                                        .data(List.of())
                                        .build());
                }

                return orderTotalRevenueRepository.findYearlyTotalRevenue(year)
                                .map(OrderYearlyTotalRevenueResponse::from)
                                .collectList()
                                .map(response -> {
                                        log.info("✅ Found {} yearly order stats", response.size());
                                        return ApiResponse.<List<OrderYearlyTotalRevenueResponse>>builder()
                                                        .status("success")
                                                        .message("Yearly order stats retrieved successfully")
                                                        .data(response)
                                                        .build();
                                })
                                .onErrorResume(e -> {
                                        log.error("💥 Failed to fetch yearly order stats | Year: {}", year, e);
                                        return Mono.just(ApiResponse.<List<OrderYearlyTotalRevenueResponse>>builder()
                                                        .status("error")
                                                        .message("Failed to fetch yearly order stats. Please try again later.")
                                                        .data(List.of())
                                                        .build());
                                });
        }
}