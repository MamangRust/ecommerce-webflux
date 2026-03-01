package com.sanedge.ecommerce.service.category.stats.price;

import java.util.List;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.category.CategoriesMonthPriceResponse;
import com.sanedge.ecommerce.domain.responses.category.CategoriesYearPriceResponse;
import reactor.core.publisher.Mono;

public interface CategoryPriceService {
    Mono<ApiResponse<List<CategoriesMonthPriceResponse>>> findMonthPrice(Integer year);

    Mono<ApiResponse<List<CategoriesYearPriceResponse>>> findYearPrice(Integer year);
}