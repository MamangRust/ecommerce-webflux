
package com.sanedge.ecommerce.service.category.stats.totalprice;

import java.util.List;
import com.sanedge.ecommerce.domain.requests.category.MonthTotalPriceIdRequest;
import com.sanedge.ecommerce.domain.requests.category.YearTotalPriceIdRequest;
import com.sanedge.ecommerce.domain.responses.api.ApiResponse;
import com.sanedge.ecommerce.domain.responses.category.CategoriesMonthlyTotalPriceResponse;
import com.sanedge.ecommerce.domain.responses.category.CategoriesYearlyTotalPriceResponse;
import reactor.core.publisher.Mono;

public interface CategoryTotalPriceByIdService {
    Mono<ApiResponse<List<CategoriesMonthlyTotalPriceResponse>>> findMonthlyTotalPriceById(
            MonthTotalPriceIdRequest req);

    Mono<ApiResponse<List<CategoriesYearlyTotalPriceResponse>>> findYearlyTotalPriceById(YearTotalPriceIdRequest req);
}