package com.sanedge.ecommerce.service.impl.category.statsbymerchant;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.requests.category.MonthPriceMerchantRequest;
import com.sanedge.ecommerce.domain.requests.category.YearPriceMerchantRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.category.CategoriesMonthPriceResponse;
import com.sanedge.ecommerce.domain.responses.category.CategoriesYearPriceResponse;
import com.sanedge.ecommerce.repository.category.statsbymerchant.CategoryPriceByMerchantRepository;
import com.sanedge.ecommerce.service.category.stats.price.CategoryPriceByMerchantService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class CategoryPriceByMerchantImplService implements CategoryPriceByMerchantService {

        private final CategoryPriceByMerchantRepository categoryPriceByMerchantRepository;

        @Override
        public Mono<ApiResponse<List<CategoriesMonthPriceResponse>>> findMonthPriceByMerchant(
                        MonthPriceMerchantRequest req) {
                log.info("📊 Fetching monthly price by merchant | MerchantId: {}, Year: {}", req.getMerchantId(),
                                req.getYear());

                if (req.getMerchantId() == null || req.getYear() == null) {
                        return Mono.just(ApiResponse.<List<CategoriesMonthPriceResponse>>builder()
                                        .status("error")
                                        .message("MerchantId and Year must not be null")
                                        .data(List.of())
                                        .build());
                }

                return categoryPriceByMerchantRepository
                                .findMonthlyCategoryStatsByMerchant(req.getMerchantId(), req.getYear())
                                .map(CategoriesMonthPriceResponse::from)
                                .collectList()
                                .map(responses -> {
                                        log.info("✅ Found {} monthly price stats for merchant {}", responses.size(),
                                                        req.getMerchantId());
                                        return ApiResponse.<List<CategoriesMonthPriceResponse>>builder()
                                                        .status("success")
                                                        .message("Monthly price by merchant retrieved successfully")
                                                        .data(responses)
                                                        .build();
                                })
                                .onErrorResume(e -> {
                                        log.error("💥 Error fetching monthly price by merchant | MerchantId: {}, Year: {}",
                                                        req.getMerchantId(), req.getYear(), e);
                                        return Mono.just(ApiResponse.<List<CategoriesMonthPriceResponse>>builder()
                                                        .status("error")
                                                        .message("Unable to fetch monthly price data at the moment")
                                                        .data(List.of())
                                                        .build());
                                });
        }

        @Override
        public Mono<ApiResponse<List<CategoriesYearPriceResponse>>> findYearPriceByMerchant(
                        YearPriceMerchantRequest req) {
                log.info("📊 Fetching yearly price by merchant | MerchantId: {}, Year: {}", req.getMerchantId(),
                                req.getYear());

                if (req.getMerchantId() == null || req.getYear() == null) {
                        return Mono.just(ApiResponse.<List<CategoriesYearPriceResponse>>builder()
                                        .status("error")
                                        .message("MerchantId and Year must not be null")
                                        .data(List.of())
                                        .build());
                }

                return categoryPriceByMerchantRepository
                                .findYearlyCategoryStatsByMerchant(req.getMerchantId(), req.getYear())
                                .map(CategoriesYearPriceResponse::from)
                                .collectList()
                                .map(responses -> {
                                        log.info("✅ Found {} yearly price stats for merchant {}", responses.size(),
                                                        req.getMerchantId());
                                        return ApiResponse.<List<CategoriesYearPriceResponse>>builder()
                                                        .status("success")
                                                        .message("Yearly price by merchant retrieved successfully")
                                                        .data(responses)
                                                        .build();
                                })
                                .onErrorResume(e -> {
                                        log.error("💥 Error fetching yearly price by merchant | MerchantId: {}, Year: {}",
                                                        req.getMerchantId(), req.getYear(), e);
                                        return Mono.just(ApiResponse.<List<CategoriesYearPriceResponse>>builder()
                                                        .status("error")
                                                        .message("Unable to fetch yearly price data at the moment")
                                                        .data(List.of())
                                                        .build());
                                });
        }
}