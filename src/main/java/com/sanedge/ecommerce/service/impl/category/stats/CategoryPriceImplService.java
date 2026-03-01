package com.sanedge.ecommerce.service.impl.category.stats;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.category.CategoriesMonthPriceResponse;
import com.sanedge.ecommerce.domain.responses.category.CategoriesYearPriceResponse;
import com.sanedge.ecommerce.repository.category.stats.CategoryPriceRepository;
import com.sanedge.ecommerce.service.category.stats.price.CategoryPriceService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RequiredArgsConstructor
@Service
public class CategoryPriceImplService implements CategoryPriceService {

    private final CategoryPriceRepository categoryPriceRepository;

    @Override
    public Mono<ApiResponse<List<CategoriesMonthPriceResponse>>> findMonthPrice(Integer year) {
        log.info("📊 Fetching monthly category price stats | Year: {}", year);

        return categoryPriceRepository.findMonthlyCategoryStats(year)
                .map(CategoriesMonthPriceResponse::from)
                .collectList()
                .map(responses -> {
                    log.info("✅ Found {} monthly category price stats", responses.size());
                    return ApiResponse.<List<CategoriesMonthPriceResponse>>builder()
                            .status("success")
                            .message("Monthly category price stats retrieved successfully")
                            .data(responses)
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to fetch monthly category price stats | Year: {}", year, e);
                    return Mono.just(ApiResponse.<List<CategoriesMonthPriceResponse>>builder()
                            .status("error")
                            .message("Failed to fetch monthly category price stats")
                            .data(List.of())
                            .build());
                });
    }

    @Override
    public Mono<ApiResponse<List<CategoriesYearPriceResponse>>> findYearPrice(Integer year) {
        log.info("📊 Fetching yearly category price stats | Year: {}", year);

        return categoryPriceRepository.findYearlyCategoryStats(year)
                .map(CategoriesYearPriceResponse::from)
                .collectList()
                .map(responses -> {
                    log.info("✅ Found {} yearly category price stats", responses.size());
                    return ApiResponse.<List<CategoriesYearPriceResponse>>builder()
                            .status("success")
                            .message("Yearly category price stats retrieved successfully")
                            .data(responses)
                            .build();
                })
                .onErrorResume(e -> {
                    log.error("💥 Failed to fetch yearly category price stats | Year: {}", year, e);
                    return Mono.just(ApiResponse.<List<CategoriesYearPriceResponse>>builder()
                            .status("error")
                            .message("Failed to fetch yearly category price stats")
                            .data(List.of())
                            .build());
                });
    }
}