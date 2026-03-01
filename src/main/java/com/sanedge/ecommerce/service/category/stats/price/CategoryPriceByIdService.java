package com.sanedge.ecommerce.service.category.stats.price;

import java.util.List;

import com.sanedge.ecommerce.domain.requests.category.MonthPriceIdRequest;
import com.sanedge.ecommerce.domain.requests.category.YearPriceIdRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.category.CategoriesMonthPriceResponse;
import com.sanedge.ecommerce.domain.responses.category.CategoriesYearPriceResponse;

import reactor.core.publisher.Mono;

public interface CategoryPriceByIdService {
    Mono<ApiResponse<List<CategoriesMonthPriceResponse>>> findMonthPriceById(MonthPriceIdRequest req);

    Mono<ApiResponse<List<CategoriesYearPriceResponse>>> findYearPriceById(YearPriceIdRequest req);
}